package org.example.javaweb_ss14_bai1;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class PaymentService {

    public void processPayment(Long orderId, Long walletId, double totalAmount) {
        Transaction tx = null;

        try (Session session = HibernateUtils.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Order order = session.get(Order.class, orderId);
            if (order == null) {
                throw new RuntimeException("Không tìm thấy đơn hàng");
            }
            Wallet wallet = session.get(Wallet.class, walletId);
            if (wallet == null) {
                throw new RuntimeException("Không tìm thấy ví");
            }
            if (wallet.getBalance() < totalAmount) {
                throw new RuntimeException("Không đủ tiền");
            }

            wallet.setBalance(wallet.getBalance() - totalAmount);
            session.update(wallet);
            order.setStatus("PAID");
            session.update(order);
            tx.commit();

            System.out.println("Thanh toán thành công");

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }

            System.out.println("Thanh toán thất bại: " + e.getMessage());
        }
    }
}
