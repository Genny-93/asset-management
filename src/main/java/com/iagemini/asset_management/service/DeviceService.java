package com.iagemini.asset_management.service;

import com.iagemini.asset_management.dto.device.DeviceInputDto;
import com.iagemini.asset_management.mapper.DeviceMapper;
import com.iagemini.asset_management.model.entity.Device;
import com.iagemini.asset_management.model.entity.DeviceStatus;
import com.iagemini.asset_management.repository.DeviceRepository;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final DeviceMapper deviceMapper;

    public DeviceService(DeviceRepository deviceRepository, DeviceMapper deviceMapper) {
        this.deviceRepository = deviceRepository;
        this.deviceMapper = deviceMapper;
    }

    //createDevice: controlla che il serialNumber non sia già presente, imposta lo stato iniziale a AVAILABLE, valorizza createdAt e salva.

    public Device createDevice(DeviceInputDto inputDto) {
        if (deviceRepository.existsBySerialNumberIgnoreCase(inputDto.getSerialNumber())) throw new IllegalArgumentException("Serial Number già esistente");

        Device newDevice = deviceMapper.toDevice(inputDto);

        newDevice.setStatus(DeviceStatus.AVAILABLE);
        newDevice.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        return deviceRepository.save(newDevice);

    }

    //getDeviceById: recupera il dispositivo o lancia eccezione se non esiste.

    public Device getDeviceById(Long id) {
        return deviceRepository.findById(id).orElseThrow(()-> new NoSuchElementException("Id del device non esiste"));
    }

    //getDevicesByStatus: filtra per DeviceStatus.

    public List<Device> getDevicesByStatus(DeviceStatus status) {
        return deviceRepository.findAllByStatus(status);
    }

    //updateDeviceStatus: recupera il dispositivo, aggiorna stato e updatedAt, e salva.

    public Device updateDeviceStatus(Long id, DeviceStatus status) {

        Device device = getDeviceById(id);
        device.setStatus(status);
        device.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        return deviceRepository.save(device);

    }

}
