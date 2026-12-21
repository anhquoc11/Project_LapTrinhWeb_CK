package pcshop.business.order;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Cart implements Serializable {

    private static final long serialVersionUID = 1L;
    private List<LineItem> items;

    public Cart() {
        this.items = new ArrayList<>();
    }

    public List<LineItem> getItems() {
        return items;
    }

    public void setItems(List<LineItem> items) {
        this.items = items != null ? items : new ArrayList<>();
    }

    public void addItem(LineItem item) {
        if (item == null || item.getProduct() == null) {
            return;
        }
        int variantId = item.getProductVariantId();
        int productId = item.getProduct().getId();
        for (LineItem existing : items) {
            if (variantId > 0 && existing.getProductVariantId() == variantId) {
                existing.setQuantity(existing.getQuantity() + item.getQuantity());
                return;
            }
            if (variantId == 0 && existing.getProduct() != null && existing.getProduct().getId() == productId) {
                existing.setQuantity(existing.getQuantity() + item.getQuantity());
                return;
            }
        }
        items.add(item);
    }

    public void updateItemQuantity(int productOrVariantId, int quantity) {
        if (quantity <= 0) {
            removeItem(productOrVariantId);
            return;
        }
        for (LineItem existing : items) {
            if (existing.getProductVariantId() == productOrVariantId) {
                existing.setQuantity(quantity);
                return;
            }
        }
        for (LineItem existing : items) {
            if (existing.getProductVariantId() == 0
                    && existing.getProduct() != null && existing.getProduct().getId() == productOrVariantId) {
                existing.setQuantity(quantity);
                return;
            }
        }
    }

    public void removeItem(int productOrVariantId) {
        Iterator<LineItem> iterator = items.iterator();
        while (iterator.hasNext()) {
            LineItem existing = iterator.next();
            if (existing.getProductVariantId() == productOrVariantId) {
                iterator.remove();
                return;
            }
        }
        iterator = items.iterator();
        while (iterator.hasNext()) {
            LineItem existing = iterator.next();
            if (existing.getProductVariantId() == 0
                    && existing.getProduct() != null && existing.getProduct().getId() == productOrVariantId) {
                iterator.remove();
                return;
            }
        }
    }

    public void clear() {
        items.clear();
    }

    public int getTotalQuantity() {
        int total = 0;
        for (LineItem item : items) {
            total += item.getQuantity();
        }
        return total;
    }

    public double getTotalAmount() {
        double total = 0.0;
        for (LineItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }
}
