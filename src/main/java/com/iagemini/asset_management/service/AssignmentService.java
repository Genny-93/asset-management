package com.iagemini.asset_management.service;


import com.iagemini.asset_management.dto.PageResponse;
import com.iagemini.asset_management.dto.assignment.AssignmentOutputDto;
import com.iagemini.asset_management.dto.device.DeviceOutputDto;
import com.iagemini.asset_management.exception.customexception.BusinessRuleException;
import com.iagemini.asset_management.exception.customexception.ResourceNotFoundException;
import com.iagemini.asset_management.mapper.AssignmentMapper;
import com.iagemini.asset_management.mapper.DeviceMapper;
import com.iagemini.asset_management.model.entity.Assignment;
import com.iagemini.asset_management.model.entity.Device;
import com.iagemini.asset_management.model.entity.DeviceStatus;
import com.iagemini.asset_management.model.entity.Employee;
import com.iagemini.asset_management.repository.AssignmentRepository;
import com.iagemini.asset_management.repository.DeviceRepository;
import com.iagemini.asset_management.repository.EmployeeRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@Transactional
@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final DeviceRepository deviceRepository;
    private final EmployeeRepository employeeRepository;
    private final AssignmentMapper assignmentMapper;
    private final DeviceMapper deviceMapper;


    public AssignmentService(AssignmentRepository assignmentRepository, DeviceRepository deviceRepository, EmployeeRepository employeeRepository, AssignmentMapper assignmentMapper, DeviceMapper deviceMapper) {
        this.assignmentRepository = assignmentRepository;
        this.deviceRepository = deviceRepository;
        this.employeeRepository = employeeRepository;
        this.assignmentMapper = assignmentMapper;
        this.deviceMapper = deviceMapper;
    }

/*
Assegnazione di un dispositivo: il sistema deve permettere di affidare un dispositivo a un dipendente, registrando il momento in cui l'assegnazione inizia.
L'operazione è consentita solo se il dipendente è attivo e il dispositivo è effettivamente disponibile. Una volta assegnato, il dispositivo non deve più risultare disponibile per altri.*/

    public AssignmentOutputDto createDeviceAssignment(Long idEmployee, Long idDevice) {

        Assignment newAssignment = new Assignment();
        Employee employee = employeeRepository.findById(idEmployee).orElseThrow(() -> new ResourceNotFoundException("Dipendente non trovato"));
        Device device = getDevice(idDevice);

        // Funziona perché in Java ogni costante enum viene istanziata una sola volta dalla JVM (singleton).
        // Poiché == per gli oggetti confronta i riferimenti in memoria ed è null-safe, è preferibile rispetto a .equals().
        if (employee.getActive() && (device.getStatus() == DeviceStatus.AVAILABLE)) {
            newAssignment.setDevice(device);
            newAssignment.setEmployee(employee);
            newAssignment.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
            newAssignment.setStartDate(OffsetDateTime.now(ZoneOffset.UTC));

            updateStatusDevice(device);
            return assignmentMapper.toOutputDto(assignmentRepository.save(newAssignment));
        }
        throw new BusinessRuleException("Dispositivo non assegnabile o dipendente non attivo");

    }


/*Restituzione di un dispositivo: il sistema deve permettere di chiudere un'assegnazione in corso quando il dispositivo viene riconsegnato, registrando il momento della restituzione e
rendendo il dispositivo nuovamente disponibile. Non deve essere possibile effettuare la restituzione di un dispositivo che non ha un'assegnazione aperta.*/

    public AssignmentOutputDto deviceReturn(Long idAssignment) {
        Assignment assignment = assignmentRepository.findById(idAssignment).orElseThrow(() -> new ResourceNotFoundException("Assegnazione non trovata"));

        if (assignment.getEndDate() != null) throw new BusinessRuleException("Assegnazione già chiusa");

        assignment.setEndDate(OffsetDateTime.now(ZoneOffset.UTC));
        assignment.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        Device device = assignment.getDevice();
        device.setStatus(DeviceStatus.AVAILABLE);
        device.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        deviceRepository.save(device);
        return assignmentMapper.toOutputDto(assignmentRepository.save(assignment));
    }

/*Consultazione delle assegnazioni attive: il sistema deve consentire di verificare:
- tutti i dispositivi attualmente in carico a un determinato dipendente;
- l'assegnazione attualmente in corso per un determinato dispositivo.*/

    public List<DeviceOutputDto> getAllDeviceByEmployee(Long idEmployee) {
        if (!employeeRepository.existsById(idEmployee)) throw new ResourceNotFoundException("Dipendente non trovato");

        List<DeviceOutputDto> deviceList = new ArrayList<>();
        assignmentRepository.findAllByEmployee_IdAndEndDateIsNull(idEmployee).forEach(assignment -> deviceList.add(deviceMapper.toOutputDto(assignment.getDevice())));
        return deviceList;

    }

    public AssignmentOutputDto getAssignmentByDevice(Long idDevice) {
        return assignmentMapper.toOutputDto(assignmentRepository.findByDevice_IdAndEndDateIsNull(idDevice).orElseThrow(() -> new ResourceNotFoundException("Nessuna assegnazione per questo dispositivo")));
    }


    //Consultazione delle assegnazioni attive e non attive per un singolo dipendente
    public PageResponse<AssignmentOutputDto> getAssignmentHistoryByEmployee(Long employeeId, Pageable pageable) {
        if (!employeeRepository.existsById(employeeId)) throw new ResourceNotFoundException("Dipendente non trovato");
        Page<AssignmentOutputDto> page = assignmentRepository.findAllByEmployee_Id(employeeId, pageable)
                .map(assignment -> assignmentMapper.toOutputDto(assignment));

        return new PageResponse<>(page);

    }

    //Consultazione delle assegnazioni attive e non attive per un singolo device
    public PageResponse<AssignmentOutputDto> getAssignmentHistoryByDevice(Long deviceId, Pageable pageable) {
        if (!deviceRepository.existsById(deviceId)) throw new ResourceNotFoundException("Device non trovato");
        Page<AssignmentOutputDto> page = assignmentRepository.findAllByDevice_Id(deviceId, pageable)
                .map(assignment -> assignmentMapper.toOutputDto(assignment));

        return new PageResponse<>(page);
    }


    private void updateStatusDevice(Device device) {
        device.setStatus(DeviceStatus.ASSIGNED);
        device.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        deviceRepository.save(device);
    }

    private Device getDevice(Long idDevice) {
        return deviceRepository.findById(idDevice).orElseThrow(() -> new ResourceNotFoundException("Device non trovato"));
    }
}
