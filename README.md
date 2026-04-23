Trong đoạn code hiện tại:
Cập nhật trạng thái đơn hàng
Lệnh order.setStatus("PAID"); và session.update(order); được thực thi ngay lập tức.
Do chưa có transaction bao bọc, Hibernate sẽ flush thay đổi này xuống DB khi cần (ví dụ trước khi query khác hoặc khi session đóng).
Giả lập lỗi hệ thống:
throw new RuntimeException("Kết nối đến cổng thanh toán thất bại!"); xảy ra ngay sau khi đơn hàng đã được cập nhật.
Vì không có transaction, không có cơ chế rollback để hoàn tác thay đổi vừa ghi xuống DB.
Trừ tiền trong ví khách hàng:
Đoạn này không bao giờ được thực thi vì exception đã chặn luồng trước đó.
Kết quả: Đơn hàng bị cập nhật sang trạng thái "PAID" nhưng ví khách hàng không bị trừ tiền.
Nguyên nhân là thiếu vòng đời Transaction đầy đủ:
Không có session.beginTransaction() để bắt đầu transaction.
Không có transaction.commit() để xác nhận thay đổi.
Không có transaction.rollback() để hoàn tác khi xảy ra lỗi.