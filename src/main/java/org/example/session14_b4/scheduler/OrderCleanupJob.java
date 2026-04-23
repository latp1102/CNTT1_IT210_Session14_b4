package org.example.session14_b4.scheduler;

import org.example.session14_b4.model.Order;
import org.example.session14_b4.model.Product;
import org.example.session14_b4.util.HibernateUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDateTime;
import java.util.List;

public class OrderCleanupJob {
    @Scheduled(fixedRate = 60000)
    public void releaseExpiredOrders() {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        try {
            List<Order> expiredOrders = session.createQuery("FROM Order WHERE status='PENDING' AND expireTime < :now", Order.class).setParameter("now", LocalDateTime.now()).list();
            for (Order order : expiredOrders) {
                Product product = session.get(Product.class, order.getProductId());
                if (product != null) {
                    product.setStock(product.getStock() + order.getQuantity());
                    session.update(product);
                }
                order.setStatus("EXPIRED");
                session.update(order);
            }
            tx.commit();
        } catch (Exception e) {
            tx.rollback();
        } finally {
            session.close();
        }
    }
}
