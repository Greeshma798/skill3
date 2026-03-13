package com.inventory.demo;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;

import com.inventory.entity.Product;
import com.inventory.loader.ProductDataLoader;
import com.inventory.util.HibernateUtil;

public class HQLDemo {

    public static void main(String[] args) {

        SessionFactory factory = HibernateUtil.getSessionFactory();
        Session session = factory.openSession();

        try {

            // Load sample data (run once)
            ProductDataLoader.loadSampleProducts(session);

            // Sorting
            sortProductsByPriceAscending(session);
            sortProductsByPriceDescending(session);

            // Sort by quantity
            sortProductsByQuantityDescending(session);

            // Pagination
            getFirstThreeProducts(session);
            getNextThreeProducts(session);

            // Aggregates
            countTotalProducts(session);
            countProductsInStock(session);
            countProductsByDescription(session);
            findMinMaxPrice(session);

            // Group By
            groupProductsByDescription(session);

            // Price range filter
            filterProductsByPriceRange(session,20,100);

            // LIKE queries
            findProductsStartingWith(session,"D");
            findProductsEndingWith(session,"p");
            findProductsContaining(session,"Desk");
            findProductsByNameLength(session,5);

        } finally {
            session.close();
            factory.close();
        }
    }

    // Sort price ASC
    public static void sortProductsByPriceAscending(Session session){

        Query<Product> query=session.createQuery(
                "FROM Product ORDER BY price ASC",Product.class);

        List<Product> list=query.list();

        System.out.println("\nProducts Price ASC");
        list.forEach(System.out::println);
    }

    // Sort price DESC
    public static void sortProductsByPriceDescending(Session session){

        Query<Product> query=session.createQuery(
                "FROM Product ORDER BY price DESC",Product.class);

        List<Product> list=query.list();

        System.out.println("\nProducts Price DESC");
        list.forEach(System.out::println);
    }

    // Sort by quantity
    public static void sortProductsByQuantityDescending(Session session){

        Query<Product> query=session.createQuery(
                "FROM Product ORDER BY quantity DESC",Product.class);

        List<Product> list=query.list();

        System.out.println("\nProducts Quantity DESC");
        list.forEach(System.out::println);
    }

    // Pagination first 3
    public static void getFirstThreeProducts(Session session){

        Query<Product> query=session.createQuery("FROM Product",Product.class);
        query.setFirstResult(0);
        query.setMaxResults(3);

        List<Product> list=query.list();

        System.out.println("\nFirst 3 Products");
        list.forEach(System.out::println);
    }

    // Pagination next 3
    public static void getNextThreeProducts(Session session){

        Query<Product> query=session.createQuery("FROM Product",Product.class);
        query.setFirstResult(3);
        query.setMaxResults(3);

        List<Product> list=query.list();

        System.out.println("\nNext 3 Products");
        list.forEach(System.out::println);
    }

    // Count products
    public static void countTotalProducts(Session session){

        Long count=session.createQuery(
                "SELECT COUNT(p) FROM Product p",Long.class)
                .uniqueResult();

        System.out.println("\nTotal Products: "+count);
    }

    // Count quantity >0
    public static void countProductsInStock(Session session){

        Long count=session.createQuery(
                "SELECT COUNT(p) FROM Product p WHERE p.quantity>0",Long.class)
                .uniqueResult();

        System.out.println("Products in stock: "+count);
    }

    // Group count by description
    public static void countProductsByDescription(Session session){

        Query<Object[]> query=session.createQuery(
                "SELECT description, COUNT(*) FROM Product GROUP BY description",
                Object[].class);

        List<Object[]> list=query.list();

        System.out.println("\nProducts Grouped by Description");

        for(Object[] row:list){
            System.out.println(row[0]+" : "+row[1]);
        }
    }

    // Min and Max price
    public static void findMinMaxPrice(Session session){

        Object[] result=session.createQuery(
                "SELECT MIN(price), MAX(price) FROM Product",Object[].class)
                .uniqueResult();

        System.out.println("\nMin Price: "+result[0]);
        System.out.println("Max Price: "+result[1]);
    }

    // Group products
    public static void groupProductsByDescription(Session session){

        Query<Object[]> query=session.createQuery(
                "SELECT description,name,price FROM Product ORDER BY description",
                Object[].class);

        List<Object[]> list=query.list();

        System.out.println("\nGrouped Products");

        for(Object[] row:list){
            System.out.println(row[0]+" - "+row[1]+" : "+row[2]);
        }
    }

    // Price range filter
    public static void filterProductsByPriceRange(Session session,double min,double max){

        Query<Product> query=session.createQuery(
                "FROM Product WHERE price BETWEEN :min AND :max",
                Product.class);

        query.setParameter("min",min);
        query.setParameter("max",max);

        List<Product> list=query.list();

        System.out.println("\nProducts between "+min+" and "+max);

        list.forEach(System.out::println);
    }

    // LIKE start
    public static void findProductsStartingWith(Session session,String prefix){

        Query<Product> query=session.createQuery(
                "FROM Product WHERE name LIKE :pattern",Product.class);

        query.setParameter("pattern",prefix+"%");

        query.list().forEach(p->System.out.println(p.getName()));
    }

    // LIKE end
    public static void findProductsEndingWith(Session session,String suffix){

        Query<Product> query=session.createQuery(
                "FROM Product WHERE name LIKE :pattern",Product.class);

        query.setParameter("pattern","%"+suffix);

        query.list().forEach(p->System.out.println(p.getName()));
    }

    // LIKE contains
    public static void findProductsContaining(Session session,String text){

        Query<Product> query=session.createQuery(
                "FROM Product WHERE name LIKE :pattern",Product.class);

        query.setParameter("pattern","%"+text+"%");

        query.list().forEach(p->System.out.println(p.getName()));
    }

    // Name length
    public static void findProductsByNameLength(Session session,int length){

        Query<Product> query=session.createQuery(
                "FROM Product WHERE LENGTH(name)=:len",Product.class);

        query.setParameter("len",length);

        query.list().forEach(p->System.out.println(p.getName()));
    }
}