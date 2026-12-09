package com.project.Insurance.Services;

import com.project.Insurance.Entity.InsuranceType;
import com.project.Insurance.Repository.InsuranceTypeRepository;
import com.project.Insurance.Security.AccessService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InsuranceTypeService {

    private final InsuranceTypeRepository repository;
    private final AccessService accessService;
    private final ActivityLogService logService;

    public InsuranceTypeService(InsuranceTypeRepository repository, AccessService accessService,
                                 ActivityLogService logService) {
        this.repository = repository;
        this.accessService = accessService;
        this.logService = logService;
    }

    public InsuranceType create(InsuranceType type) {
        type.setId(null);
        type.setActive(true);
        InsuranceType saved = repository.save(type);
        logService.log(accessService.getCurrentUser(), "CREATE_INSURANCE_TYPE", "Created insurance type: " + saved.getName());
        return saved;
    }

    public List<InsuranceType> getAll() {
        return repository.findAll();
    }

    public InsuranceType getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Insurance type not found"));
    }

    public InsuranceType update(Long id, InsuranceType updates) {
        InsuranceType type = getById(id);
        if (updates.getName() != null) type.setName(updates.getName());
        if (updates.getDescription() != null) type.setDescription(updates.getDescription());
        InsuranceType saved = repository.save(type);
        logService.log(accessService.getCurrentUser(), "UPDATE_INSURANCE_TYPE", "Updated insurance type: " + saved.getName());
        return saved;
    }

    public void delete(Long id) {
        InsuranceType type = getById(id);
        type.setActive(false);
        repository.save(type);
        logService.log(accessService.getCurrentUser(), "DELETE_INSURANCE_TYPE", "Deactivated insurance type: " + type.getName());
    }

    public InsuranceType setActive(Long id, boolean active) {
        InsuranceType type = getById(id);
        type.setActive(active);
        return repository.save(type);
    }
}
