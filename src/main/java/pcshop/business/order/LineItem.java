package pcshop.business.order;

import jakarta.persistence.*;
import pcshop.business.product.Product;

@Entity
@Table(name = "line_items")
public class LineItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "product_variant_id", nullable = false)
    private int productVariantId;

    private int quantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    @Transient
    private Product product;

    @Transient
    private double unitPrice;

    public LineItem() {
    }

    public LineItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
        if (product != null) {
            if (product.getFirstActiveVariant() != null) {
                this.productVariantId = product.getFirstActiveVariant().getId();
                this.unitPrice = product.getFirstActiveVariant().getPrice();
            } else {
                this.unitPrice = product.getPrice();
            }
        }
    }

    public LineItem(Product product, int productVariantId, double unitPrice, int quantity) {
        this.product = product;
        this.productVariantId = productVariantId;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public double getSubtotal() {
        double price = unitPrice > 0 ? unitPrice : (product != null ? product.getPrice() : 0.0);
        return price * quantity;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProductVariantId() {
        return productVariantId;
    }

    public void setProductVariantId(int productVariantId) {
        this.productVariantId = productVariantId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }
}
