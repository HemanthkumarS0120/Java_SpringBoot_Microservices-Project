package com.microservices.departmentservice.controller;

import com.microservices.departmentservice.dto.APIResponseDto;
import com.microservices.departmentservice.dto.DepartmentDto;
import com.microservices.departmentservice.service.DepartmentService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/departments")
@AllArgsConstructor
public class DepartmentController {

    private DepartmentService departmentService;

    //Build save Department Rest API
    @PostMapping
    public ResponseEntity<DepartmentDto> saveDepartment(@RequestBody DepartmentDto departmentDto){
        DepartmentDto savedDepartment = departmentService.saveDepartment(departmentDto);
        return new ResponseEntity<>(savedDepartment, HttpStatus.CREATED);
    }

    //Build get Department Rest API
    @GetMapping("{department-code}")
    public ResponseEntity<DepartmentDto> getDepartment(@PathVariable("department-code") String departmentCode){
        DepartmentDto departmentDto=departmentService.getDepartmentByCode(departmentCode);
        return new ResponseEntity<>(departmentDto,HttpStatus.OK);
    }

    //Build Get employees and departments Rest API by communicating with Employee microservices
    @GetMapping("/getEmployees/{departmentCode}")
    public ResponseEntity<APIResponseDto> getDepartmentAndListOfEmployeesByDepartmentCode(@PathVariable(name = "departmentCode") String departmentCode){
        APIResponseDto apiResponseDto = departmentService.getDepartmentAndListOfEmployeesByDepartmentCode(departmentCode);
        return new ResponseEntity<>(apiResponseDto,HttpStatus.OK);
    }

}
