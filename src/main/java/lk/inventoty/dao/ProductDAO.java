package lk.inventoty.dao;

import lk.inventoty.entity.Product;
import lk.inventoty.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;

public class ProductDAO {

    public boolean saveOrUpdateProducts(List<Product> invoiceProducts) {
        boolean isSuccess = false;
        org.hibernate.Session session = null;

        try {
            for (Product invProduct : invoiceProducts) {


                session = lk.inventoty.util.HibernateUtil.getSessionFactory().openSession();
                String hql = "from Product where name = :pname";
                Product existingProduct = session.createQuery(hql, Product.class)
                        .setParameter("pname", invProduct.getName())
                        .uniqueResult();
                session.close();

                if (existingProduct != null) {

                    System.out.println("🔄 Product found. Updating stock for: " + invProduct.getName());
                    updateProductStock(invProduct.getName(), invProduct.getQuantity());
                } else {

                    System.out.println("➕ New Product found. Saving to database: " + invProduct.getName());


                    if (invProduct.getMinStockLevel() == 0) {
                        invProduct.setMinStockLevel(10);
                    }

                    saveProduct(invProduct);
                }
            }
            isSuccess = true;
        } catch (Exception e) {
            e.printStackTrace();
            isSuccess = false;
        }

        return isSuccess;
    }

    public void saveProduct(Product product) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            session.save(product);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    // 2. AI use Stock  Update (Update Quantity)
    public void updateProductStock(String productName, int addedQuantity) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();


            String hql = "from Product where name = :pname";
            Product product = session.createQuery(hql, Product.class)
                    .setParameter("pname", productName)
                    .uniqueResult();

            if (product != null) {
                // current stock
                int currentQty = product.getQuantity();
                product.setQuantity(currentQty + addedQuantity);

                session.update(product); // Database එක Update කිරීම
                System.out.println("🚀 Stock Updated for: " + productName + " | New Qty: " + product.getQuantity());

                // 💡 (Low Stock Alert)
                if (product.getQuantity() <= product.getMinStockLevel()) {
                    System.out.println("⚠️ LOW STOCK ALERT: " + productName + " needs restructuring!");
                    // email  Method  Call
                }
            } else {
                System.out.println("❌ Product not found in database: " + productName);
            }

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }


    public List<Product> getAllProducts() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Product", Product.class).list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
