package com.sashka11111.finance.dao;

import com.sashka11111.finance.config.HibernateUtil;
import com.sashka11111.finance.entity.Account;
import com.sashka11111.finance.entity.Transaction;
import org.hibernate.Session;

import java.util.List;

public class TransactionDAO {

    public List<Transaction> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Transaction order by date desc, id desc", Transaction.class).list();
        }
    }

    public void save(Transaction transaction) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            org.hibernate.Transaction tx = session.beginTransaction();
            Account account = session.get(Account.class, transaction.getAccount().getId());
            account.setBalance(account.getBalance().add(transaction.getSignedAmount()));
            transaction.setAccount(account);
            session.persist(transaction);
            tx.commit();
        }
    }

    public void update(Transaction transaction) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            org.hibernate.Transaction tx = session.beginTransaction();
            Transaction old = session.get(Transaction.class, transaction.getId());
            old.getAccount().setBalance(old.getAccount().getBalance().subtract(old.getSignedAmount()));

            Account newAccount = session.get(Account.class, transaction.getAccount().getId());
            newAccount.setBalance(newAccount.getBalance().add(transaction.getSignedAmount()));
            transaction.setAccount(newAccount);

            session.merge(transaction);
            tx.commit();
        }
    }

    public void delete(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            org.hibernate.Transaction tx = session.beginTransaction();
            Transaction transaction = session.get(Transaction.class, id);
            if (transaction != null) {
                Account account = transaction.getAccount();
                account.setBalance(account.getBalance().subtract(transaction.getSignedAmount()));
                session.remove(transaction);
            }
            tx.commit();
        }
    }
}
