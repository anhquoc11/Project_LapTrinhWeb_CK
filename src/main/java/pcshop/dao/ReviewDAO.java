package pcshop.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import pcshop.business.product.Review;

import java.util.List;

public class ReviewDAO {

    public List<Review> findByProductId(int productId) {
        EntityManager em = DBUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Review r WHERE r.product.id = :productId ORDER BY r.createdAt DESC",
                            Review.class)
                    .setParameter("productId", productId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public double getAverageRating(int productId) {
        EntityManager em = DBUtil.getEntityManager();
        try {
            Double avg = em.createQuery(
                            "SELECT COALESCE(AVG(r.rating), 0.0) FROM Review r WHERE r.product.id = :productId",
                            Double.class)
                    .setParameter("productId", productId)
                    .getSingleResult();
            return avg != null ? avg : 0.0;
        } finally {
            em.close();
        }
    }

    public long countByProductId(int productId) {
        EntityManager em = DBUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT COUNT(r) FROM Review r WHERE r.product.id = :productId",
                            Long.class)
                    .setParameter("productId", productId)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    public Review findById(int id) {
        EntityManager em = DBUtil.getEntityManager();
        try {
            return em.find(Review.class, id);
        } finally {
            em.close();
        }
    }

    public void save(Review review) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(review);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void update(Review review) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(review);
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
            Review review = em.find(Review.class, id);
            if (review != null) {
                em.remove(review);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
