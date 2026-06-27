package com.microservices.employeeservice.service.impl;

import com.microservices.employeeservice.dto.APIResponseDto;
import com.microservices.employeeservice.dto.DepartmentDto;
import com.microservices.employeeservice.dto.EmployeeDto;
import com.microservices.employeeservice.dto.OrganizationDto;
import com.microservices.employeeservice.entity.Employee;
import com.microservices.employeeservice.exception.EmailAlreadyExistsException;
import com.microservices.employeeservice.exception.ResourceNotFoundException;
import com.microservices.employeeservice.repository.EmployeeRepository;
import com.microservices.employeeservice.service.APIClient;
import com.microservices.employeeservice.service.EmployeeService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.WebApplicationInitializer;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    private EmployeeRepository employeeRepository;

    private ModelMapper modelMapper;

    //Injecting RestTemplate as parameterized constructor- All Args constructor(we can also do with Autowired)
    private RestTemplate restTemplate;

    //Injecting WebClient
    private WebClient webClient;

    //Injecting API client to use the Feign client
    private APIClient apiClient;

    @Override
    public EmployeeDto saveEmployee(EmployeeDto employeeDto) {

        Optional<Employee> optionalEmployee = employeeRepository.findByEmail(employeeDto.getEmail());
        if(optionalEmployee.isPresent()){
            throw new EmailAlreadyExistsException("Email Already exists for the Employee");
        }
        Employee employee = modelMapper.map(employeeDto,Employee.class);
        /*Employee employee = new Employee(
                employeeDto.getId(),
                employeeDto.getFirstName(),
                employeeDto.getLastName(),
                employeeDto.getEmail()
        );*/

        Employee savedEmployee= employeeRepository.save(employee);

        EmployeeDto savedEmployeeDto = modelMapper.map(savedEmployee,EmployeeDto.class);
        /*EmployeeDto savedEmployeeDto = new EmployeeDto(
                savedEmployee.getId(),
                savedEmployee.getFirstName(),
                savedEmployee.getLastName(),
                savedEmployee.getEmail()
        );*/

        return savedEmployeeDto;
    }


    //@CircuitBreaker(name = "${spring.application.name}",fallbackMethod = "getDefaultDepartment") //added as part of circuit breaker Fault tolerance implementation
    @Retry(name ="${spring.application.name}" ,fallbackMethod = "getDefaultDepartment") //added as part of Retry Fault tolerance implementation
    @Override
    public APIResponseDto getEmployeeById(Long employeeId) {

        logger.info("Inside getEmployeeById() method");

        Employee employee = employeeRepository.findById(employeeId).orElseThrow(
                ()->new ResourceNotFoundException("Employee","employeeId",employeeId)
        );
        EmployeeDto employeeDto = modelMapper.map(employee,EmployeeDto.class);


        //Using RestTemplate to communicate with Department microservice

        /*ResponseEntity<DepartmentDto> responseEntity = restTemplate.getForEntity("http://localhost:8080/api/departments/"+employee.getDepartmentCode(),
                DepartmentDto.class);
        System.out.println("Response Entity="+responseEntity.toString());
        DepartmentDto departmentDto = responseEntity.getBody();
        System.out.println("Response Entity Body="+responseEntity.getBody().toString());*/


        //Using WebClient to communicate with the Department service Microservice
        /*DepartmentDto departmentDto = webClient.get()
                .uri("http://localhost:8080/api/departments/"+employee.getDepartmentCode())
                .retrieve()
                .bodyToMono(DepartmentDto.class)
                .block();*/

        DepartmentDto departmentDto = apiClient.getDepartment(employee.getDepartmentCode());

        //Using WebClient to communicate with the Organization service Microservice
        OrganizationDto organizationDto= webClient.get().
                uri("http://localhost:8083/api/organizations/getByOrganizationCode/"+employee.getOrganizationCode()).
                retrieve().
                bodyToMono(OrganizationDto.class).
                block();


        // Converting Employee entity to the employee DTO with Parameterized constructor
        /*EmployeeDto employeeDto = new EmployeeDto(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail()
        );*/

        APIResponseDto apiResponseDto = new APIResponseDto();
        apiResponseDto.setEmployee(employeeDto);
        apiResponseDto.setDepartment(departmentDto);
        apiResponseDto.setOrganization(organizationDto);

        return apiResponseDto;
    }

    @Override
    public List<EmployeeDto> getEmployeesByDepartmentCode(String departmentCode) {
            List<Employee> employees = employeeRepository.findByDepartmentCode(departmentCode);
            List<EmployeeDto> employeeDtoList= employees.stream().map(employee -> modelMapper.map(employee,EmployeeDto.class)).collect(Collectors.toList());
            System.out.println("Employees belong to department code "+departmentCode+" = "+employeeDtoList);
            return employeeDtoList;
    }

    // fallback method of circuit breaker
    public APIResponseDto getDefaultDepartment(Long employeeId,Exception exception) {

        logger.info("Inside getDefaultDepartment() fallback method");
        Employee employee = employeeRepository.findById(employeeId).orElseThrow(
                ()->new ResourceNotFoundException("Employee","employeeId",employeeId)
        );
        EmployeeDto employeeDto = modelMapper.map(employee,EmployeeDto.class);


        //created default departmentdto
        DepartmentDto departmentDto = new DepartmentDto();
        departmentDto.setDepartmentName("Default Department");
        departmentDto.setDepartmentCode("DF001");
        departmentDto.setDepartmentDescription("Default department description");

        APIResponseDto apiResponseDto = new APIResponseDto();
        apiResponseDto.setEmployee(employeeDto);
        apiResponseDto.setDepartment(departmentDto);

        return apiResponseDto;

    }
}
