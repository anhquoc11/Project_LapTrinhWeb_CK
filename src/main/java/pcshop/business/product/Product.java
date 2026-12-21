package pcshop.business.product;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 100)
    private String brand;

    @Column(columnDefinition = "TEXT")
    private String specifications;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_active")
    private boolean isActive = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ProductVariant> variants = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Review> reviews = new ArrayList<>();

    public Product() {
    }

    public void addVariant(ProductVariant variant) {
        if (variant != null) {
            variants.add(variant);
            variant.setProduct(this);
        }
    }

    public void removeVariant(int variantId) {
        variants.removeIf(v -> {
            if (v.getId() == variantId) {
                v.setProduct(null);
                return true;
            }
            return false;
        });
    }

    public String getProductType() {
        return this.getClass().getSimpleName();
    }

    public ProductVariant getFirstActiveVariant() {
        if (variants == null) return null;
        for (ProductVariant v : variants) {
            if (v.isActive()) {
                return v;
            }
        }
        return null;
    }

    public String getDisplayImageUrl() {
        ProductVariant activeVariant = getFirstActiveVariant();
        if (activeVariant == null || activeVariant.getProductImages() == null || activeVariant.getProductImages().isEmpty()) {
            return null;
        }
        for (ProductImage img : activeVariant.getProductImages()) {
            if (img.isPrimary()) {
                return img.getImageUrl();
            }
        }
        return activeVariant.getProductImages().get(0).getImageUrl();
    }

    public double getPrice() {
        ProductVariant activeVariant = getFirstActiveVariant();
        if (activeVariant != null) {
            return activeVariant.getPrice();
        }
        if (variants != null && !variants.isEmpty()) {
            return variants.get(0).getPrice();
        }
        return 0.0;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getSpecifications() {
        return specifications;
    }

    public void setSpecifications(String specifications) {
        this.specifications = specifications;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public List<ProductVariant> getVariants() {
        return variants;
    }

    public void setVariants(List<ProductVariant> variants) {
        this.variants = variants;
    }

    public List<Review> getReviews() {
        return reviews;
    }

    public void setReviews(List<Review> reviews) {
        this.reviews = reviews;
    }
}
