package org.example.javaweb_ss14_bai1;
import org.hibernate.Session;
import org.hibernate.Transaction;
public void processPayment(Long orderId, Long walletId, double totalAmount) {
    Session session = HibernateUtils.getSessionFactory().openSession();
    Transaction transaction = null;

    try {
        transaction = session.beginTransaction();

        Order order = session.get(Order.class, orderId);
        if (order == null) {
            throw new RuntimeException("Không tìm thấy đơn hàng!");
        }

        Wallet wallet = session.get(Wallet.class, walletId);
        if (wallet == null) {
            throw new RuntimeException("Không tìm thấy ví khách hàng!");
        }

        if (wallet.getBalance() < totalAmount) {
            throw new RuntimeException("Số dư ví không đủ!");
        }

        wallet.setBalance(wallet.getBalance() - totalAmount);
        session.update(wallet);

        order.setStatus("PAID");
        session.update(order);
        transaction.commit();

        System.out.println("Thanh toán thành công!");

    } catch (Exception e) {
        if (transaction != null && transaction.isActive()) {
            transaction.rollback();
        }

        System.out.println("Lỗi hệ thống: " + e.getMessage());

    } finally {
        session.close();
    }
}