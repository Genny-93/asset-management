package com.iagemini.asset_management.dto.device;

import com.iagemini.asset_management.model.entity.DeviceStatus;

import java.time.OffsetDateTime;

public class DeviceOutputDto {


    private String serialNumber;

    private String type;

    private String brand;

    private String model;

    private DeviceStatus status;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;

}
