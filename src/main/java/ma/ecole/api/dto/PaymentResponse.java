package ma.ecole.api.dto;

import ma.ecole.api.entity.Payment;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(Long id, BigDecimal amount, String month, boolean paid,
                              LocalDateTime paymentDate, Long parentId, Long studentId, String studentName) {
    public static PaymentResponse from(Payment payment) {
        var student = payment.getStudent();
        return new PaymentResponse(payment.getId(), payment.getAmount(), payment.getMonth(), payment.isPaid(),
                payment.getPaymentDate(), payment.getParent().getId(), student.getId(),
                student.getFirstName() + " " + student.getLastName());
    }
}
