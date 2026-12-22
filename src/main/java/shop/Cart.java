package shop;

import java.util.LinkedHashMap;
import java.util.Map;

public class Cart {

    private static final Map<String, Integer> CATALOGUE = Map.of(
            "Pen", 2,
            "Notebook", 5,
            "Backpack", 40,
            "Headphones", 60
    );

    private static final int MAX_PER_ITEM = 10;

    private final Map<String, Integer> items = new LinkedHashMap<>();
    private String discountCode = null;

    public void add(String name, int quantity) {
        if (!CATALOGUE.containsKey(name)) {
            throw new IllegalArgumentException("Unknown item: " + name);
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        int updated = items.getOrDefault(name, 0) + quantity;
        if (updated > MAX_PER_ITEM) {
            throw new IllegalArgumentException("Cannot have more than 10 of any one item");
        }
        items.put(name, updated);
    }

    public void remove(String name) {
        items.remove(name);
    }

    public void applyCode(String code) {
        if ("SAVE10".equals(code) || "SAVE20".equals(code)) {
            this.discountCode = code;
        } else {
            throw new IllegalArgumentException("Invalid code");
        }
    }

    public int quantityOf(String name) {
        return items.getOrDefault(name, 0);
    }

    public boolean contains(String name) {
        return items.containsKey(name);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public double subtotal() {
        double total = 0.0;
        for (Map.Entry<String, Integer> e : items.entrySet()) {
            total += CATALOGUE.get(e.getKey()) * e.getValue();
        }
        return total;
    }

    public double discountedSubtotal() {
        double sub = subtotal();
        if ("SAVE10".equals(discountCode)) {
            return sub * 0.90;
        }
        if ("SAVE20".equals(discountCode) && sub >= 100) {
            return sub * 0.80;
        }
        return sub;
    }

    public double shipping() {
        if (items.isEmpty()) {
            return 0.0;
        }
        return discountedSubtotal() >= 50 ? 0.0 : 5.0;
    }

    public double total() {
        if (items.isEmpty()) {
            return 0.0;
        }
        return discountedSubtotal() + shipping();
    }
}
