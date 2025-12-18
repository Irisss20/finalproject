package com.example.delivery_service.repository;

import com.example.delivery_service.entity.PaymentTransaction;
import com.example.delivery_service.entity.DeliveryOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    List<PaymentTransaction> findByOrder(DeliveryOrder order);
    Optional<PaymentTransaction> findByOrderAndStatus(DeliveryOrder order, PaymentTransaction.Status status);
}
