package com.iagemini.asset_management.dto.assignment;

import com.iagemini.asset_management.dto.device.DeviceOutputDto;
import com.iagemini.asset_management.dto.employee.EmployeeOutputDto;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
public class AssignmentOutputDto {

    private Long id;

    private EmployeeOutputDto employee;

    private DeviceOutputDto device;

    private OffsetDateTime startDate;

    private OffsetDateTime endDate;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;
}
