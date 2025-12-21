package com.example.delivery_service.repository;

import com.example.delivery_service.entity.PaymentCard;
import com.example.delivery_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentCardRepository extends JpaRepository<PaymentCard, Long> {
    List<PaymentCard> findByUser(User user);
    List<PaymentCard> findByUserAndIsDefaultTrue(User user);
}
