package com.employee_test.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class EmployeeDto {
    private Long id;

    private String name;

    private String email;

    private Double salary;
}