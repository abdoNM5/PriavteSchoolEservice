package ma.ecole.api.dto;

import lombok.Data;

@Data
public class PaymentRequest {
    private Double amount;
    private String month;
    private Long studentId;
}
