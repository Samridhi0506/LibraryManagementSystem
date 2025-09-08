package com.library.service;

import com.library.entity.Librarian;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.List;
import java.util.Collections;

public class LibrarianService {

    private static SessionFactory sessionFactory;

    static {
        try {
            sessionFactory = new Configuration().configure("hibernate.cfg.xml")
                    .addAnnotatedClass(Librarian.class)
                    .buildSessionFactory();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Add a librarian
    public void addLibrarian(String name, String email, String password) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            Librarian librarian = new Librarian();
            librarian.setName(name);
            librarian.setEmail(email);
            librarian.setPassword(password);

            session.persist(librarian); // Persist is preferred in Hibernate 6
            transaction.commit();

            System.out.println("Librarian added: " + librarian);
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    // Get a librarian by ID
    public Librarian getLibrarian(Long id) {
        try (Session session = sessionFactory.openSession()) {
            return session.find(Librarian.class, id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Get all librarians
    public List<Librarian> getAllLibrarians() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM Librarian", Librarian.class).list();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    // Update a librarian
    public void updateLibrarian(Long id, String name, String password) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            Librarian librarian = session.find(Librarian.class, id);
            if (librarian != null) {
                librarian.setName(name);
                librarian.setPassword(password);
                session.merge(librarian); // Use merge instead of deprecated update
                transaction.commit();
                System.out.println("Librarian updated: " + librarian);
            } else {
                System.out.println("Librarian with ID " + id + " not found.");
            }
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    // Delete a librarian
    public void deleteLibrarian(Long id) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            Librarian librarian = session.find(Librarian.class, id);
            if (librarian != null) {
                session.remove(librarian); // Use remove instead of deprecated delete
                transaction.commit();
                System.out.println("Librarian deleted: " + librarian);
            } else {
                System.out.println("Librarian with ID " + id + " not found.");
            }
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

      // Login method for librarian (by username or email + password)
public Librarian login(String usernameOrEmail, String password) {
    try (Session session = sessionFactory.openSession()) {
        String hql = "FROM Librarian l WHERE (l.name = :uname OR l.email = :uname) AND l.password = :pwd";
        return session.createQuery(hql, Librarian.class)
                .setParameter("uname", usernameOrEmail)
                .setParameter("pwd", password)
                .uniqueResult();
    } catch (Exception e) {
        e.printStackTrace();
        return null;
    }
}

    // Shutdown Hibernate
    public static void shutdown() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }
}
