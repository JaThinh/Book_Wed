package canhan.plgthinhja.entities;

import jakarta.persistence.*;
import lombok.*;
import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "contacts")
public class Contact {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name; // Họ tên

    @Column(nullable = false)
    private String email; // Email

    @Column(columnDefinition = "TEXT", nullable = false)
    private String message; // Nội dung góp ý

    private Date date = new Date(); // Ngày gửi (mặc định là hiện tại)
}