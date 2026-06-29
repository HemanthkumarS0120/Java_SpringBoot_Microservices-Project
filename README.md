# Java Spring Boot Microservices Project


A full microservices system built with Spring Boot and Spring Cloud. The architecture includes an API Gateway, service registry (Eureka), centralized config server, and three business services — Employee, Department, and Organization — connected via OpenFeign, Resilience4j circuit breaking, and MySQL.


---


## Table of Contents


- [Tech Stack](#tech-stack)
- [Services Overview](#services-overview)
- [Architecture Overview](#architecture-overview)
- [Project Structure](#project-structure)
- [Service Details](#service-details)
- [Getting Started](#getting-started)
- [Running Order](#running-order)


---


## Tech Stack


| Technology                        | Version      |
|-----------------------------------|--------------|
| Java                              | 21           |
| Spring Boot                       | 3.4.6        |
| Spring Cloud                      | 2024.0.1     |
| Spring Data JPA                   | -            |
| Spring Web / WebFlux              | -            |
| Spring Cloud Netflix Eureka       | -            |
| Spring Cloud Config Server/Client | -            |
| Spring Cloud Gateway              | -            |
| Spring Cloud OpenFeign            | -            |
| Resilience4j (Circuit Breaker)    | -            |
| Spring Cloud Bus (AMQP)           | -            |
| Spring Boot Actuator              | -            |
| ModelMapper                       | 3.2.6        |
| Lombok                            | -            |
| MySQL                             | -            |
| Maven                             | Per-service  |


---


## Services Overview


| Service              | Port   | Description                                         |
|----------------------|--------|-----------------------------------------------------|
| `service-registry`   | 8761   | Eureka Server — all services register here          |
| `config-server`      | 8888   | Centralized configuration for all services          |
| `api-gateway`        | 8080   | Single entry point — routes to downstream services  |
| `employee-service`   | -      | Manages employee records; calls dept/org services   |
| `department-service` | -      | Manages department records                          |
| `organization-service` | -    | Manages organization records                        |


---


## Architecture Overview


```
Client
  │
  ▼
┌─────────────────┐
│   API Gateway   │  ← Spring Cloud Gateway + Eureka Client
└────────┬────────┘
         │  routes to
         ▼
┌──────────────────────────────────────────┐
│  employee-service  │  department-service  │  organization-service
│  (Eureka Client)   │  (Eureka Client)     │  (Eureka Client)
└──────────────────────────────────────────┘
         │  registers with
         ▼
┌─────────────────────┐
│   Service Registry  │  ← Eureka Server (port 8761)
│   (service-registry)│
└─────────────────────┘
         │
         ▼
┌─────────────────────┐
│   Config Server     │  ← Centralized config (port 8888)
└─────────────────────┘


employee-service ──OpenFeign──► department-service
employee-service ──OpenFeign──► organization-service
Resilience4j circuit breaker applied on Feign calls
```


---


## Project Structure


```
Java_SpringBoot_Microservices-Project/
├── api-gateway/
│   └── pom.xml                             # Gateway + Eureka Client
├── config-server/
│   └── pom.xml                             # Config Server + Eureka Client
├── service-registry/
│   └── pom.xml                             # Eureka Server
├── employee-service/
│   └── src/main/java/com/microservices/employeeservice/
│       ├── controller/                     # REST controllers
│       ├── dto/                            # Request/response DTOs
│       ├── entity/                         # JPA entities
│       ├── exception/                      # Exception handling
│       ├── repository/                     # Spring Data JPA repositories
│       ├── service/                        # Business logic
│       └── EmployeeServiceApplication.java
├── department-service/
│   └── src/main/java/com/microservices/departmentservice/
└── organization-service/
    └── src/main/java/com/microservices/organization_service/
```


---


## Service Details


### service-registry
- Runs Netflix Eureka Server
- All other services register with it for discovery
- Dashboard available at **http://localhost:8761**


### config-server
- Runs Spring Cloud Config Server
- Serves centralized configuration to all services
- Also registered with Eureka


### api-gateway
- Spring Cloud Gateway (reactive)
- Routes client requests to registered microservices via Eureka
- Dependencies: `spring-cloud-starter-gateway`, `spring-cloud-starter-netflix-eureka-client`, `spring-boot-starter-actuator`


### employee-service
Full-featured service with:
- `spring-boot-starter-data-jpa` + MySQL for persistence
- `spring-cloud-starter-openfeign` for calling department and organization services
- `spring-cloud-starter-circuitbreaker-resilience4j` for fault tolerance
- `spring-cloud-starter-config` for consuming config server
- `spring-cloud-starter-bus-amqp` for dynamic config refresh
- `spring-boot-starter-actuator` for health/metrics
- `modelmapper` for DTO mapping


### department-service & organization-service
- Similar structure to employee-service
- Registered with Eureka for service discovery


---


## Getting Started


### Prerequisites


- Java 21+
- Maven
- MySQL 8+
- RabbitMQ (for Spring Cloud Bus config refresh)


### Clone the Repository


```bash
git clone https://github.com/HemanthkumarS0120/Java_SpringBoot_Microservices-Project.git
cd Java_SpringBoot_Microservices-Project
```


---


## Running Order


Start services in this order to ensure correct dependency resolution:


**1. Service Registry (Eureka Server)**
```bash
cd service-registry
./mvnw spring-boot:run
# Eureka Dashboard → http://localhost:8761
```


**2. Config Server**
```bash
cd config-server
./mvnw spring-boot:run
```


**3. Business Services** (can be started in any order after the above)
```bash
cd department-service && ./mvnw spring-boot:run
cd organization-service && ./mvnw spring-boot:run
cd employee-service && ./mvnw spring-boot:run
```


**4. API Gateway**
```bash
cd api-gateway
./mvnw spring-boot:run
# API entry point → http://localhost:8080
```


> On Windows, replace `./mvnw` with `mvnw.cmd`.


---


## Notes


- All services must be registered with Eureka before the API Gateway routes requests correctly.
- Resilience4j circuit breakers on the employee-service protect against failures in department/organization service calls.
- Spring Cloud Bus (AMQP/RabbitMQ) enables config refresh across all services without restarting them.



