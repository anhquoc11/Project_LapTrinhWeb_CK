package pcshop.business.product;

import jakarta.persistence.*;

@Entity
@Table(name = "peripherals")
@PrimaryKeyJoinColumn(name = "product_id")
public class Peripheral extends Product {

    @Column(name = "connection_type", length = 100)
    private String connectionType;

    @Column(name = "supported_os", length = 150)
    private String supportedOS;

    public Peripheral() {
    }

    public String getConnectionType() {
        return connectionType;
    }

    public void setConnectionType(String connectionType) {
        this.connectionType = connectionType;
    }

    public String getSupportedOS() {
        return supportedOS;
    }

    public void setSupportedOS(String supportedOS) {
        this.supportedOS = supportedOS;
    }
}
