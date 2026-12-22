package com.iagemini.asset_management.controller;

import com.iagemini.asset_management.dto.PageResponse;
import com.iagemini.asset_management.dto.device.DeviceInputDto;
import com.iagemini.asset_management.dto.device.DeviceOutputDto;
import com.iagemini.asset_management.model.entity.DeviceStatus;
import com.iagemini.asset_management.service.DeviceService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
@Validated
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    //Registrare un nuovo dispositivo.
    @PostMapping()
    public ResponseEntity<DeviceOutputDto> createDevice(@Valid @RequestBody DeviceInputDto inputDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(deviceService.createDevice(inputDto));
    }

    //Consultare il dettaglio di un singolo dispositivo.
    @GetMapping("{id}")
    public ResponseEntity<DeviceOutputDto> getDeviceById(@PathVariable Long id) {
        return ResponseEntity.ok(deviceService.getDeviceById(id));
    }

    /*
    //Consultare l'elenco dei dispositivi filtrati per stato.
    @GetMapping()
    public ResponseEntity<List<DeviceOutputDto>> getDevicesByStatus(@RequestParam DeviceStatus status) {
        return ResponseEntity.ok(deviceService.getDevicesByStatus(status));
    }*/

    //Aggiornare lo stato di un dispositivo.
    @PatchMapping("{id}/status")
    public ResponseEntity<DeviceOutputDto> updateDeviceStatus(@PathVariable Long id, @RequestParam DeviceStatus status) {
        return ResponseEntity.ok(deviceService.updateDeviceStatus(id, status));
    }

    @GetMapping()
    public ResponseEntity<PageResponse<DeviceOutputDto>> searchDevices(@RequestParam(required = false) DeviceStatus status,
                                                                         @RequestParam(required = false) String brand,
                                                                         @RequestParam(required = false) String model,
                                                                         @RequestParam(required = false) String serialNumber,
                                                                         @RequestParam(required = false) String type,
                                                                         @PageableDefault(page = 0, size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
                                                                         Pageable pageable) {
        return ResponseEntity.ok(deviceService.searchDevices(status, brand, model, serialNumber, type, pageable));
    }

}
