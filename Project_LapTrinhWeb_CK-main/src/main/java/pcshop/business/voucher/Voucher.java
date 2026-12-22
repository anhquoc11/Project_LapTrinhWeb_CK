package pcshop.business.voucher;

import jakarta.persistence.*;
import pcshop.business.enums.RankCustomer;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "vouchers")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Voucher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "voucher_ranks", joinColumns = @JoinColumn(name = "voucher_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "rank_name")
    private List<RankCustomer> rank = new ArrayList<>();

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    private double discount;

    @Column(name = "discount_type", length = 20)
    private String discountType = "PERCENT";

    @Column(name = "max_discount")
    private double maxDiscount;

    @Column(name = "usage_limit")
    private int usageLimit;

    @Column(name = "used_count")
    private int usedCount;

    @Temporal(TemporalType.DATE)
    @Column(name = "start_date")
    private Date startDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "end_date")
    private Date endDate;

    @Column(name = "is_active")
    private boolean isActive = true;

    public Voucher() {
    }

    public String getVoucherType() {
        return this.getClass().getSimpleName();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public List<RankCustomer> getRank() {
        return rank;
    }

    public void setRank(List<RankCustomer> rank) {
        this.rank = rank;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    public String getDiscountType() {
        return discountType;
    }

    public void setDiscountType(String discountType) {
        this.discountType = discountType;
    }

    public double getMaxDiscount() {
        return maxDiscount;
    }

    public void setMaxDiscount(double maxDiscount) {
        this.maxDiscount = maxDiscount;
    }

    public int getUsageLimit() {
        return usageLimit;
    }

    public void setUsageLimit(int usageLimit) {
        this.usageLimit = usageLimit;
    }

    public int getUsedCount() {
        return usedCount;
    }

    public void setUsedCount(int usedCount) {
        this.usedCount = usedCount;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}
