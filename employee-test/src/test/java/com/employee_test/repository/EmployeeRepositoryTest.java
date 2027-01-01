package com.employee_test.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.employee_test.TestContainerConfiguration;
import com.employee_test.entity.EmployeeEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.util.List;

@Import(TestContainerConfiguration.class)
@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EmployeeRepositoryTest {
    @Autowired
    private EmployeeRepository employeeRepository;
   private EmployeeEntity employee;
 @BeforeEach
    void setUp() {
     employee = EmployeeEntity.builder()
             .name("John Deo")
             .email("john.doe@example.com")
             .salary(50000.0)
             .build();
 }
    @Test
        //Test 'findByEmail()' when Email is valid then return Employee
    void testFindByEmail_whenEmailIsValid_thenReturnEmployee() {
     employeeRepository.save(employee);
        //Act, When
        List<EmployeeEntity> employeeEntityList = employeeRepository.findByEmail(employee.getEmail());

        //Assert, Then
        assertThat(employeeEntityList).isNotNull();
        assertThat(employeeEntityList).isNotEmpty();
        assertThat(employeeEntityList.get(0).getEmail()).isEqualTo(employee.getEmail());
    }


    @Test
        //Test 'findByEmail()' when Email is not found then return empty Employee List
    void testFindByEmail_whenEmailIsNotFound_thenReturnEmptyEmployeeList() {
     String email="bob@gmail.com";
        //Act, When
        List<EmployeeEntity> employeeEntityList = employeeRepository.findByEmail("non.existent@example.com");

        //Assert, Then
        assertThat(employeeEntityList).isNotNull();
        assertThat(employeeEntityList).isEmpty();
    }
}