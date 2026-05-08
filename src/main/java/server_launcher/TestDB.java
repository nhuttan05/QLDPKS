package server_launcher;

import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;

public class TestDB {
    public static void main(String[] args) {
        try {
            System.out.println("Testing Database Connection...");
            EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
            System.out.println("Success! Connection established.");
            em.close();
        } catch (Exception e) {
            System.err.println("Database Connection Failed!");
            e.printStackTrace();
        }
    }
}
