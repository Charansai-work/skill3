package com.example.main;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import com.example.entity.Product;
import com.example.util.HibernateUtil;

public class MainApp {

    public static void main(String[] args) {

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        // ✅ Insert Data (Hibernate 6 uses persist)
        session.persist(new Product("Laptop", "Electronics", 55000, 10));
        session.persist(new Product("Mobile", "Electronics", 20000, 15));
        session.persist(new Product("Shoes", "Fashion", 3000, 20));
        session.persist(new Product("Watch", "Accessories", 2500, 5));
        session.persist(new Product("Bag", "Fashion", 1500, 8));
        session.persist(new Product("Tablet", "Electronics", 30000, 7));

        tx.commit();

        // ✅ Sorting (Ascending)
        Query<Product> q1 = session.createQuery("FROM Product ORDER BY price ASC", Product.class);
        List<Product> list = q1.list();

        System.out.println("Sorted by Price (ASC):");
        for (Product p : list) {
            System.out.println(p.getName() + " " + p.getPrice());
        }

        // ✅ Sorting (Descending)
        Query<Product> q2 = session.createQuery("FROM Product ORDER BY price DESC", Product.class);
        System.out.println("\nSorted by Price (DESC):");
        q2.list().forEach(p -> System.out.println(p.getName() + " " + p.getPrice()));

        // ✅ Sort by Quantity
        Query<Product> q3 = session.createQuery("FROM Product ORDER BY quantity DESC", Product.class);
        System.out.println("\nSorted by Quantity:");
        q3.list().forEach(p -> System.out.println(p.getName() + " " + p.getQuantity()));

        // ✅ Pagination (First 3)
        Query<Product> q4 = session.createQuery("FROM Product", Product.class);
        q4.setFirstResult(0);
        q4.setMaxResults(3);

        System.out.println("\nFirst 3 Products:");
        q4.list().forEach(p -> System.out.println(p.getName()));

        // ✅ Pagination (Next 3)
        Query<Product> q5 = session.createQuery("FROM Product", Product.class);
        q5.setFirstResult(3);
        q5.setMaxResults(3);

        System.out.println("\nNext 3 Products:");
        q5.list().forEach(p -> System.out.println(p.getName()));

        // ✅ Count
        Query<Long> q6 = session.createQuery("SELECT COUNT(*) FROM Product", Long.class);
        System.out.println("\nTotal Products: " + q6.uniqueResult());

        // ✅ Min & Max
        Query<Object[]> q7 = session.createQuery("SELECT MIN(price), MAX(price) FROM Product", Object[].class);
        Object[] res = q7.uniqueResult();
        System.out.println("Min Price: " + res[0]);
        System.out.println("Max Price: " + res[1]);

        // ✅ Group By
        Query<Object[]> q8 = session.createQuery(
                "SELECT description, COUNT(*) FROM Product GROUP BY description", Object[].class);

        System.out.println("\nGroup By Description:");
        for (Object[] row : q8.list()) {
            System.out.println(row[0] + " -> " + row[1]);
        }

        // ✅ WHERE (Price Range)
        Query<Product> q9 = session.createQuery(
                "FROM Product WHERE price BETWEEN 2000 AND 30000", Product.class);

        System.out.println("\nProducts in Range:");
        q9.list().forEach(p -> System.out.println(p.getName()));

        // ✅ LIKE
        Query<Product> q10 = session.createQuery("FROM Product WHERE name LIKE 'M%'", Product.class);
        System.out.println("\nStarts with M:");
        q10.list().forEach(p -> System.out.println(p.getName()));

        session.close();
    }
}