package com.codeshuttle.Testing.repositories;


import com.codeshuttle.Testing.TestContainerConfiguration;
import com.codeshuttle.Testing.entities.Employee;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.TimeZone;

@Import(TestContainerConfiguration.class)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EmployeeRepositoryTest {

    static {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
    }

    @Autowired
    EmployeeRepository employeeRepository;

    @BeforeEach
    public void setUpEmployee() {
        Employee employee = Employee.builder()
                .name("NewEmployee1")
                .salary(100000L)
                .email("newEmp_1@gmail.com").build();

        employeeRepository.save(employee);
    }


    @Test
    void findByEmail_whenEmailIsPresent_thenReturnEmployeeList() {

        // Arrange - Ready the data to test with
        String email = "newEmp_1@gmail.com";

        // Act - Permform the operation
        List<Employee> employeeList = employeeRepository.findByEmail(email);

        // Assert - Validate the results
        Assertions.assertThat(employeeList).isNotNull();
        Assertions.assertThat(employeeList).isNotEmpty();
        Assertions.assertThat(employeeList).hasSize(1);


    }

    @Test
    void findByEmail_whenEmailIsNotPresent_thenReturnEmptyEmployeeList() {

        // Arrange - Ready the data to test with
        String email = "dabhidiDibhidi@gmail.com";

        // Act - Permform the operation
        List<Employee> employeeList = employeeRepository.findByEmail(email);

        // Assert - Validate the results
        Assertions.assertThat(employeeList).isNotNull();
        Assertions.assertThat(employeeList).isEmpty();
    }



}