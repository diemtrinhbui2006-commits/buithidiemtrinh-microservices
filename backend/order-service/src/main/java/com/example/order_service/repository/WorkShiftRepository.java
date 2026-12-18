package com.example.order_service.repository;

import java.util.List;
import java.util.Optional;

import com.example.order_service.entity.WorkShift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WorkShiftRepository extends JpaRepository<WorkShift, Long> {
	List<WorkShift> findAllByOrderByOpenedAtDesc();
	Optional<WorkShift> findFirstByStatusOrderByOpenedAtDesc(String status);
}
