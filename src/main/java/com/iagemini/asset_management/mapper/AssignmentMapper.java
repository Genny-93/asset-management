package com.iagemini.asset_management.mapper;

import com.iagemini.asset_management.dto.assignment.AssignmentOutputDto;
import com.iagemini.asset_management.model.entity.Assignment;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AssignmentMapper {

    AssignmentOutputDto toOutputDto (Assignment assignment);
}
