package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {

    List<Card> findByUserId(Long userId);

    Page<Card> findByUserId(Long userId, Pageable pageable);

    Optional<Card> findByIdAndUserId(Long id, Long userId);

    @Query("SELECT c FROM Card c WHERE c.user.id = :userId AND c.status = :status")
    Page<Card> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") CardStatus status, Pageable pageable);

    @Query("SELECT c FROM Card c WHERE c.encryptedCardNumber = :encryptedNumber")
    Optional<Card> findByEncryptedCardNumber(@Param("encryptedNumber") String encryptedNumber);

    @Query("SELECT c FROM Card c WHERE c.maskedCardNumber LIKE %:lastFour")
    List<Card> findByMaskedCardNumberEndingWith(@Param("lastFour") String lastFour);

    Page<Card> findByStatus(CardStatus status, Pageable pageable);

    @Query("SELECT c FROM Card c WHERE c.user.id = :userId AND c.status = 'ACTIVE'")
    List<Card> findActiveCardsByUserId(@Param("userId") Long userId);

    boolean existsByEncryptedCardNumber(String encryptedCardNumber);
}
