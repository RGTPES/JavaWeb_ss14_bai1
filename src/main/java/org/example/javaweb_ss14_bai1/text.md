# Phân tích lỗi Transaction

## 1. Trace code hiện tại

Khi gọi:

processPayment(orderId, walletId, totalAmount)

Luồng chạy như sau:

1. Mở Session:

Session session = HibernateUtils.getSessionFactory().openSession();

2. Lấy đơn hàng từ database:

Order order = session.get(Order.class, orderId);

3. Cập nhật trạng thái đơn hàng thành PAID:

order.setStatus("PAID");
session.update(order);

4. Hệ thống phát sinh lỗi:

throw new RuntimeException("Kết nối đến cổng thanh toán thất bại!");

5. Chương trình nhảy vào catch:

catch (Exception e) {
System.out.println("Lỗi hệ thống: " + e.getMessage());
}

6. Session bị đóng:

session.close();

## 2. Vì sao đơn hàng bị sai trạng thái?

Vấn đề nằm ở chỗ code hiện tại KHÔNG quản lý Transaction thủ công.

Đoạn code thiếu:

- session.beginTransaction()
- transaction.commit()
- transaction.rollback()

Khi không có Transaction rõ ràng, việc cập nhật Order có thể đã được Hibernate flush xuống database trước khi lỗi xảy ra.

Kết quả:

- Order đã bị đổi trạng thái thành PAID
- Wallet chưa bị trừ tiền
- Dữ liệu bị sai lệch

Đây là lỗi mất tính nguyên tử của giao dịch.

## 3. Transaction đúng phải như thế nào?

Hai thao tác sau phải nằm trong cùng một Transaction:

1. Cập nhật trạng thái Order thành PAID
2. Trừ tiền trong Wallet

Nếu cả hai thao tác đều thành công:

commit();

Nếu một thao tác bị lỗi:

rollback();

Khi rollback, database sẽ quay lại trạng thái ban đầu.

## 4. Kết luận

Code hiện tại sai vì cập nhật Order và trừ Wallet không nằm trong một Transaction duy nhất.

Cần dùng:

Transaction tx = session.beginTransaction();

Sau khi xử lý thành công thì:

tx.commit();

Nếu có lỗi thì:

tx.rollback();

Như vậy nếu ví lỗi hoặc không đủ tiền, đơn hàng sẽ không bị đổi sang trạng thái PAID.