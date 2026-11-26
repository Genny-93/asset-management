package com.iagemini.asset_management.dto.device;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class DeviceInputDto {

    @NotBlank
    private String serialNumber;

    @NotBlank
    private String type;

    @NotBlank
    private String brand;

    @NotBlank
    private String model;
}
