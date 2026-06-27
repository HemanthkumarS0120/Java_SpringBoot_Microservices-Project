package com.microservices.departmentservice.service.impl;

import com.microservices.departmentservice.dto.APIResponseDto;
import com.microservices.departmentservice.dto.DepartmentDto;
import com.microservices.departmentservice.dto.EmployeeDto;
import com.microservices.departmentservice.entity.Department;
import com.microservices.departmentservice.repository.DepartmentRepository;
import com.microservices.departmentservice.service.DepartmentService;
import com.microservices.departmentservice.service.FeignAPIClient;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
@AllArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private DepartmentRepository departmentRepository;

    private ModelMapper modelMapper;

    private WebClient webClient;

    private FeignAPIClient feignAPIClient;

    @Override
    public DepartmentDto saveDepartment(DepartmentDto departmentDto) {

        //Convert department Dto to department JPA entity
        Department department = modelMapper.map(departmentDto,Department.class);
        /*Department department = new Department(
                departmentDto.getId(),
                departmentDto.getDepartmentName(),
                departmentDto.getDepartmentDescription(),
                departmentDto.getDepartmentCode()
        );*/
        Department savedDepartment = departmentRepository.save(department);

        DepartmentDto savedDepartmentDto = modelMapper.map(savedDepartment,DepartmentDto.class);
        /*DepartmentDto savedDepartmentDto = new DepartmentDto(
                savedDepartment.getId(),
                savedDepartment.getDepartmentName(),
                savedDepartment.getDepartmentDescription(),
                savedDepartment.getDepartmentCode()
        );*/

        return savedDepartmentDto;
    }

    @Override
    public DepartmentDto getDepartmentByCode(String departmentCode) {

        Department department = departmentRepository.findByDepartmentCode(departmentCode);

        DepartmentDto departmentDto = modelMapper.map(department,DepartmentDto.class);
        /*DepartmentDto departmentDto = new DepartmentDto(
                department.getId(),
                department.getDepartmentName(),
                department.getDepartmentDescription(),
                department.getDepartmentCode()
        );*/


        return departmentDto;
    }

    @Override
    public APIResponseDto getDepartmentAndListOfEmployeesByDepartmentCode(String departmentCode) {

        Department department = departmentRepository.findByDepartmentCode(departmentCode);
        DepartmentDto departmentDto = modelMapper.map(department,DepartmentDto.class);


        //Using Web Client to communicate with the Employee Microservice
        //Synchronous
        /*List<EmployeeDto> employeeDtoList = webClient.get()
                .uri("http://localhost:8081/api/employees/department/"+departmentCode)
                .retrieve()
                .bodyToFlux(EmployeeDto.class).collectList().block();*/


        //Asynchronous and Reactive approach (not wait for the response , proceed with next tasks
        /*Flux<EmployeeDto> fluxEmployeeDtoList = webClient.get()
                .uri("http://localhost:8081/api/employees/department/"+departmentCode)
                .retrieve()
                .bodyToFlux(EmployeeDto.class);
        List<EmployeeDto> employeeList = fluxEmployeeDtoList.collectList().block();

        fluxEmployeeDtoList.subscribe(System.out::println);*/

        //Using Spring cloud Feign client to communicate with the Employee Microservice
        List<EmployeeDto> employeeList =feignAPIClient.getEmployeesByDepartmentCode(departmentCode);
        System.out.println("Employee List="+employeeList.toString());
        APIResponseDto apiResponseDto = new APIResponseDto();
        apiResponseDto.setDepartment(departmentDto);
        apiResponseDto.setEmployeeList(employeeList);

        return apiResponseDto;

    }


}
