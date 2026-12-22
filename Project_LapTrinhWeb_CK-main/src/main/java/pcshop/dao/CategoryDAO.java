package pcshop.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import pcshop.business.product.Category;

import java.util.List;

public class CategoryDAO {

    public List<Category> findAll() {
        EntityManager em = DBUtil.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM Category c ORDER BY c.name ASC", Category.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Category> findAllActive() {
        EntityManager em = DBUtil.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM Category c WHERE c.isActive = true ORDER BY c.name ASC", Category.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public long countProductsInCategory(int categoryId) {
        EntityManager em = DBUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT COUNT(p) FROM Product p WHERE p.category.id = :catId",
                            Long.class)
                    .setParameter("catId", categoryId)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    public Category findById(int id) {
        EntityManager em = DBUtil.getEntityManager();
        try {
            return em.find(Category.class, id);
        } finally {
            em.close();
        }
    }

    public void save(Category category) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(category);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void update(Category category) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(category);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void delete(int id) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Category category = em.find(Category.class, id);
            if (category != null) {
                em.remove(category);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public long countAll() {
        EntityManager em = DBUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(c) FROM Category c", Long.class)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }
}
