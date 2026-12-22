package pcshop.business.voucher;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shipping_vouchers")
@PrimaryKeyJoinColumn(name = "voucher_id")
public class ShippingVoucher extends Voucher {

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "shipping_voucher_provinces", joinColumns = @JoinColumn(name = "voucher_id"))
    @Column(name = "province")
    private List<String> applicableProvinces = new ArrayList<>();

    public ShippingVoucher() {
    }

    public List<String> getApplicableProvinces() {
        return applicableProvinces;
    }

    public void setApplicableProvinces(List<String> applicableProvinces) {
        this.applicableProvinces = applicableProvinces;
    }
}
