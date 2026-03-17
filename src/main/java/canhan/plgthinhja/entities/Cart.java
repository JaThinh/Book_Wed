package canhan.plgthinhja.entities; // Gói entities

import lombok.Data;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Data
public class Cart {
    private List<Item> cartItems = new ArrayList<>();

    public void addItems(Item item) {
        boolean isExist = cartItems.stream()
                .filter(i -> Objects.equals(i.getId(), item.getId())) // So sánh ID Long
                .findFirst()
                .map(i -> {
                    i.setQuantity(i.getQuantity() + item.getQuantity());
                    return true;
                }).orElse(false);

        if (!isExist) {
            cartItems.add(item);
        }
    }

    public void removeItems(Long id) { // Nhận tham số Long
        cartItems.removeIf(item -> Objects.equals(item.getId(), id));
    }

    public void updateItems(Long id, int quantity) { // Nhận tham số Long
        cartItems.stream()
                .filter(item -> Objects.equals(item.getId(), id))
                .forEach(item -> item.setQuantity(quantity));
    }
}