package com.iagemini.asset_management.service;

import com.iagemini.asset_management.dto.PageResponse;
import com.iagemini.asset_management.dto.employee.EmployeeInputDto;
import com.iagemini.asset_management.dto.employee.EmployeeOutputDto;
import com.iagemini.asset_management.exception.customexception.BusinessRuleException;
import com.iagemini.asset_management.exception.customexception.DuplicateResourceException;
import com.iagemini.asset_management.exception.customexception.ResourceNotFoundException;
import com.iagemini.asset_management.mapper.EmployeeMapper;
import com.iagemini.asset_management.model.entity.Employee;
import com.iagemini.asset_management.repository.AssignmentRepository;
import com.iagemini.asset_management.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final AssignmentRepository assignmentRepository;
    private final EmployeeMapper employeeMapper;

    public EmployeeService(EmployeeRepository employeeRepository, AssignmentRepository assignmentRepository, EmployeeMapper employeeMapper) {
        this.employeeRepository = employeeRepository;
        this.assignmentRepository = assignmentRepository;
        this.employeeMapper = employeeMapper;
    }


    //createEmployee: controlla che email e badgeNumber non esistano già, imposta active = true, valorizza createdAt e salva.

    public EmployeeOutputDto createEmployee(EmployeeInputDto inputDto) {
        Employee newEmployee;
        if (employeeRepository.existsByBadgeNumberIgnoreCase(inputDto.getBadgeNumber()) || employeeRepository.existsByEmailIgnoreCase(inputDto.getEmail()))
            throw new DuplicateResourceException("Email o BadgeNumber già esistenti");
        newEmployee = employeeMapper.toEmployee(inputDto);
        newEmployee.setActive(Boolean.TRUE);
        newEmployee.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        return employeeMapper.toOutputDto(employeeRepository.save(newEmployee));
    }

    //getEmployeeById: recupera il dipendente o lancia eccezione se non trovato.

    public EmployeeOutputDto getEmployeeById(Long id) {
        return employeeMapper.toOutputDto(employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Dipendente non trovato con id: " + id)));
    }

    //getAllActiveEmployees: restituisce solo i dipendenti attivi.

    public PageResponse<EmployeeOutputDto> getAllActiveEmployees(Pageable pageable) {

        Page<EmployeeOutputDto> page = employeeRepository.findAllByActiveTrue(pageable)
                .map(employee -> employeeMapper.toOutputDto(employee));

        return new PageResponse<>(page);

    }

    //deactivateEmployee (soft delete): recupera il dipendente, controlla tramite AssignmentRepository che non abbia assegnazioni ancora aperte, imposta active = false, aggiorna updatedAt e salva.
    public EmployeeOutputDto deactivateEmployee(Long id) {
        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Dipendente non trovato con id: " + id));
        //controlla tramite assignmentrepository che non abbia assegnazioni ancora aperte
        if (!assignmentRepository.findAllByEmployee_IdAndEndDateIsNull(id).isEmpty())
            throw new BusinessRuleException("Il dipendente ha ancora dei dispositivi assegnati");
        employee.setActive(Boolean.FALSE);
        employee.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        return employeeMapper.toOutputDto(employeeRepository.save(employee));
    }

}
