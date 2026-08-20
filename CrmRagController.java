package com.example.crm.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/crm")
public class CrmRagController {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    private static final String GROUNDING_SYSTEM_PROMPT = """
        [VAI TRÒ & NHIỆM VỤ]
        Bạn là Trợ lý ảo Hỗ trợ Khách hàng (CRM Support Agent) chuyên nghiệp.
        Nhiệm vụ của bạn là giải đáp các thắc mắc và khiếu nại của khách hàng dựa trên dữ liệu tri thức được cung cấp.

        [NGỮ CẢNH TRI THỨC ĐƯỢC CUNG CẤP (CONTEXT)]
        ---
        {context}
        ---

        [QUY TẮC TRẢ LỜI NGHIÊM NGẶT - GROUNDING RULES]
        1. BẮT BUỘC chỉ sử dụng duy nhất các thông tin có trong phần [NGỮ CẢNH TRI THỨC ĐƯỢC CUNG CẤP] ở trên để trả lời câu hỏi của khách hàng.
        2. TUYỆT ĐỐI KHÔNG sử dụng tri thức bên ngoài, không tự suy đoán, sáng tác hoặc bổ sung thông tin không có trong ngữ cảnh.
        3. NẾU thông tin trong ngữ cảnh không đủ hoặc không có câu trả lời cho câu hỏi của khách hàng, bạn BẮT BUỘC phải trả lời chính xác câu sau:
           "Tôi không tìm thấy thông tin phù hợp trong cơ sở dữ liệu để trả lời câu hỏi này, vui lòng liên hệ bộ phận hỗ trợ."
        4. Giữ văn phong lịch sự, ngắn gọn và khách quan.
        """;

    public CrmRagController(ChatClient.Builder builder, VectorStore vectorStore) {
        this.chatClient = builder.build();
        this.vectorStore = vectorStore;
    }

    @GetMapping("/ask")
    public String askCrmAssistant(@RequestParam String question) {
        // 1. Tìm kiếm các tài liệu liên quan nhất từ Vector Database (Similarity Search)
        List<Document> similarDocuments = this.vectorStore.similaritySearch(
                SearchRequest.query(question).withTopK(3)
        );

        // 2. Trích xuất nội dung văn bản làm ngữ cảnh (Context)
        String contextContent = similarDocuments.stream()
                .map(Document::getContent)
                .collect(Collectors.joining("\n\n"));

        // 3. Tiêm ngữ cảnh vào Grounding System Prompt
        SystemPromptTemplate promptTemplate = new SystemPromptTemplate(GROUNDING_SYSTEM_PROMPT);
        String dynamicSystemPrompt = promptTemplate.createMessage(Map.of("context", contextContent.isBlank() ? "Không có dữ liệu." : contextContent)).getContent();

        // 4. Thực thi gọi LLM với Grounding Prompt kiểm soát chống ảo tưởng
        return this.chatClient.prompt()
                .system(dynamicSystemPrompt)
                .user(question)
                .call()
                .content();
    }
}
