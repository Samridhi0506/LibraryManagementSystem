package com.library.service;

import com.library.entity.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.List;
import java.util.Collections;

public class UserService {

    private static SessionFactory sessionFactory;

    static {
        try {
            sessionFactory = new Configuration().configure("hibernate.cfg.xml")
                    .addAnnotatedClass(User.class)
                    .buildSessionFactory();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Add a new user
    public void addUser(String name, String email, String phone, String password) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            User user = new User();
            user.setName(name);
            user.setEmail(email);
            user.setPhone(phone);
            user.setPassword(password);

            session.persist(user); // persist tracks new entity
            transaction.commit();
            System.out.println("User added: " + user);

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    // Fetch user by ID
    public User getUser(Long id) {
        try (Session session = sessionFactory.openSession()) {
            return session.find(User.class, id); // Hibernate 6 compliant
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Fetch all users
    public List<User> getAllUsers() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM User", User.class).list();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    // Update user info
    public void updateUser(Long id, String name, String phone) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            User user = session.find(User.class, id);
            if (user != null) {
                user.setName(name);
                user.setPhone(phone);
                // no need to call update(), changes are tracked automatically
                transaction.commit();
                System.out.println("User updated: " + user);
            } else {
                System.out.println("User with ID " + id + " not found.");
            }

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    // Delete a user
    public void deleteUser(Long id) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            User user = session.find(User.class, id);
            if (user != null) {
                session.remove(user); // Hibernate 6 compliant
                transaction.commit();
                System.out.println("User deleted: " + user);
            } else {
                System.out.println("User with ID " + id + " not found.");
            }

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

        // Login method for user (by username or email + password)
    public User login(String usernameOrEmail, String password) {
        try (Session session = sessionFactory.openSession()) {
            String hql = "FROM User u WHERE (u.name = :uname OR u.email = :uname) AND u.password = :pwd";
            return session.createQuery(hql, User.class)
                    .setParameter("uname", usernameOrEmail)
                    .setParameter("pwd", password)
                    .uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    // Close session factory when app shuts down
    public static void shutdown() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }
}
