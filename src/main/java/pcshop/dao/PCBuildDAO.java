package pcshop.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import pcshop.business.pcbuilder.PCBuild;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PCBuildDAO {

    private static final long CACHE_TTL_MS = 5L * 60L * 1000L; // 5 phút
    private static final int MAX_RECOMMEND_CACHE_SIZE = 100;

    private record CacheEntry<T>(T value, long expiresAt) {
        boolean isValid() {
            return System.currentTimeMillis() < expiresAt;
        }
    }

    private static volatile CacheEntry<List<String>> useCasesCache;
    private static final Map<String, CacheEntry<List<PCBuild>>> recommendCache = new ConcurrentHashMap<>();
    private static final Map<String, CacheEntry<PCBuild>> buildByIdCache = new ConcurrentHashMap<>();

    public List<PCBuild> recommendBuilds(long maxBudgetVnd, String useCase, String cpuBrand, int limit) {
        String normUseCase = (useCase != null && !useCase.isBlank()) ? useCase.trim() : "";
        String normCpuBrand = (cpuBrand != null && !cpuBrand.isBlank()) ? cpuBrand.trim().toLowerCase() : "";
        String key = maxBudgetVnd + "|" + normUseCase + "|" + normCpuBrand + "|" + limit;

        CacheEntry<List<PCBuild>> cached = recommendCache.get(key);
        if (cached != null && cached.isValid()) {
            return cached.value();
        }

        EntityManager em = DBUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("SELECT b FROM PCBuild b WHERE b.buildPriceVnd <= :budget ");
            if (!normUseCase.isEmpty()) {
                jpql.append("AND b.useCase = :useCase ");
            }
            if (!normCpuBrand.isEmpty()) {
                jpql.append("AND LOWER(b.cpuBrand) = :cpuBrand ");
            }
            jpql.append("ORDER BY b.buildPriceVnd DESC, b.cpuCores DESC");

            TypedQuery<PCBuild> query = em.createQuery(jpql.toString(), PCBuild.class);
            query.setParameter("budget", maxBudgetVnd);
            if (!normUseCase.isEmpty()) {
                query.setParameter("useCase", normUseCase);
            }
            if (!normCpuBrand.isEmpty()) {
                query.setParameter("cpuBrand", normCpuBrand);
            }
            query.setMaxResults(limit);
            List<PCBuild> results = List.copyOf(query.getResultList());

            long expiresAt = System.currentTimeMillis() + CACHE_TTL_MS;
            if (recommendCache.size() >= MAX_RECOMMEND_CACHE_SIZE) {
                recommendCache.clear();
            }
            recommendCache.put(key, new CacheEntry<>(results, expiresAt));
            for (PCBuild b : results) {
                if (b.getBuildId() != null) {
                    buildByIdCache.put(b.getBuildId(), new CacheEntry<>(b, expiresAt));
                }
            }
            return results;
        } finally {
            em.close();
        }
    }

    public PCBuild findById(String buildId) {
        if (buildId == null || buildId.isBlank()) {
            return null;
        }
        String key = buildId.trim();
        CacheEntry<PCBuild> cached = buildByIdCache.get(key);
        if (cached != null && cached.isValid()) {
            return cached.value();
        }

        EntityManager em = DBUtil.getEntityManager();
        try {
            PCBuild build = em.find(PCBuild.class, key);
            if (build != null) {
                buildByIdCache.put(key, new CacheEntry<>(build, System.currentTimeMillis() + CACHE_TTL_MS));
            }
            return build;
        } finally {
            em.close();
        }
    }

    public List<String> findDistinctUseCases() {
        CacheEntry<List<String>> cached = useCasesCache;
        if (cached != null && cached.isValid()) {
            return cached.value();
        }

        EntityManager em = DBUtil.getEntityManager();
        try {
            List<String> list = List.copyOf(em.createQuery(
                            "SELECT DISTINCT b.useCase FROM PCBuild b WHERE b.useCase IS NOT NULL ORDER BY b.useCase",
                            String.class)
                    .getResultList());
            useCasesCache = new CacheEntry<>(list, System.currentTimeMillis() + CACHE_TTL_MS);
            return list;
        } finally {
            em.close();
        }
    }

    public static void clearCache() {
        useCasesCache = null;
        recommendCache.clear();
        buildByIdCache.clear();
    }
}
