package com.example.order_service.repository;

import java.util.List;
import java.util.Optional;

import com.example.order_service.entity.QrTableToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QrTableTokenRepository extends JpaRepository<QrTableToken, Long> {
	Optional<QrTableToken> findByTableNumber(Integer tableNumber);
	Optional<QrTableToken> findByTokenAndActiveTrue(String token);
	List<QrTableToken> findAllByOrderByTableNumberAsc();
}
