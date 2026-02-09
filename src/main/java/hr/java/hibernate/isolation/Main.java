package hr.java.hibernate.isolation;

import hr.java.hibernate.isolation.model.Product;
import hr.java.hibernate.isolation.util.HibernateUtil;
import hr.java.hibernate.isolation.util.TransactionIsolationLevel;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        // Postavljanje različitih razina izolacije za transakcije
        testIsolationLevel();
    }

    public static void testIsolationLevel() {
        // Postavljanje različitih razina izolacije za transakcije
        testIsolationLevel(TransactionIsolationLevel.READ_UNCOMMITTED);
        testIsolationLevel(TransactionIsolationLevel.READ_COMMITTED);
        testIsolationLevel(TransactionIsolationLevel.REPEATABLE_READ);
        testIsolationLevel(TransactionIsolationLevel.SERIALIZABLE);
    }

    public static void testIsolationLevel(TransactionIsolationLevel isolationLevel) {
        System.out.println("Testing Isolation Level: " + isolationLevel);

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Postavljanje razina izolacije za trenutnu transakciju
            Transaction transaction = session.beginTransaction();

            Product productToSave = new Product("Tekući račun", new BigDecimal(1000));
            Long productId = (Long) session.save(productToSave);

            session.doWork(connection -> {
                try {
                    connection.setTransactionIsolation(isolationLevel.getLevel());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });

            // Čitanje podataka iz baze
            Product product = session.get(Product.class, 1L);
            System.out.println("Read Product: " + product);

            // Simulacija čekanja prije ažuriranja
            System.out.println("Waiting before update...");
            try {
                Thread.sleep(5000); // 5 sekundi čekanja
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            // Ažuriranje podataka u bazi
            product.setPrice(product.getPrice().add(new BigDecimal(10)));
            session.update(product);

            // Potvrda transakcije
            transaction.commit();
        }
    }
}
