
package ecommerce_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ecommerce_backend.entity.Payment;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findAllByOrder_Id(Long orderId);

    Optional<Payment> findByPaymentReference(String paymentReference);

    Optional<Payment> findByTransactionId(String transactionId);
}
