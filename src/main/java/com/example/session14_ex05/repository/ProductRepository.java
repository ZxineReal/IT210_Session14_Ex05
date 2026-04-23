package com.example.session14_ex05.repository;

import com.example.session14_ex05.model.Product;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class ProductRepository {
    private final SessionFactory sessionFactory;

    public ProductRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<Product> findAll() {
        Session session = sessionFactory.openSession();
        try {
            return session.createQuery("FROM Product", Product.class).getResultList();
        } finally {
            session.close();
        }
    }

    public Product findById(Long id) {
        Session session = sessionFactory.openSession();
        try {
            return session.get(Product.class, id);
        } finally {
            session.close();
        }
    }

    public void update(Product product) {
        Session session = sessionFactory.openSession();
        org.hibernate.Transaction tx = session.beginTransaction();
        try {
            session.update(product);
            tx.commit();
        } catch (Exception e) {
            tx.rollback();
            throw e;
        } finally {
            session.close();
        }
    }
}