package com.codeshuttle.Testing.services.impl;

import com.codeshuttle.Testing.TestContainerConfiguration;
import com.codeshuttle.Testing.dto.EmployeeDto;
import com.codeshuttle.Testing.entities.Employee;
import com.codeshuttle.Testing.exceptions.ResourceNotFoundException;
import com.codeshuttle.Testing.repositories.EmployeeRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.Optional;
import java.util.TimeZone;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

//@SpringBootTest
@Import(TestContainerConfiguration.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    EmployeeRepository employeeRepository;

    @Spy
    ModelMapper modelMapper; //  when you want original object instead of a fake one

    @InjectMocks
    EmployeeServiceImpl employeeService;

    // -- DATA - SETUP
    Long id = 1L;
    Employee    mockedEmployee;
    EmployeeDto mockedEmployeeDto;

    static {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
    }

    @BeforeEach
    public void setUpDate() {

        mockedEmployee = Employee.builder().id(1L).name("abc").email("abc@gmail.com").salary(123L).build();
        mockedEmployeeDto = EmployeeDto.builder().id(1L).name("abc").email("abc@gmail.com").salary(123L).build();

    }

    // GET Method -- Start ---
    @Test
    void getEmployeeById_when_EmployeeIdIsFound_thenReturnEmployee() {
        // Arrange
        Mockito.when(employeeRepository.findById(id)).thenReturn(Optional.of(mockedEmployee));


        // Act
        EmployeeDto employeeDto = employeeService.getEmployeeById(id);


        // Assert
        Assertions.assertThat(employeeDto.getId()).isEqualTo(id);
        Assertions.assertThat(employeeDto.getEmail()).isEqualTo(mockedEmployee.getEmail());
        Mockito.verify(employeeRepository).findById(id);
        Mockito.verify(employeeRepository, Mockito.times(1)).findById(id);


    }


    @Test
    void testCreateNewEmployee_whenEmployeeIsValid_thenCreateNewEmployee() {

        // Arrange
        Mockito.when(employeeRepository.findByEmail(anyString())).thenReturn(List.of());
        Mockito.when(employeeRepository.save(any(Employee.class))).thenReturn(mockedEmployee);

        // Act
        EmployeeDto newCreatedEmployeeDto = employeeService.createNewEmployee(mockedEmployeeDto);


        // Assert
        Assertions.assertThat(newCreatedEmployeeDto).isNotNull();
        Assertions.assertThat(newCreatedEmployeeDto.getEmail()).isEqualTo(mockedEmployeeDto.getEmail());
        Mockito.verify(employeeRepository).save(any(Employee.class));

        /*
        You can also verify whether the object Employee.class passed in argument what is it ?, that also you can verify
        With the help of ArgumentCaptor.class
         */

        ArgumentCaptor<Employee> employeeArgumentCaptor = ArgumentCaptor.forClass(Employee.class);
        Mockito.verify(employeeRepository).save(employeeArgumentCaptor.capture());

        Assertions.assertThat(employeeArgumentCaptor.getValue().getEmail()).isEqualTo(mockedEmployee.getEmail());

    }

    @Test
    void testGetEmployeeById_whenEmployeeNotFound_thenThrowResourceNotFoundException() {

        // Arrange
        Mockito.when(employeeRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        Assertions.assertThatThrownBy(() -> employeeService.getEmployeeById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found with id: " + id);

        Mockito.verify(employeeRepository).findById(id);

    }

    @Test
    void testCreateNewEmployee_whenEmployeeWithSameEmailAlreadyExists_thenThrowRunTimeException() {

        // Arrange
        Mockito.when(employeeRepository.findByEmail(anyString())).thenReturn(List.of(mockedEmployee));

        // Act & Assert
        Assertions.assertThatThrownBy(() -> employeeService.createNewEmployee(mockedEmployeeDto))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Employee already exists with email: " + mockedEmployeeDto.getEmail());

    }

    @Test
    void testUpdateEmployee_whenEmployeeDoesNotExists_thenThrowResourceNotFoundException() {

        // Arrange
        Mockito.when(employeeRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        Assertions.assertThatThrownBy(() -> employeeService.updateEmployee(id, mockedEmployeeDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found with id: " + id);


    }

    @Test
    void testUpdateEmployee_whenEmployeeEmailDoesNotMatch_thenThrowRuntimeException() {

        // Arrange
        Mockito.when(employeeRepository.findById(id)).thenReturn(Optional.of(mockedEmployee));
        mockedEmployeeDto.setEmail("random@gmail.com");

        // Act & Assert
        Assertions.assertThatThrownBy(() -> employeeService.updateEmployee(id, mockedEmployeeDto))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("The email of the employee cannot be updated");

    }

    @Test
    void testUpdateEmployee_whenEmployeeDtoIsValid_thenUpdateTheEmployee() {

        // Arrange
        Mockito.when(employeeRepository.findById(id)).thenReturn(Optional.of(mockedEmployee));
        Mockito.when(employeeRepository.save(any(Employee.class))).thenReturn(mockedEmployee);

        // Act
        EmployeeDto updatedEmployeeDto = employeeService.updateEmployee(id, mockedEmployeeDto);

        // Assert
        Assertions.assertThat(updatedEmployeeDto).isNotNull();
        Assertions.assertThat(updatedEmployeeDto.getEmail()).isEqualTo(mockedEmployee.getEmail());

    }

    @Test
    void testDeleteEmployee_whenEmployeeDoesNotExists_thenThrowResourceNotFoundException() {

        // Arrange
        Mockito.when(employeeRepository.existsById(id)).thenReturn(false);

        // Act & Assert
        Assertions.assertThatThrownBy(() -> employeeService.deleteEmployee(id))
                        .isInstanceOf(ResourceNotFoundException.class)
                        .hasMessage("Employee not found with id: " + id);
    }

    @Test
    void testDeleteEmployee_whenEmployeeExists_thenDeleteEmployee() {

        // Arrange
        Mockito.when(employeeRepository.existsById(id)).thenReturn(true);

        // Act & Assert
        Assertions.assertThatCode(() -> employeeService.deleteEmployee(id))
                .doesNotThrowAnyException();

        Mockito.verify(employeeRepository).deleteById(id);



    }


}