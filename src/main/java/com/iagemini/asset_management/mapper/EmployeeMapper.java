package com.iagemini.asset_management.mapper;

import com.iagemini.asset_management.dto.employee.EmployeeInputDto;
import com.iagemini.asset_management.dto.employee.EmployeeOutputDto;
import com.iagemini.asset_management.model.entity.Employee;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {

    Employee toEmployee (EmployeeInputDto inputDto);

    EmployeeOutputDto toOutputDto (Employee employee);
}
