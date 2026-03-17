package canhan.plgthinhja.entities; // Gói entities

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Item {
    private Long id; // Dùng id (Long)
    private String name;
    private Double price;
    private int quantity;
}