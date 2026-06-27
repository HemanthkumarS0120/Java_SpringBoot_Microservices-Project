package com.microservices.employeeservice.controller;

import com.microservices.employeeservice.dto.APIResponseDto;
import com.microservices.employeeservice.dto.EmployeeDto;
import com.microservices.employeeservice.exception.ErrorDetails;
import com.microservices.employeeservice.exception.ResourceNotFoundException;
import com.microservices.employeeservice.service.EmployeeService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
@AllArgsConstructor
public class EmployeeController {

    private EmployeeService employeeService;

    //Build save Employee Rest API
    @PostMapping
    public ResponseEntity<EmployeeDto> saveEmployee(@RequestBody EmployeeDto employeeDto){
        EmployeeDto savedEmployee= employeeService.saveEmployee(employeeDto);
        return new ResponseEntity<>(savedEmployee, HttpStatus.CREATED);
    }

    //Build get Employee Rest API
    @GetMapping("{id}")
    public ResponseEntity<APIResponseDto> getEmployee(@PathVariable("id") Long employeeId){
       APIResponseDto apiResponseDto= employeeService.getEmployeeById(employeeId);
       return new ResponseEntity<>(apiResponseDto,HttpStatus.OK);
    }


    //Build Get Employee List By department Code
    @GetMapping("/department/{departmentCode}")
    public ResponseEntity<List<EmployeeDto>> getEmployeesByDepartmentCode(@PathVariable(name = "departmentCode") String departmentCode){
        List<EmployeeDto> employeeDtoList = employeeService.getEmployeesByDepartmentCode(departmentCode);
        return new ResponseEntity<>(employeeDtoList,HttpStatus.OK);
    }


    //Handling the specific exceptions like Resource Not found exception (It will be handled here and privide the custom response to client)
    /*@ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorDetails> handleResourceNotFoundException(ResourceNotFoundException exception, WebRequest webRequest){
        ErrorDetails errorDetails = new ErrorDetails(
                LocalDateTime.now(),
                exception.getMessage(),
                webRequest.getDescription(false),
                "EMPLOYEE_NOT_FOUND"
        );
        return new ResponseEntity<>(errorDetails,HttpStatus.NOT_FOUND);
    }*/
}
