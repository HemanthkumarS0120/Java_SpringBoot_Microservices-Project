package com.microservices.organization_service.repository;

import com.microservices.organization_service.dto.OrganizationDto;
import com.microservices.organization_service.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizationRepository extends JpaRepository<Organization,Long> {

    Organization findByOrganizationCode(String organizationCode);
}
