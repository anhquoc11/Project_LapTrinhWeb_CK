package pcshop.business.voucher;

import jakarta.persistence.*;
import pcshop.business.product.Product;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "product_vouchers")
@PrimaryKeyJoinColumn(name = "voucher_id")
public class ProductVoucher extends Voucher {

    @Column(name = "min_order_value")
    private double minOrderValue;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "product_voucher_items",
            joinColumns = @JoinColumn(name = "voucher_id"),
            inverseJoinColumns = @JoinColumn(name = "product_id")
    )
    private List<Product> products = new ArrayList<>();

    @Column(name = "for_all")
    private boolean forAll = true;

    public ProductVoucher() {
    }

    public double getMinOrderValue() {
        return minOrderValue;
    }

    public void setMinOrderValue(double minOrderValue) {
        this.minOrderValue = minOrderValue;
    }

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }

    public boolean isForAll() {
        return forAll;
    }

    public void setForAll(boolean forAll) {
        this.forAll = forAll;
    }
}
