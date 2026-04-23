package com.example.session14_ex05.repository;


import com.example.session14_ex05.model.Wallet;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

@Repository
public class WalletRepository {
    private final SessionFactory sessionFactory;

    public WalletRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public Wallet findByUserId(Long userId) {
        Session session = sessionFactory.openSession();
        try {
            return session.createQuery("FROM Wallet WHERE user.id = :userId", Wallet.class)
                    .setParameter("userId", userId)
                    .uniqueResult();
        } finally {
            session.close();
        }
    }

    public void update(Wallet wallet) {
        Session session = sessionFactory.openSession();
        org.hibernate.Transaction tx = session.beginTransaction();
        try {
            session.update(wallet);
            tx.commit();
        } catch (Exception e) {
            tx.rollback();
            throw e;
        } finally {
            session.close();
        }
    }
}