package pcshop.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import pcshop.business.voucher.ProductVoucher;
import pcshop.business.voucher.ShippingVoucher;
import pcshop.business.voucher.Voucher;

import java.util.List;

public class VoucherDAO {

    public List<Voucher> findAll() {
        EntityManager em = DBUtil.getEntityManager();
        try {
            List<Voucher> vouchers = em.createQuery("SELECT v FROM Voucher v ORDER BY v.id DESC", Voucher.class)
                    .getResultList();
            for (Voucher v : vouchers) {
                v.getRank().size();
                if (v instanceof ProductVoucher pv) {
                    pv.getProducts().size();
                } else if (v instanceof ShippingVoucher sv) {
                    sv.getApplicableProvinces().size();
                }
            }
            return vouchers;
        } finally {
            em.close();
        }
    }

    public Voucher findById(int id) {
        EntityManager em = DBUtil.getEntityManager();
        try {
            Voucher v = em.find(Voucher.class, id);
            if (v != null) {
                v.getRank().size();
                if (v instanceof ProductVoucher pv) {
                    pv.getProducts().size();
                } else if (v instanceof ShippingVoucher sv) {
                    sv.getApplicableProvinces().size();
                }
            }
            return v;
        } finally {
            em.close();
        }
    }

    public boolean existsByCode(String code, Integer excludeId) {
        if (code == null || code.isBlank()) return false;
        EntityManager em = DBUtil.getEntityManager();
        try {
            String jpql = "SELECT COUNT(v) FROM Voucher v WHERE UPPER(v.code) = :code";
            if (excludeId != null) {
                jpql += " AND v.id <> :excludeId";
            }
            var query = em.createQuery(jpql, Long.class)
                    .setParameter("code", code.trim().toUpperCase());
            if (excludeId != null) {
                query.setParameter("excludeId", excludeId);
            }
            return query.getSingleResult() > 0;
        } finally {
            em.close();
        }
    }

    public Voucher findByCode(String code) {
        if (code == null || code.isBlank()) return null;
        EntityManager em = DBUtil.getEntityManager();
        try {
            List<Voucher> list = em.createQuery(
                            "SELECT v FROM Voucher v WHERE UPPER(v.code) = :code", Voucher.class)
                    .setParameter("code", code.trim().toUpperCase())
                    .getResultList();
            if (list.isEmpty()) return null;
            Voucher v = list.get(0);
            v.getRank().size();
            if (v instanceof ProductVoucher pv) {
                pv.getProducts().size();
            } else if (v instanceof ShippingVoucher sv) {
                sv.getApplicableProvinces().size();
            }
            return v;
        } finally {
            em.close();
        }
    }

    public List<Voucher> findAllActive() {
        EntityManager em = DBUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT v FROM Voucher v WHERE v.isActive = true ORDER BY v.id DESC",
                            Voucher.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public void update(Voucher voucher, EntityManager em) {
        em.merge(voucher);
    }

    public void update(Voucher voucher) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(voucher);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void save(Voucher voucher) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(voucher);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void toggleActive(int voucherId) {
        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Voucher voucher = em.find(Voucher.class, voucherId);
            if (voucher != null) {
                voucher.setActive(!voucher.isActive());
                em.merge(voucher);
            }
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
            Voucher voucher = em.find(Voucher.class, id);
            if (voucher != null) {
                em.remove(voucher);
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
            return em.createQuery("SELECT COUNT(v) FROM Voucher v", Long.class)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }
}
