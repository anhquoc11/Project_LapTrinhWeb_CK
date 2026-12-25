package pcshop.business.pcbuilder;

import pcshop.business.product.PCComponent;

import java.util.ArrayList;
import java.util.List;

public class CompatibilityResult {

    private PCComponent component;
    private boolean compatible;
    private List<String> messages = new ArrayList<>();

    public CompatibilityResult() {
    }

    public CompatibilityResult(PCComponent component, boolean compatible, List<String> messages) {
        this.component = component;
        this.compatible = compatible;
        this.messages = (messages != null) ? messages : new ArrayList<>();
    }

    public PCComponent getComponent() {
        return component;
    }

    public void setComponent(PCComponent component) {
        this.component = component;
    }

    public boolean isCompatible() {
        return compatible;
    }

    public void setCompatible(boolean compatible) {
        this.compatible = compatible;
    }

    public List<String> getMessages() {
        return messages;
    }

    public void setMessages(List<String> messages) {
        this.messages = (messages != null) ? messages : new ArrayList<>();
    }
}
