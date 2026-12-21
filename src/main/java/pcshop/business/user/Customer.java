package pcshop.business.user;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "customers")
@PrimaryKeyJoinColumn(name = "user_id")
public class Customer extends User {

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "registered_at")
    private Date registeredAt;

    @Column(name = "total_spent")
    private double totalSpent;

    @Transient
    private String address;

    public Customer() {
    }

    @PrePersist
    protected void onCreate() {
        if (registeredAt == null) {
            registeredAt = new Date();
        }
    }

    public Date getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(Date registeredAt) {
        this.registeredAt = registeredAt;
    }

    public double getTotalSpent() {
        return totalSpent;
    }

    public void setTotalSpent(double totalSpent) {
        this.totalSpent = totalSpent;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
