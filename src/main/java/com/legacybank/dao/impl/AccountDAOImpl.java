package com.legacybank.dao.impl;

import com.legacybank.dao.AccountDAO;
import com.legacybank.exception.PersistenceUnavailableException;
import com.legacybank.model.Account;
import org.hibernate.Criteria;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;

import java.math.BigDecimal;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AccountDAOImpl implements AccountDAO {

    private static final Logger LOGGER = Logger.getLogger(AccountDAOImpl.class.getName());
    private static final String ACCOUNT_NUMBER_SEQUENCE_SQL =
            "select ACCOUNT_NUMBER_SEQ.nextval from dual";

    private SessionFactory sessionFactory;

    public void setSessionFactory(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public Account save(final Account account) {
        return executeInTransaction("save", new SessionWork<Account>() {
            public Account execute(Session session) {
                if (account.getAccountNumber() == null
                        || account.getAccountNumber().trim().length() == 0) {
                    account.setAccountNumber(nextAccountNumber(session));
                }
                session.save(account);
                return account;
            }
        });
    }

    public Account findById(final Long accountId) {
        return executeRead("find by ID", new SessionWork<Account>() {
            public Account execute(Session session) {
                return (Account) session.get(Account.class, accountId);
            }
        });
    }

    public BigDecimal getBalanceByAccountId(final Long accountId) {
        return executeRead("find balance by account ID", new SessionWork<BigDecimal>() {
            public BigDecimal execute(Session session) {
                Criteria criteria = session.createCriteria(Account.class);
                criteria.setProjection(Projections.property("balance"));
                criteria.add(Restrictions.idEq(accountId));
                return (BigDecimal) criteria.uniqueResult();
            }
        });
    }

    public List<Account> findByCustomerId(final Long customerId) {
        return executeRead("find by customer ID", new SessionWork<List<Account>>() {
            @SuppressWarnings("unchecked")
            public List<Account> execute(Session session) {
                Criteria criteria = session.createCriteria(Account.class);
                criteria.createAlias("customer", "customer");
                criteria.add(Restrictions.eq("customer.customerId", customerId));
                criteria.addOrder(Order.asc("accountId"));
                return criteria.list();
            }
        });
    }

    public String generateAccountNumber() {
        return executeRead("generate account number", new SessionWork<String>() {
            public String execute(Session session) {
                return nextAccountNumber(session);
            }
        });
    }

    private String nextAccountNumber(Session session) {
        Object sequenceValue = session.createSQLQuery(ACCOUNT_NUMBER_SEQUENCE_SQL).uniqueResult();
        if (!(sequenceValue instanceof Number)) {
            throw new HibernateException("Oracle account number sequence returned an invalid value.");
        }
        return sequenceValue.toString();
    }

    private Session openSession() {
        if (sessionFactory == null) {
            LOGGER.warning("Account persistence requested before a Hibernate SessionFactory was configured.");
            throw new PersistenceUnavailableException(
                    "Account persistence is unavailable until a Hibernate SessionFactory is configured.");
        }
        return sessionFactory.openSession();
    }

    private <T> T executeRead(String operation, SessionWork<T> work) {
        Session session = openSession();
        try {
            return work.execute(session);
        } catch (RuntimeException exception) {
            LOGGER.log(Level.SEVERE, "Account " + operation + " operation failed.", exception);
            throw exception;
        } finally {
            session.close();
        }
    }

    private <T> T executeInTransaction(String operation, SessionWork<T> work) {
        Session session = openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            T result = work.execute(session);
            transaction.commit();
            return result;
        } catch (RuntimeException exception) {
            if (transaction != null && transaction.isActive()) {
                try {
                    transaction.rollback();
                } catch (RuntimeException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
            }
            LOGGER.log(Level.SEVERE, "Account " + operation + " operation failed.", exception);
            throw exception;
        } finally {
            session.close();
        }
    }

    private interface SessionWork<T> {
        T execute(Session session) throws HibernateException;
    }
}
