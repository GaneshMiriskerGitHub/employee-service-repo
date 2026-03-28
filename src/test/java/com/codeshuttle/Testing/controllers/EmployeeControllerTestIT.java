package com.codeshuttle.Testing.controllers;

import com.codeshuttle.Testing.dto.EmployeeDto;
import com.codeshuttle.Testing.entities.Employee;
import com.codeshuttle.Testing.repositories.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;


class EmployeeControllerTestIT extends AbstractIntegrationTest {

    @Autowired
    EmployeeRepository employeeRepository;

    @Autowired
    ModelMapper modelMapper;

    // Data Set Up
    Employee testEmployee;
    EmployeeDto testEmployeeDto;

    @BeforeEach
    void setUpData() {
        testEmployee = Employee.builder()
                .email("newEmp@gmail.com")
                .name("newEmp")
                .salary(99999999999L).build();

        testEmployeeDto = EmployeeDto.builder()
                .email("newEmp@gmail.com")
                .name("newEmp")
                .salary(99999999999L).build();
        employeeRepository.deleteAll();
    }

    // GET API

    @Test
    void testGetEmployeeById_success() {
        Employee savedEmployee = employeeRepository.save(testEmployee);

        webTestClient.get()
                .uri("/employees/{id}", savedEmployee.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody(EmployeeDto.class)
                .isEqualTo(modelMapper.map(savedEmployee, EmployeeDto.class));
//                .value(employeeDtoObj -> {
//                    Assertions.assertThat(employeeDtoObj.getEmail()).isEqualTo(savedEmployee.getEmail());
//                    Assertions.assertThat(employeeDtoObj.getId()).isEqualTo(savedEmployee.getId());
//                });
    }

    @Test
    void testGetEmployeeById_failure() {

        webTestClient.get()
                .uri("/employees/{id}", 1L)
                .exchange()
                .expectStatus().isNotFound();

    }

    // CREATE API

    @Test
    void testcreateNewEmployee_success() {

        webTestClient.post()
                .uri("/employees")
                .bodyValue(testEmployeeDto)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.name").isEqualTo(testEmployeeDto.getName());

    }

    @Test
    void testcreateNewEmployee_failure() {

        Employee savedEmployee = employeeRepository.save(testEmployee);

        webTestClient.post()
                .uri("/employees")
                .bodyValue(testEmployeeDto)
                .exchange()
                .expectStatus()
                .is5xxServerError();

    }

    // UPDATE API

    @Test
    void testUpdateEmployee_success() {

        Employee savedEmployee = employeeRepository.save(testEmployee);

        webTestClient.put()
                .uri("/employees/{id}", savedEmployee.getId())
                .bodyValue(testEmployeeDto)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void testUpdateEmployee_whenTryingToUpdateEmail_thenThrowRunTimeException() {

        Employee savedEmployee = employeeRepository.save(testEmployee);

        testEmployeeDto.setEmail("random@gmail.com");

        webTestClient.put()
                .uri("/employees/{id}", savedEmployee.getId())
                .bodyValue(testEmployeeDto)
                .exchange()
                .expectStatus().is5xxServerError();

    }

    @Test
    void testUpdateEmployee_whenTryingToUpdateEmployeeThatDoesNotExists_thenThrowRunTimeException() {

        webTestClient.put()
                .uri("/employees/{id}", 1L)
                .bodyValue(testEmployeeDto)
                .exchange()
                .expectStatus().isNotFound();

    }

    @Test
    void testDeleteEmployee_whenEmployeeFound_thenDeleteEmployee() {

        Employee savedEmployee = employeeRepository.save(testEmployee);

        webTestClient.delete()
                .uri("/employees/{id}", savedEmployee.getId())
                .exchange()
                .expectStatus().isNoContent();

    }

    @Test
    void testDeleteEmployee_whenEmployeeNotFound_thenThrowRunTimeException() {

        webTestClient.delete()
                .uri("/employees/{id}", 1L)
                .exchange()
                .expectStatus().isNotFound();

    }

}