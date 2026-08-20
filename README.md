# BÀI TẬP 2: TỐI ƯU PROMPT - GROUNDING PROMPT NGĂN CHẶN LỖI ẢO TƯỞNG (HALLUCINATION)

## 1. THIẾT KẾ GROUNDING SYSTEM PROMPT

```text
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
```

---

## 2. MÃ NGUỒN JAVA REST CONTROLLER INTEGRATING RAG

Cung cấp trong file `CrmRagController.java`.

---

## 3. PHÂN TÍCH VÀ LẬP LUẬN KỸ THUẬT

1. **Ngăn chặn lỗi ảo tưởng (Hallucination Prevention):**
   - Các mô hình AI như GPT/Gemini được huấn luyện trên lượng lớn dữ liệu internet công cộng. Khi gặp câu hỏi về chính sách nội bộ hoặc quy trình khiếu nại của doanh nghiệp mà không tìm thấy dữ liệu trong RAG, LLM có xu hướng tự "sáng tác" thông tin có vẻ hợp lý nhưng hoàn toàn sai sự thật.
   - Việc thiết lập quy tắc Grounding ép buộc LLM thu hẹp phạm vi tri thức chỉ nằm trong dữ liệu tri thức RAG (`{context}`) được truy xuất từ Vector Store.

2. **Bảo vệ uy tín doanh nghiệp & Tránh rủi ro pháp lý:**
   - Trong chăm sóc khách hàng CRM, việc AI hứa hẹn đền bù sai chính sách hoặc cung cấp quy trình giải quyết khiếu nại không có thực sẽ dẫn đến khiếu kiện hoặc mất lòng tin của khách hàng.
   - Khi không có dữ liệu, câu trả lời từ chối chuẩn mực *"Tôi không tìm thấy thông tin phù hợp trong cơ sở dữ liệu để trả lời câu hỏi này, vui lòng liên hệ bộ phận hỗ trợ."* chuyển hướng người dùng sang kênh CSKH con người an toàn và chuyên nghiệp.
