package com.microservices.departmentservice.service;

import com.microservices.departmentservice.dto.EmployeeDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "employee-service",url = "${feign.client.employee-service.url}")
public interface FeignAPIClient {

    @GetMapping("/api/employees/department/{departmentCode}")
   List<EmployeeDto> getEmployeesByDepartmentCode(@PathVariable(name = "departmentCode") String departmentCode);

}
