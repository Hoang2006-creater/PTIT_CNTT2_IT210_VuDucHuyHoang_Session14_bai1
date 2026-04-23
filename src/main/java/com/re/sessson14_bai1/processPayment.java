package com.re.sessson14_bai1;

import jakarta.websocket.Session;
import org.hibernate.Transaction;
import org.springframework.core.annotation.Order;

import java.io.IOException;
public class processPayment {
    public processPayment(Long orderId, Long walletId, double totalAmount) throws IOException {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            // Bắt đầu transaction
            tx = session.beginTransaction();
            Order order = session.get(Order.class, orderId);
            order.setStatus("PAID");
            session.update(order);

            if (true)
                throw new RuntimeException("Kết nối đến cổng thanh toán thất bại!");

            Wallet wallet = session.get(Wallet.class, walletId);
            wallet.setBalance(wallet.getBalance() - totalAmount);
            session.update(wallet);

            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Lỗi hệ thống: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}


