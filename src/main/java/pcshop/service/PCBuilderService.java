package pcshop.service;

import pcshop.business.pcbuilder.CompatibilityResult;
import pcshop.business.pcbuilder.UserPCConfig;
import pcshop.business.product.PCComponent;
import pcshop.dao.PCConfigDAO;
import pcshop.dao.ProductDAO;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class PCBuilderService {

    private static final long COMPONENTS_CACHE_TTL_MS = 3L * 60L * 1000L; // 3 phút

    public record ComponentCatalogSnapshot(
            List<PCComponent> components,
            List<String> componentTypes,
            List<String> socketOptions,
            List<String> ramTypeOptions,
            List<String> formFactorOptions,
            long expiresAt
    ) {
        boolean isValid() {
            return System.currentTimeMillis() < expiresAt;
        }
    }

    private static volatile ComponentCatalogSnapshot cachedSnapshot;
    private static final Object SNAPSHOT_LOCK = new Object();

    private final PCConfigDAO pcConfigDAO = new PCConfigDAO();

    public ComponentCatalogSnapshot getComponentSnapshot(ProductDAO productDAO) {
        ComponentCatalogSnapshot snap = cachedSnapshot;
        if (snap != null && snap.isValid()) {
            return snap;
        }
        synchronized (SNAPSHOT_LOCK) {
            snap = cachedSnapshot;
            if (snap != null && snap.isValid()) {
                return snap;
            }
            List<PCComponent> components = List.copyOf(productDAO.findAllActiveComponents());
            snap = new ComponentCatalogSnapshot(
                    components,
                    List.copyOf(collectDistinctComponentTypes(components)),
                    List.copyOf(collectDistinctSockets(components)),
                    List.copyOf(collectDistinctRamTypes(components)),
                    List.copyOf(collectDistinctFormFactors(components)),
                    System.currentTimeMillis() + COMPONENTS_CACHE_TTL_MS
            );
            cachedSnapshot = snap;
            return snap;
        }
    }

    public static void clearComponentCache() {
        cachedSnapshot = null;
    }

    public UserPCConfig buildConfig(String configName, String socket, String ramType,
                                    String formFactor, int psuWattage) {
        if (psuWattage < 0) {
            throw new IllegalArgumentException("Công suất nguồn (W) không được âm.");
        }

        UserPCConfig config = new UserPCConfig();
        config.setConfigName(isBlank(configName) ? "PC của tôi" : configName.trim());
        config.setSocket(cleanToNull(socket));
        config.setRamType(cleanToNull(ramType));
        config.setFormFactor(cleanToNull(formFactor));
        config.setPsuWattage(psuWattage);
        return config;
    }

    public UserPCConfig saveConfigForUser(int userId, String configName, String socket,
                                          String ramType, String formFactor, int psuWattage) {
        return saveConfigForUser(userId, pcConfigDAO.findByUserId(userId),
                configName, socket, ramType, formFactor, psuWattage);
    }

    public UserPCConfig saveConfigForUser(int userId, UserPCConfig existing, String configName,
                                          String socket, String ramType, String formFactor, int psuWattage) {
        UserPCConfig incoming = buildConfig(configName, socket, ramType, formFactor, psuWattage);

        if (existing != null && existing.getId() > 0 && existing.getUserId() == userId) {
            existing.setConfigName(incoming.getConfigName());
            existing.setSocket(incoming.getSocket());
            existing.setRamType(incoming.getRamType());
            existing.setFormFactor(incoming.getFormFactor());
            existing.setPsuWattage(incoming.getPsuWattage());
            return pcConfigDAO.update(existing);
        }

        incoming.setUserId(userId);
        pcConfigDAO.save(incoming);
        return incoming;
    }

    public CompatibilityResult checkCompatibility(PCComponent component, UserPCConfig userConfig) {
        List<String> issues = new ArrayList<>();
        int checkedCount = 0;

        if (userConfig != null && component != null) {
            if (!isBlank(userConfig.getSocket()) && !isBlank(component.getSocket())) {
                checkedCount++;
                if (!userConfig.getSocket().trim().equalsIgnoreCase(component.getSocket().trim())) {
                    issues.add("Khác socket (Máy: " + userConfig.getSocket()
                            + " / Linh kiện: " + component.getSocket() + ")");
                }
            }

            if (!isBlank(userConfig.getRamType()) && !isBlank(component.getRamType())) {
                checkedCount++;
                if (!userConfig.getRamType().trim().equalsIgnoreCase(component.getRamType().trim())) {
                    issues.add("Khác chuẩn RAM (Máy: " + userConfig.getRamType()
                            + " / Linh kiện: " + component.getRamType() + ")");
                }
            }

            if (!isBlank(userConfig.getFormFactor()) && !isBlank(component.getFormFactor())) {
                checkedCount++;
                if (!userConfig.getFormFactor().trim().equalsIgnoreCase(component.getFormFactor().trim())) {
                    issues.add("Khác form factor (Máy: " + userConfig.getFormFactor()
                            + " / Linh kiện: " + component.getFormFactor() + ")");
                }
            }

            if (userConfig.getPsuWattage() > 0 && component.getPowerConsumptionW() > 0) {
                checkedCount++;
                if (component.getPowerConsumptionW() > userConfig.getPsuWattage()) {
                    issues.add("Vượt công suất nguồn (" + component.getPowerConsumptionW()
                            + "W > " + userConfig.getPsuWattage() + "W)");
                }
            }
        }

        boolean compatible = issues.isEmpty();
        if (compatible) {
            if (userConfig == null || !userConfig.hasAnySpec()) {
                issues.add("Chưa nhập thông số máy để kiểm tra");
            } else if (checkedCount > 0) {
                issues.add("Khớp thông số với máy của bạn");
            } else {
                issues.add("Không có xung đột thông số");
            }
        }

        return new CompatibilityResult(component, compatible, issues);
    }

    public List<CompatibilityResult> evaluateComponents(List<PCComponent> components,
                                                        UserPCConfig userConfig,
                                                        String componentTypeFilter,
                                                        boolean onlyCompatible) {
        List<CompatibilityResult> results = new ArrayList<>();
        if (components == null) {
            return results;
        }

        boolean hasTypeFilter = !isBlank(componentTypeFilter);
        boolean hasConfig = userConfig != null && userConfig.hasAnySpec();

        for (PCComponent c : components) {
            if (hasTypeFilter) {
                if (c.getComponentType() == null
                        || !c.getComponentType().trim().equalsIgnoreCase(componentTypeFilter.trim())) {
                    continue;
                }
            }

            CompatibilityResult result = checkCompatibility(c, userConfig);
            if (onlyCompatible && hasConfig && !result.isCompatible()) {
                continue;
            }
            results.add(result);
        }

        return results;
    }

    public List<String> collectDistinctComponentTypes(List<PCComponent> components) {
        Set<String> values = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (PCComponent c : components) {
            if (!isBlank(c.getComponentType())) values.add(c.getComponentType().trim());
        }
        return new ArrayList<>(values);
    }

    public List<String> collectDistinctSockets(List<PCComponent> components) {
        Set<String> values = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (PCComponent c : components) {
            if (!isBlank(c.getSocket())) values.add(c.getSocket().trim());
        }
        return new ArrayList<>(values);
    }

    public List<String> collectDistinctRamTypes(List<PCComponent> components) {
        Set<String> values = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (PCComponent c : components) {
            if (!isBlank(c.getRamType())) values.add(c.getRamType().trim());
        }
        return new ArrayList<>(values);
    }

    public List<String> collectDistinctFormFactors(List<PCComponent> components) {
        Set<String> values = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (PCComponent c : components) {
            if (!isBlank(c.getFormFactor())) values.add(c.getFormFactor().trim());
        }
        return new ArrayList<>(values);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String cleanToNull(String value) {
        if (isBlank(value)) return null;
        return value.trim();
    }
}
