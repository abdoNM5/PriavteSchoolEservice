package ma.ecole.api.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PaymentResponse {
    private Long id;
    private Double amount;
    private String month;
    private boolean isPaid;
    private LocalDateTime paymentDate;
    private Long parentId;
    private Long studentId;
    private String studentName;
}
