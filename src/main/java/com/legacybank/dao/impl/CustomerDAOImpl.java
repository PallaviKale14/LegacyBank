package com.legacybank.dao.impl;

import com.legacybank.dao.CustomerDAO;
import com.legacybank.exception.PersistenceUnavailableException;
import com.legacybank.model.Customer;
import org.hibernate.Criteria;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.criterion.Order;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CustomerDAOImpl implements CustomerDAO {

    private static final Logger LOGGER = Logger.getLogger(CustomerDAOImpl.class.getName());

    private SessionFactory sessionFactory;

    public void setSessionFactory(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public Customer save(final Customer customer) {
        return executeInTransaction("save", new SessionWork<Customer>() {
            public Customer execute(Session session) {
                session.save(customer);
                return customer;
            }
        });
    }

    public Customer findById(Long customerId) {
        return executeRead("find by ID", new SessionWork<Customer>() {
            public Customer execute(Session session) {
                return (Customer) session.get(Customer.class, customerId);
            }
        });
    }

    public List<Customer> findAll() {
        return executeRead("find all", new SessionWork<List<Customer>>() {
            @SuppressWarnings("unchecked")
            public List<Customer> execute(Session session) {
                Criteria criteria = session.createCriteria(Customer.class);
                criteria.addOrder(Order.asc("customerId"));
                return criteria.list();
            }
        });
    }

    public Customer update(final Customer customer) {
        return executeInTransaction("update", new SessionWork<Customer>() {
            public Customer execute(Session session) {
                Customer existing = (Customer) session.get(Customer.class, customer.getCustomerId());
                if (existing == null) {
                    return null;
                }

                existing.setFirstName(customer.getFirstName());
                existing.setLastName(customer.getLastName());
                existing.setEmail(customer.getEmail());
                existing.setPhone(customer.getPhone());
                return existing;
            }
        });
    }

    private Session openSession() {
        if (sessionFactory == null) {
            LOGGER.warning("Customer persistence requested before a Hibernate SessionFactory was configured.");
            throw new PersistenceUnavailableException(
                    "Customer persistence is unavailable until a Hibernate SessionFactory is configured.");
        }
        return sessionFactory.openSession();
    }

    private <T> T executeRead(String operation, SessionWork<T> work) {
        Session session = openSession();
        try {
            return work.execute(session);
        } catch (RuntimeException exception) {
            LOGGER.log(Level.SEVERE, "Customer " + operation + " operation failed.", exception);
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
            LOGGER.log(Level.SEVERE, "Customer " + operation + " operation failed.", exception);
            throw exception;
        } finally {
            session.close();
        }
    }

    private interface SessionWork<T> {
        T execute(Session session) throws HibernateException;
    }
}
