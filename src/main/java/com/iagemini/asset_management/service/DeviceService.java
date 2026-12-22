package com.iagemini.asset_management.service;

import com.iagemini.asset_management.dto.PageResponse;
import com.iagemini.asset_management.dto.device.DeviceInputDto;
import com.iagemini.asset_management.dto.device.DeviceOutputDto;
import com.iagemini.asset_management.exception.customexception.DuplicateResourceException;
import com.iagemini.asset_management.exception.customexception.ResourceNotFoundException;
import com.iagemini.asset_management.mapper.DeviceMapper;
import com.iagemini.asset_management.model.entity.Device;
import com.iagemini.asset_management.model.entity.DeviceStatus;
import com.iagemini.asset_management.repository.DeviceRepository;
import com.iagemini.asset_management.repository.specification.DeviceSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final DeviceMapper deviceMapper;

    public DeviceService(DeviceRepository deviceRepository, DeviceMapper deviceMapper) {
        this.deviceRepository = deviceRepository;
        this.deviceMapper = deviceMapper;
    }

    //createDevice: controlla che il serialNumber non sia già presente, imposta lo stato iniziale a AVAILABLE, valorizza createdAt e salva.

    public DeviceOutputDto createDevice(DeviceInputDto inputDto) {
        if (deviceRepository.existsBySerialNumberIgnoreCase(inputDto.getSerialNumber()))
            throw new DuplicateResourceException("Serial Number già esistente");

        Device newDevice = deviceMapper.toDevice(inputDto);

        newDevice.setStatus(DeviceStatus.AVAILABLE);
        newDevice.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        return deviceMapper.toOutputDto(deviceRepository.save(newDevice));

    }

    //getDeviceById: recupera il dispositivo o lancia eccezione se non esiste.

    public DeviceOutputDto getDeviceById(Long id) {
        return deviceMapper.toOutputDto(deviceRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Id del device non esiste")));
    }

    //getDevicesByStatus: filtra per DeviceStatus.

    public List<DeviceOutputDto> getDevicesByStatus(DeviceStatus status) {
        return deviceRepository.findAllByStatus(status)
                .stream()
                .map(device -> deviceMapper.toOutputDto(device))
                .toList();
    }

    //updateDeviceStatus: recupera il dispositivo, aggiorna stato e updatedAt, e salva.

    public DeviceOutputDto updateDeviceStatus(Long id, DeviceStatus status) {

        Device device = deviceRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Id del device non esiste"));
        device.setStatus(status);
        device.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        return deviceMapper.toOutputDto(deviceRepository.save(device));

    }

    @Transactional(readOnly = true)
    public PageResponse<DeviceOutputDto> searchDevices(DeviceStatus status, String brand, String model, String serialNumber, String type, Pageable pageable) {

        Specification<Device> spec = Specification.unrestricted();

        spec = spec.and(DeviceSpecification.hasStatus(status))
                .and(DeviceSpecification.brandContains(brand))
                .and(DeviceSpecification.modelContains(model))
                .and(DeviceSpecification.serialNumberContains(serialNumber))
                .and(DeviceSpecification.typeContains(type));

        Page<DeviceOutputDto> result = deviceRepository.findAll(spec, pageable).map(device -> deviceMapper.toOutputDto(device));

        return new PageResponse<>(result);

    }

}
