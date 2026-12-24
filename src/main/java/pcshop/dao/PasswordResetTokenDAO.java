package pcshop.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import pcshop.business.user.PasswordResetToken;

import java.util.Date;
import java.util.List;

public class PasswordResetTokenDAO {

    public void save(PasswordResetToken token) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(token);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void invalidateByEmail(String email) {
        if (email == null || email.isBlank()) {
            return;
        }
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createQuery(
                            "UPDATE PasswordResetToken t SET t.used = true "
                                    + "WHERE LOWER(t.email) = :email AND t.used = false")
                    .setParameter("email", email.trim().toLowerCase())
                    .executeUpdate();
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public PasswordResetToken findValidToken(String email, String otpCode) {
        if (email == null || email.isBlank() || otpCode == null || otpCode.isBlank()) {
            return null;
        }
        EntityManager em = DBUtil.getEntityManager();
        try {
            List<PasswordResetToken> list = em.createQuery(
                            "SELECT t FROM PasswordResetToken t "
                                    + "WHERE LOWER(t.email) = :email "
                                    + "AND t.otpCode = :otpCode "
                                    + "AND t.used = false "
                                    + "AND t.expiresAt > :now "
                                    + "ORDER BY t.id DESC",
                            PasswordResetToken.class)
                    .setParameter("email", email.trim().toLowerCase())
                    .setParameter("otpCode", otpCode.trim())
                    .setParameter("now", new Date())
                    .setMaxResults(1)
                    .getResultList();
            return list.isEmpty() ? null : list.get(0);
        } finally {
            em.close();
        }
    }

    public void markUsed(int tokenId) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            PasswordResetToken token = em.find(PasswordResetToken.class, tokenId);
            if (token != null) {
                token.setUsed(true);
                em.merge(token);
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
