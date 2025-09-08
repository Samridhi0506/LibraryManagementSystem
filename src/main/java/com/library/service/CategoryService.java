package com.library.service;

import com.library.entity.Category;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import java.util.List;
import java.util.Collections;


public class CategoryService {

    private static SessionFactory sessionFactory;

    static {
        try {
            sessionFactory = new Configuration().configure("hibernate.cfg.xml")
                    .addAnnotatedClass(Category.class)
                    .buildSessionFactory();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addCategory(String categoryName) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            Category category = new Category();
            category.setName(categoryName);

            session.persist(category);
            transaction.commit();

            System.out.println("Category added: " + categoryName);

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

// Fetch a category by ID
public Category getCategory(Long id) {
    try (Session session = sessionFactory.openSession()) {
        return session.get(Category.class, id);
    } catch (Exception e) {
        e.printStackTrace();
        return null;
    }
}

// Get category by name
public Category getCategoryByName(String name) {
    try (Session session = sessionFactory.openSession()) {
        String hql = "FROM Category c WHERE c.name = :name";
        return session.createQuery(hql, Category.class)
                .setParameter("name", name)
                .uniqueResult();
    } catch (Exception e) {
        e.printStackTrace();
        return null;
    }
}

public List<Category> getAllCategories() {
    try (Session session = sessionFactory.openSession()) {
        return session.createQuery("FROM Category", Category.class).list();
    } catch (Exception e) {
        e.printStackTrace();
        return Collections.emptyList();
    }
}

public void updateCategory(Long id, String newName) {
    Transaction transaction = null;
    try (Session session = sessionFactory.openSession()) {
        transaction = session.beginTransaction();

        Category category = session.find(Category.class, id); // use find instead of get
        if (category != null) {
            category.setName(newName);
            session.merge(category); // merge instead of update
            transaction.commit();
            System.out.println("Category updated: " + category);
        } else {
            System.out.println("Category with ID " + id + " not found.");
        }

    } catch (Exception e) {
        if (transaction != null) transaction.rollback();
        e.printStackTrace();
    }
}

public void deleteCategory(Long id) {
    Transaction transaction = null;
    try (Session session = sessionFactory.openSession()) {
        transaction = session.beginTransaction();

        Category category = session.find(Category.class, id); // use find instead of get
        if (category != null) {
            session.remove(category); // remove instead of delete
            transaction.commit();
            System.out.println("Category deleted: " + category);
        } else {
            System.out.println("Category with ID " + id + " not found.");
        }

    } catch (Exception e) {
        if (transaction != null) transaction.rollback();
        e.printStackTrace();
    }
}


    // Optional: close session factory when app shuts down
    public static void shutdown() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }
}
