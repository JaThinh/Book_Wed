package canhan.plgthinhja.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Course {
    private String id; // Mã môn
    private String name; // Tên môn
    private String imageUrl; // Đường dẫn ảnh
}
