package com.microservices.departmentservice.service;

import com.microservices.departmentservice.dto.APIResponseDto;
import com.microservices.departmentservice.dto.DepartmentDto;

public interface DepartmentService {

    DepartmentDto saveDepartment(DepartmentDto departmentDto);

    DepartmentDto getDepartmentByCode(String code);

    APIResponseDto getDepartmentAndListOfEmployeesByDepartmentCode(String departmentCode);
}
