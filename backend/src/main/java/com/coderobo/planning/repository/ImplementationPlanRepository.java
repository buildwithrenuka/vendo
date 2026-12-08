package com.coderobo.planning.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.coderobo.planning.entity.ImplementationPlan;
import com.coderobo.planning.entity.PlanStatus;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ImplementationPlanRepository extends JpaRepository<ImplementationPlan, UUID> {

	List<ImplementationPlan> findByFeedbackIdOrderByPlanVersionAsc(UUID feedbackId);

	Optional<ImplementationPlan> findFirstByFeedbackIdOrderByPlanVersionDesc(UUID feedbackId);

	List<ImplementationPlan> findByFeedbackIdAndStatus(UUID feedbackId, PlanStatus status);

}
