package com.inventory.main;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import com.inventory.dao.ProductDAO;
import com.inventory.entity.Product;
import com.inventory.loader.ProductDataLoader;
import com.inventory.util.HibernateUtil;
public class App {
    public static void main(String[] args) {
    	    SessionFactory factory = HibernateUtil.getSessionFactory();
    	    Session session = factory.openSession();
    	    
    	    ProductDataLoader.loadSampleProducts(session);
    	    
    	    session.close();
    	    factory.close();

    }
}
