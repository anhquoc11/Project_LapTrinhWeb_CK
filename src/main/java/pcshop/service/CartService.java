package pcshop.service;

import jakarta.persistence.EntityManager;
import pcshop.business.order.Cart;
import pcshop.business.order.LineItem;
import pcshop.business.product.Product;
import pcshop.business.product.ProductVariant;
import pcshop.dao.DBUtil;

public class CartService {

    public Cart getOrCreateCart(Cart sessionCart) {
        return sessionCart != null ? sessionCart : new Cart();
    }

    public boolean addVariantToCart(Cart cart, int variantId, int quantity) {
        if (cart == null || variantId <= 0 || quantity <= 0) {
            return false;
        }
        EntityManager em = DBUtil.getEntityManager();
        try {
            ProductVariant variant = em.find(ProductVariant.class, variantId);
            if (variant == null || !variant.isInStock() || variant.getProduct() == null || !variant.getProduct().isActive()) {
                return false;
            }
            Product product = variant.getProduct();
            product.getName();
            LineItem item = new LineItem(product, variant.getId(), variant.getPrice(), quantity);
            cart.addItem(item);
            return true;
        } finally {
            em.close();
        }
    }

    public boolean addToCart(Cart cart, int productId, int quantity) {
        if (cart == null || productId <= 0 || quantity <= 0) {
            return false;
        }
        EntityManager em = DBUtil.getEntityManager();
        try {
            Product product = em.find(Product.class, productId);
            if (product == null || !product.isActive()) {
                return false;
            }
            product.getVariants().size();
            ProductVariant activeVariant = product.getFirstActiveVariant();
            if (activeVariant != null) {
                LineItem item = new LineItem(product, activeVariant.getId(), activeVariant.getPrice(), quantity);
                cart.addItem(item);
            } else {
                LineItem item = new LineItem(product, quantity);
                cart.addItem(item);
            }
            return true;
        } finally {
            em.close();
        }
    }

    public void updateQuantity(Cart cart, int id, int quantity) {
        if (cart == null || id <= 0) {
            return;
        }
        if (quantity <= 0) {
            cart.removeItem(id);
        } else {
            cart.updateItemQuantity(id, quantity);
        }
    }

    public void removeFromCart(Cart cart, int id) {
        if (cart == null || id <= 0) {
            return;
        }
        cart.removeItem(id);
    }

    public int getTotalItemCount(Cart cart) {
        if (cart == null || cart.getItems() == null) {
            return 0;
        }
        return cart.getItems().stream()
                .mapToInt(LineItem::getQuantity)
                .sum();
    }
}
