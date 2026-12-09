package com.project.Insurance.Repository;

import com.project.Insurance.Entity.InsuranceType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface InsuranceTypeRepository extends JpaRepository<InsuranceType, Long> {
    Optional<InsuranceType> findByName(String name);
}
