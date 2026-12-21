package pcshop.business.product;

import jakarta.persistence.*;

@Entity
@Table(name = "pc_components")
@PrimaryKeyJoinColumn(name = "product_id")
public class PCComponent extends Product {

    @Column(length = 50)
    private String socket;

    @Column(name = "power_consumption_w")
    private int powerConsumptionW;

    @Column(name = "component_type", length = 50)
    private String componentType;

    @Column(name = "ram_type", length = 50)
    private String ramType;

    @Column(name = "form_factor", length = 50)
    private String formFactor;

    public PCComponent() {
    }

    public boolean isCompatibleWith(PCComponent other) {
        if (other == null) {
            return true;
        }
        if (this.socket != null && other.socket != null
                && !this.socket.isBlank() && !other.socket.isBlank()
                && !this.socket.equalsIgnoreCase(other.socket)) {
            return false;
        }
        if (this.ramType != null && other.ramType != null
                && !this.ramType.isBlank() && !other.ramType.isBlank()
                && !this.ramType.equalsIgnoreCase(other.ramType)) {
            return false;
        }
        return true;
    }

    public String getSocket() {
        return socket;
    }

    public void setSocket(String socket) {
        this.socket = socket;
    }

    public int getPowerConsumptionW() {
        return powerConsumptionW;
    }

    public void setPowerConsumptionW(int powerConsumptionW) {
        this.powerConsumptionW = powerConsumptionW;
    }

    public String getComponentType() {
        return componentType;
    }

    public void setComponentType(String componentType) {
        this.componentType = componentType;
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
}
