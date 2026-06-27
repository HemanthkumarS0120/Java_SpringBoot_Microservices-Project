package com.microservices.organization_service.service.impl;

import com.microservices.organization_service.dto.OrganizationDto;
import com.microservices.organization_service.entity.Organization;
import com.microservices.organization_service.mapper.OrganizationMapper;
import com.microservices.organization_service.repository.OrganizationRepository;
import com.microservices.organization_service.service.OrganizationService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class OrganizationServiceImpl implements OrganizationService {

    private OrganizationRepository organizationRepository;
    @Override
    public OrganizationDto saveOrganization(OrganizationDto organizationDto) {
        //Convert Organization DTo Organization JPA entity
        Organization organization = OrganizationMapper.mapToOrganizationEntity(organizationDto);
        Organization savedOrganization = organizationRepository.save(organization);

        //Convert Organization entity to  Organization Dto and return
        return OrganizationMapper.mapToOrganizationDto(savedOrganization);
    }

    @Override
    public OrganizationDto getOrganizationByCode(String organizationCode) {
       Organization organization = organizationRepository.findByOrganizationCode(organizationCode);
        return OrganizationMapper.mapToOrganizationDto(organization);
    }
}
