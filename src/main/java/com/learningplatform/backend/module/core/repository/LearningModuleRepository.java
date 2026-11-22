package com.learningplatform.backend.module.core.repository;

import java.util.List;
import java.util.Optional;

import com.learningplatform.backend.module.core.model.LearningModule;
import org.springframework.data.jpa.repository.JpaRepository;

/** Module metadata is readable publicly; only the ADMIN service performs writes. */
public interface LearningModuleRepository extends JpaRepository<LearningModule, Long> {

    Optional<LearningModule> findById(Long id);

    Optional<LearningModule> findBySlugAndActiveTrue(String slug);

    Optional<LearningModule> findByServiceNameAndActiveTrue(String serviceName);

    List<LearningModule> findByActiveTrueOrderByNameAscIdAsc();

    boolean existsBySlugAndIdNot(String slug, Long id);
}
