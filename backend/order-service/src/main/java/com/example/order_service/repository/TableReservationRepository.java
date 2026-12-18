package com.example.order_service.repository;

import java.util.List;

import com.example.order_service.entity.TableReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TableReservationRepository extends JpaRepository<TableReservation, Long> {
	List<TableReservation> findAllByOrderByReservedAtAsc();
	List<TableReservation> findByTableNumberAndStatus(Integer tableNumber, String status);
	boolean existsByTableNumberAndStatus(Integer tableNumber, String status);
}
