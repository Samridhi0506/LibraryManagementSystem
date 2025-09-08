
package com.library.service;

import com.library.entity.*;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.time.LocalDate;
import java.util.List;
import java.util.Collections;

public class UserBookIssueService {

    private static SessionFactory sessionFactory;

    static {
        try {
            sessionFactory = new Configuration().configure("hibernate.cfg.xml")
                    .addAnnotatedClass(UserBookIssue.class)
                    .addAnnotatedClass(User.class)
                    .addAnnotatedClass(Book.class)
                    .addAnnotatedClass(Librarian.class)
                    .addAnnotatedClass(Category.class)
                    .buildSessionFactory();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Add a new book issue
    public void addIssue(UserBookIssue issue) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.persist(issue);
            transaction.commit();
            System.out.println("Book issue added: " + issue);
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    // Get issue by ID
    public UserBookIssue getIssue(Long id) {
        try (Session session = sessionFactory.openSession()) {
            return session.find(UserBookIssue.class, id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Get all issues
    public List<UserBookIssue> getAllIssues() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM UserBookIssue", UserBookIssue.class).list();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    // Get issues by user ID
    public List<UserBookIssue> getIssuesByUserId(Long userId) {
        try (Session session = sessionFactory.openSession()) {
            String hql = "FROM UserBookIssue ubi WHERE ubi.user.id = :userId";
            return session.createQuery(hql, UserBookIssue.class)
                    .setParameter("userId", userId)
                    .list();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    // Get issues by book ID
    public List<UserBookIssue> getIssuesByBookId(Long bookId) {
        try (Session session = sessionFactory.openSession()) {
            String hql = "FROM UserBookIssue ubi WHERE ubi.book.id = :bookId";
            return session.createQuery(hql, UserBookIssue.class)
                    .setParameter("bookId", bookId)
                    .list();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    // Get active issues (not returned yet)
    public List<UserBookIssue> getActiveIssues() {
        try (Session session = sessionFactory.openSession()) {
            String hql = "FROM UserBookIssue ubi WHERE ubi.status = 'ISSUED'";
            return session.createQuery(hql, UserBookIssue.class).list();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    // Return a book
    public void returnBook(Long issueId) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            UserBookIssue issue = session.find(UserBookIssue.class, issueId);
            if (issue != null && "ISSUED".equals(issue.getStatus())) {
                issue.setStatus("RETURNED");
                issue.setReturnDate(LocalDate.now());
                transaction.commit();
                System.out.println("Book returned successfully: " + issue);
            } else {
                System.out.println("Issue not found or already returned.");
            }

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    // Check if a specific book is currently issued to a user
    public boolean isBookIssuedToUser(Long userId, Long bookId) {
        try (Session session = sessionFactory.openSession()) {
            String hql = "FROM UserBookIssue ubi WHERE ubi.user.id = :userId AND ubi.book.id = :bookId AND ubi.status = 'ISSUED'";
            UserBookIssue issue = session.createQuery(hql, UserBookIssue.class)
                    .setParameter("userId", userId)
                    .setParameter("bookId", bookId)
                    .uniqueResult();
            return issue != null;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get overdue books (past return date)
    public List<UserBookIssue> getOverdueBooks() {
        try (Session session = sessionFactory.openSession()) {
            String hql = "FROM UserBookIssue ubi WHERE ubi.status = 'ISSUED' AND ubi.returnDate < :currentDate";
            return session.createQuery(hql, UserBookIssue.class)
                    .setParameter("currentDate", LocalDate.now())
                    .list();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    // Update issue status
    public void updateIssueStatus(Long issueId, String status) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            UserBookIssue issue = session.find(UserBookIssue.class, issueId);
            if (issue != null) {
                issue.setStatus(status);
                if ("RETURNED".equals(status)) {
                    issue.setReturnDate(LocalDate.now());
                }
                transaction.commit();
                System.out.println("Issue status updated: " + issue);
            } else {
                System.out.println("Issue with ID " + issueId + " not found.");
            }

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    // Delete an issue record
    public void deleteIssue(Long issueId) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            UserBookIssue issue = session.find(UserBookIssue.class, issueId);
            if (issue != null) {
                session.remove(issue);
                transaction.commit();
                System.out.println("Issue deleted: " + issue);
            } else {
                System.out.println("Issue with ID " + issueId + " not found.");
            }

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    // Close session factory when app shuts down
    public static void shutdown() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }
}
