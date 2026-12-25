package pcshop.business.pcbuilder;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "user_pc_configs")
public class UserPCConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "user_id", nullable = false)
    private int userId;

    @Column(name = "config_name", length = 150)
    private String configName = "PC của tôi";

    @Column(length = 50)
    private String socket;

    @Column(name = "ram_type", length = 50)
    private String ramType;

    @Column(name = "form_factor", length = 50)
    private String formFactor;

    @Column(name = "psu_wattage")
    private int psuWattage;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at", nullable = false)
    private Date createdAt;

    public UserPCConfig() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = new Date();
        }
    }

    public boolean hasAnySpec() {
        return (socket != null && !socket.isBlank())
                || (ramType != null && !ramType.isBlank())
                || (formFactor != null && !formFactor.isBlank())
                || psuWattage > 0;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getConfigName() {
        return configName;
    }

    public void setConfigName(String configName) {
        this.configName = configName;
    }

    public String getSocket() {
        return socket;
    }

    public void setSocket(String socket) {
        this.socket = socket;
    }

    public String getRamType() {
        return ramType;
    }

    public void setRamType(String ramType) {
        this.ramType = ramType;
    }

    public String getFormFactor() {
        return formFactor;
    }

    public void setFormFactor(String formFactor) {
        this.formFactor = formFactor;
    }

    public int getPsuWattage() {
        return psuWattage;
    }

    public void setPsuWattage(int psuWattage) {
        this.psuWattage = psuWattage;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
