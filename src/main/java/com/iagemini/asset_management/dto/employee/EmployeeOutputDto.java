package com.iagemini.asset_management.dto.employee;


import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
public class EmployeeOutputDto {

    private Long id;

    private String name;

    private String surname;

    private String email;

    private String badgeNumber;

    private Boolean active;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;

}
