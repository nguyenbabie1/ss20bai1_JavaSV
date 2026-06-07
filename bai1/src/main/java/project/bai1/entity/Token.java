package project.bai1.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Data
@Builder
public class Token {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id;

    private String tokenValue;

    @Enumerated(EnumType.STRING)
    private TokenType tokenType;

    private Boolean revoked;
    private Boolean expired;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employee;
}
