package com.iagemini.asset_management.mapper;

import com.iagemini.asset_management.dto.device.DeviceInputDto;
import com.iagemini.asset_management.dto.device.DeviceOutputDto;
import com.iagemini.asset_management.model.entity.Device;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DeviceMapper {

    Device toDevice(DeviceInputDto inputDto);

    DeviceOutputDto toOutputDto(Device device);
}
