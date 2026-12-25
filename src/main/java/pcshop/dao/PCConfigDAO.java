package pcshop.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import pcshop.business.pcbuilder.UserPCConfig;

import java.util.List;

public class PCConfigDAO {

    public UserPCConfig findByUserId(int userId) {
        EntityManager em = DBUtil.getEntityManager();
        try {
            List<UserPCConfig> list = em.createQuery(
                            "SELECT c FROM UserPCConfig c WHERE c.userId = :userId ORDER BY c.id DESC",
                            UserPCConfig.class)
                    .setParameter("userId", userId)
                    .setMaxResults(1)
                    .getResultList();
            return list.isEmpty() ? null : list.get(0);
        } finally {
            em.close();
        }
    }

    public void save(UserPCConfig config) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(config);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public UserPCConfig update(UserPCConfig config) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            UserPCConfig merged = em.merge(config);
            tx.commit();
            return merged;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void deleteByUserId(int userId) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createQuery("DELETE FROM UserPCConfig c WHERE c.userId = :userId")
                    .setParameter("userId", userId)
                    .executeUpdate();
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
