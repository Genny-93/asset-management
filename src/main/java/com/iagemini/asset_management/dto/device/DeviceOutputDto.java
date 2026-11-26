package com.iagemini.asset_management.dto.device;

import com.iagemini.asset_management.model.entity.DeviceStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
public class DeviceOutputDto {

    private Long id;

    private String serialNumber;

    private String type;

    private String brand;

    private String model;

    private DeviceStatus status;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;

}
