package com.project.Insurance.Repository;

import com.project.Insurance.Entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentRepository
        extends JpaRepository<Document, Long> {

    List<Document> findByCustomerId(Long customerId);

    long countByCustomer_AssignedAgent_IdAndVerified(Long agentId, boolean verified);
}