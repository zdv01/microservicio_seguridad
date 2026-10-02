package com.uc.ms_security.repository;

import com.uc.ms_security.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermissionRepository extends JpaRepository<Permission, Long> {

    boolean existsByUrlAndMethodAndModel(String url, String method, String model);

    boolean existsByUrlAndMethodAndModelAndIdNot(
            String url,
            String method,
            String model,
            Long id
    );
}
