package com.iagemini.asset_management.controller;


import com.iagemini.asset_management.dto.PageResponse;
import com.iagemini.asset_management.dto.assignment.AssignmentInputDto;
import com.iagemini.asset_management.dto.assignment.AssignmentOutputDto;
import com.iagemini.asset_management.dto.device.DeviceOutputDto;
import com.iagemini.asset_management.service.AssignmentService;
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
@RequestMapping("/api/assignments")
@Validated
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    //Assegnare un dispositivo a un dipendente.
    @PostMapping()
    public ResponseEntity<AssignmentOutputDto> createAssignment(@Valid @RequestBody AssignmentInputDto inputDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assignmentService.createDeviceAssignment(inputDto.getEmployeeId(), inputDto.getDeviceId()));
    }

    //Registrare la restituzione di un dispositivo.
    @PatchMapping("{idAssignment}/return")
    public ResponseEntity<AssignmentOutputDto> returnDevice(@PathVariable Long idAssignment) {
        return ResponseEntity.ok(assignmentService.deviceReturn(idAssignment));
    }

    //Consultare l'elenco dei dispositivi attualmente in carico a un dipendente.
    @GetMapping("/employees/{employeeId}/devices")
    public ResponseEntity<List<DeviceOutputDto>> getDevicesByEmployee(@PathVariable Long employeeId) {
        return ResponseEntity.ok(assignmentService.getAllDeviceByEmployee(employeeId));
    }

    //Consultare l'assegnazione attualmente attiva per un dispositivo.
    @GetMapping("/devices/{deviceId}")
    public ResponseEntity<AssignmentOutputDto> getActiveAssignmentByDevice(@PathVariable Long deviceId) {
        return ResponseEntity.ok(assignmentService.getAssignmentByDevice(deviceId));
    }

    //Storico completo (assegnazioni sia aperte che chiuse) per un singolo dipendente.
    @GetMapping("/employees/{employeeId}/history")
    public ResponseEntity<PageResponse<AssignmentOutputDto>> getAssignmentHistoryByEmployee(@PathVariable Long employeeId,
                                                                                            @PageableDefault(page = 0, size = 10, sort = "startDate", direction = Sort.Direction.DESC)
                                                                                            Pageable pageable) {
        return ResponseEntity.ok(assignmentService.getAssignmentHistoryByEmployee(employeeId, pageable));
    }


    //Storico completo (Assegnazioni sia aperte che chiuse) per un singolo device.
    @GetMapping("/devices/{deviceId}/history")
    public ResponseEntity<PageResponse<AssignmentOutputDto>> getAssignmentHistoryByDevice(@PathVariable Long deviceId,
                                                                                          @PageableDefault(page = 0, size = 10, sort = "startDate", direction = Sort.Direction.DESC)
                                                                                          Pageable pageable) {
        return ResponseEntity.ok(assignmentService.getAssignmentHistoryByDevice(deviceId, pageable));
    }


}
