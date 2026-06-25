package com.ortho.platform.payment;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByEnrollmentId(Long enrollmentId);

    Optional<Payment> findByStripePaymentIntentId(String stripePaymentIntentId);
}
