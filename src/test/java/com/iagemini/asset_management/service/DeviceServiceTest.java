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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DeviceServiceTest {


    @Mock
    private DeviceRepository deviceRepository;

    @Mock
    private DeviceMapper deviceMapper;

    @InjectMocks
    private DeviceService deviceService;


    //public DeviceOutputDto createDevice(DeviceInputDto inputDto)

    @Test
    public void createDevice_whenDeviceDoesNotExist_returnDevice() {
        //Arrange

        DeviceInputDto inputDto = createInputDto();

        Device device = createDevice();

        DeviceOutputDto outputDto = createOutputDto();


        when(deviceRepository.save(device)).thenReturn(device);
        when(deviceMapper.toDevice(inputDto)).thenReturn(device);
        when(deviceMapper.toOutputDto(device)).thenReturn(outputDto);

        DeviceOutputDto result = deviceService.createDevice(inputDto);


        assertNotNull(result);
        assertEquals(1L, result.getId());

        assertNotNull(device.getCreatedAt());
        assertEquals(DeviceStatus.AVAILABLE, device.getStatus());

        verify(deviceRepository, times(1)).save(any());
    }


    @Test
    public void createDevice_whenDeviceExists_returnDuplicateResourceException() {
        DeviceInputDto inputDto = createInputDto();

        when(deviceRepository.existsBySerialNumberIgnoreCase(inputDto.getSerialNumber())).thenReturn(Boolean.TRUE);

        assertThrows(DuplicateResourceException.class, () -> deviceService.createDevice(inputDto));

        verify(deviceRepository, never()).save(any());

    }

    @Test
    public void getDeviceById_whenDeviceExists_returnDevice() {
        //Arrange

        Device device = createDevice();

        DeviceOutputDto outputDto = createOutputDto();


        when(deviceRepository.findById(1L)).thenReturn(Optional.of(device));
        when(deviceMapper.toOutputDto(device)).thenReturn(outputDto);

        DeviceOutputDto result = deviceService.getDeviceById(1L);


        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Philips", result.getBrand());

    }

    @Test
    public void getDeviceById_whenDeviceDoesNotExists_returnResourceNotFoundException() {

        when(deviceRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> deviceService.getDeviceById(1L));
    }

    @Test
    public void updateDeviceStatus_whenDeviceExists_returnDevice() {


        Device device = createDevice();
        device.setStatus(DeviceStatus.AVAILABLE);

        DeviceOutputDto outputDto = createOutputDto();

        when(deviceRepository.findById(1L)).thenReturn(Optional.of(device));
        when(deviceRepository.save(device)).thenReturn(device);
        when(deviceMapper.toOutputDto(device)).thenReturn(outputDto);

        DeviceOutputDto result = deviceService.updateDeviceStatus(1L, DeviceStatus.DISMISSED);

        assertNotNull(result);
        assertEquals(DeviceStatus.DISMISSED, device.getStatus());
        assertNotNull(device.getUpdatedAt());

    }

    @Test
    public void updateDeviceStatus_whenDeviceDoesNotExist_returnResourceNotFoundException() {


        when(deviceRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> deviceService.updateDeviceStatus(1L, DeviceStatus.DISMISSED));
        verify(deviceRepository, never()).save(any());

    }

    @Test
    public void getDevicesByStatus_whenDeviceExists_returnListDevices() {
        Device device1 = createDevice();

        Device device2 = new Device();
        device2.setBrand("Sony");
        device2.setSerialNumber("ABCD01");
        device2.setId(2L);

        DeviceOutputDto out1 = createOutputDto();

        DeviceOutputDto out2 = new DeviceOutputDto();
        out2.setBrand("Sony");
        out2.setId(2L);

        when(deviceRepository.findAllByStatus(DeviceStatus.AVAILABLE)).thenReturn(List.of(device1, device2));
        when(deviceMapper.toOutputDto(device1)).thenReturn(out1);
        when(deviceMapper.toOutputDto(device2)).thenReturn(out2);

        List<DeviceOutputDto> result = deviceService.getDevicesByStatus(DeviceStatus.AVAILABLE);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Philips", result.get(0).getBrand());
        assertEquals("Sony", result.get(1).getBrand());
    }

    @Test
    void searchDevices_whenFiltersMatchDevices_returnDevicePage() {
        // Arrange
        Device device1 = createDevice();
        device1.setStatus(DeviceStatus.AVAILABLE);

        Device device2 = new Device();
        device2.setId(2L);
        device2.setBrand("Philips");
        device2.setModel("Monitor");
        device2.setType("Elettronica");
        device2.setSerialNumber("ABCD01");
        device2.setStatus(DeviceStatus.AVAILABLE);

        DeviceOutputDto out1 = createOutputDto();

        DeviceOutputDto out2 = new DeviceOutputDto();
        out2.setId(2L);
        out2.setBrand("Philips");
        out2.setModel("Monitor");
        out2.setType("Elettronica");
        out2.setSerialNumber("ABCD01");

        Pageable pageable = PageRequest.of(0, 10);
        Page<Device> page = new PageImpl<>(List.of(device1, device2), pageable, 2);

        when(deviceRepository.findAll(ArgumentMatchers.<Specification<Device>>any(), eq(pageable))).thenReturn(page);
        when(deviceMapper.toOutputDto(device1)).thenReturn(out1);
        when(deviceMapper.toOutputDto(device2)).thenReturn(out2);

        // Act
        PageResponse<DeviceOutputDto> result = deviceService.searchDevices(
                DeviceStatus.AVAILABLE, "phil", "t", "abcd", "elett", pageable
        );

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals(1L, result.getContent().get(0).getId());
        assertEquals("Philips", result.getContent().get(0).getBrand());
        assertEquals(2L, result.getContent().get(1).getId());
        assertEquals("Philips", result.getContent().get(1).getBrand());

        assertEquals(0, result.getPage());
        assertEquals(10, result.getSize());
        assertEquals(2, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        assertTrue(result.isLast());

        verify(deviceRepository, times(1)).findAll(ArgumentMatchers.<Specification<Device>>any(), eq(pageable));
    }

    @Test
    void searchDevices_whenNoFiltersProvided_returnAllDevicesPage() {
        // Arrange
        Device device1 = createDevice();
        Device device2 = new Device();
        device2.setId(2L);
        device2.setBrand("Sony");
        device2.setSerialNumber("ABCD01");

        DeviceOutputDto out1 = createOutputDto();
        DeviceOutputDto out2 = new DeviceOutputDto();
        out2.setId(2L);
        out2.setBrand("Sony");

        Pageable pageable = PageRequest.of(0, 10);
        Page<Device> page = new PageImpl<>(List.of(device1, device2), pageable, 2);

        when(deviceRepository.findAll(ArgumentMatchers.<Specification<Device>>any(), eq(pageable))).thenReturn(page);
        when(deviceMapper.toOutputDto(device1)).thenReturn(out1);
        when(deviceMapper.toOutputDto(device2)).thenReturn(out2);

        // Act
        PageResponse<DeviceOutputDto> result = deviceService.searchDevices(null, null, null, null, null, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals("Philips", result.getContent().get(0).getBrand());
        assertEquals("Sony", result.getContent().get(1).getBrand());

        assertEquals(0, result.getPage());
        assertEquals(10, result.getSize());
        assertEquals(2, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        assertTrue(result.isLast());

        verify(deviceRepository, times(1)).findAll(ArgumentMatchers.<Specification<Device>>any(), eq(pageable));
    }

    @Test
    void searchDevices_whenNoDevicesMatch_returnEmptyPage() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Device> emptyPage = Page.empty(pageable);

        when(deviceRepository.findAll(ArgumentMatchers.<Specification<Device>>any(), eq(pageable))).thenReturn(emptyPage);

        // Act
        PageResponse<DeviceOutputDto> result = deviceService.searchDevices(
                DeviceStatus.DISMISSED, "MarcaInesistente", null, null, null, pageable
        );

        // Assert
        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());
        assertEquals(0, result.getPage());
        assertEquals(10, result.getSize());
        assertEquals(0, result.getTotalElements());
        assertEquals(0, result.getTotalPages());
        assertTrue(result.isLast());

        verify(deviceRepository, times(1)).findAll(ArgumentMatchers.<Specification<Device>>any(), eq(pageable));
        verify(deviceMapper, never()).toOutputDto(any(Device.class));
    }

    private static DeviceOutputDto createOutputDto() {
        DeviceOutputDto outputDto = new DeviceOutputDto();
        outputDto.setId(1L);
        outputDto.setBrand("Philips");
        outputDto.setModel("Tablet");
        outputDto.setType("Elettronica");
        outputDto.setSerialNumber("ABCD00");
        return outputDto;
    }

    private static Device createDevice() {
        Device device = new Device();
        device.setBrand("Philips");
        device.setModel("Tablet");
        device.setType("Elettronica");
        device.setSerialNumber("ABCD00");
        device.setId(1L);
        return device;
    }

    private static DeviceInputDto createInputDto() {
        DeviceInputDto inputDto = new DeviceInputDto();
        inputDto.setBrand("Philips");
        inputDto.setModel("Tablet");
        inputDto.setType("Elettronica");
        inputDto.setSerialNumber("ABCD00");
        return inputDto;
    }
}
