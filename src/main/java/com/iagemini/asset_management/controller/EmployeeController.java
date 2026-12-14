package com.iagemini.asset_management.controller;

import com.iagemini.asset_management.dto.PageResponse;
import com.iagemini.asset_management.dto.employee.EmployeeInputDto;
import com.iagemini.asset_management.dto.employee.EmployeeOutputDto;
import com.iagemini.asset_management.service.EmployeeService;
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
@RequestMapping("/api/employees")
@Validated
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }


    //Registrare un nuovo dipendente.
    @PostMapping()
    public ResponseEntity<EmployeeOutputDto> createEmployee(@Valid @RequestBody EmployeeInputDto inputDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.createEmployee(inputDto));
    }


    //Consultare il dettaglio di un singolo dipendente.
    @GetMapping("{id}")
    public ResponseEntity<EmployeeOutputDto> getEmployeeById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    //Consultare l'elenco di tutti i dipendenti attivi.
    @GetMapping()
    public ResponseEntity<PageResponse<EmployeeOutputDto>> getAllActiveEmployees(
            @PageableDefault(page = 0, size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(employeeService.getAllActiveEmployees(pageable));
    }

    //Disattivare un dipendente.
    @PatchMapping("{id}/deactivate")
    public ResponseEntity<EmployeeOutputDto> deactivateEmployee(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.deactivateEmployee(id));
    }

}
