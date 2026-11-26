package com.iagemini.asset_management.dto.assignment;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssignmentInputDto {

    @NotNull(message = "L'id del dipendente non può essere null")
    private Long employeeId;

    @NotNull(message = "L'id del device non può essere null")
    private Long deviceId;


}
