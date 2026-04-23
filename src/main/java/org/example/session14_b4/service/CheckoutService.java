package org.example.session14_b4.service;

import org.example.session14_b4.model.Order;
import org.example.session14_b4.model.Product;
import org.example.session14_b4.util.HibernateUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDateTime;

public class CheckoutService {
    public void reserveProduct(Long productId, int quantity) {

        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Product product = session.get(Product.class, productId);
            if (product == null){
                throw new RuntimeException("Sản phẩm không tồn tại");
            }
            if (product.getStock() < quantity){
                throw new RuntimeException("Không đủ hàng");
            }
            product.setStock(product.getStock() - quantity);
            session.update(product);

            Order order = new Order();
            order.setProductId(productId);
            order.setQuantity(quantity);
            order.setStatus("PENDING");
            order.setExpireTime(LocalDateTime.now().plusMinutes(15));
            session.save(order);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println(e.getMessage());
        } finally {
            session.close();
        }
    }
}
