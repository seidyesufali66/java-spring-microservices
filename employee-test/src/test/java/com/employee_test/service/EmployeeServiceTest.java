package com.employee_test.service;

import com.employee_test.TestContainerConfiguration;
import com.employee_test.dto.EmployeeDto;
import com.employee_test.entity.EmployeeEntity;
import com.employee_test.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
@Import(TestContainerConfiguration.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE) //to use docker container only
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;    //to create mock

    @Spy
    private ModelMapper modelMapper;


    @InjectMocks
    private EmployeeService employeeService;

    private EmployeeEntity mockEmployeeEntity;
    private EmployeeDto mockEmployeeDto;

    private Long id = 1L;

    //Create an employee
    @BeforeEach
    void setup(){
        mockEmployeeEntity = EmployeeEntity
                .builder()
                .id(id)
                .name("Alic")
                .email("alice@gmail.com")
                .salary(100000.00)
                .build();

        mockEmployeeDto = modelMapper.map(mockEmployeeEntity,EmployeeDto.class);
    }

    // Test getEmployeeById() when EmployeeId is present then return EmployeeDto
    @Test
    public void testGetEmployeeById_WhenEmployeeIdIsPresent_ThenReturnEmployeeDto(){


        //assign
        when(employeeRepository.findById(id)).thenReturn(Optional.of(mockEmployeeEntity));  // to stub mock

        //act
        EmployeeDto employeeDto = employeeService.getEmployeeById(1L);
        //assert
        assertThat(employeeDto).isNotNull();
        assertThat(employeeDto.getId()).isEqualTo(mockEmployeeEntity.getId());
        assertThat(employeeDto.getEmail()).isEqualTo(mockEmployeeEntity.getEmail());

        verify(employeeRepository,only()).findById(id);     //to verify mock

    }

    // Test createNewEmployee() when employee valid then create new employee
    @Test
    public void testCreateNewEmployee_WhenValidEmployee_ThenCreateNewEmployee(){

        //assign
        when(employeeRepository.findByEmail(anyString())).thenReturn(List.of());
        when(employeeRepository.save(any(EmployeeEntity.class))).thenReturn(mockEmployeeEntity);


        //act
        EmployeeDto employeeDto = employeeService.createNewEmployee(mockEmployeeDto);  //to stub mock

        //assert
        assertThat(employeeDto).isNotNull();
        assertThat(employeeDto.getEmail()).isEqualTo(mockEmployeeDto.getEmail());

        ArgumentCaptor<EmployeeEntity> employeeEntityArgumentCaptor = ArgumentCaptor.forClass(EmployeeEntity.class);  //argument captor

        verify(employeeRepository).save(employeeEntityArgumentCaptor.capture());    //to verify mock

        EmployeeEntity captorEmployeeEntity = employeeEntityArgumentCaptor.getValue();
        assertThat(captorEmployeeEntity.getEmail()).isEqualTo(mockEmployeeEntity.getEmail());



    }

}