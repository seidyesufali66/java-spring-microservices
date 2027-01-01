package net.javaguides.ems_backend.service;

import net.javaguides.ems_backend.dto.EmployeeDto;
import net.javaguides.ems_backend.entity.Employee;

import java.util.List;

public interface EmployeeService {
    public EmployeeDto getEmployeeById(Long employeeId);
    public List<EmployeeDto> getAllEmployees();
    public EmployeeDto createEmployee(EmployeeDto employee);
    public EmployeeDto updateEmployee(EmployeeDto employee);
    public void deleteEmployee(Long id);

}
