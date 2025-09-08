package com.library.service;

import com.library.entity.Book;
import com.library.entity.Category;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.List;

public class BookService {

    private static SessionFactory sessionFactory;

    static {
        try {
            sessionFactory = new Configuration().configure("hibernate.cfg.xml")
                    .addAnnotatedClass(Book.class)
                    .addAnnotatedClass(Category.class)
                    .buildSessionFactory();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addBook(String name, String author, double price, Category category) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            Book book = new Book(name, author, price, category);
            session.persist(book);  // tracked automatically

            transaction.commit();
            System.out.println("Book added: " + book);

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

   // Get book by ID
public Book getBook(Long id) {
    try (Session session = sessionFactory.openSession()) {
        return session.find(Book.class, id);
    } catch (Exception e) {
        e.printStackTrace();
        return null;
    }
}

    public List<Book> getAllBooks() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM Book", Book.class).list();
        }
    }

    public void updateBook(Long id, String name, double price) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            Book book = session.find(Book.class, id);
            if (book != null) {
                book.setName(name);
                book.setPrice(price);
                // No explicit session.update() needed; entity is tracked
                transaction.commit();
                System.out.println("Book updated: " + book);
            } else {
                System.out.println("Book not found: " + id);
            }

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    public void deleteBook(Long id) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            Book book = session.find(Book.class, id);
            if (book != null) {
                session.remove(book); // Hibernate 6 replacement for delete()
                transaction.commit();
                System.out.println("Book deleted: " + book);
            } else {
                System.out.println("Book not found: " + id);
            }

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    public List<Book> getBooksByCategory(Long categoryId) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM Book b WHERE b.category.id = :cid", Book.class)
                    .setParameter("cid", categoryId)
                    .list();
        }
    }

    public static void shutdown() {
        if (sessionFactory != null) sessionFactory.close();
    }
}
