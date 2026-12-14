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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AssignmentServiceTest {

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private AssignmentMapper assignmentMapper;

    @Mock
    private DeviceRepository deviceRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DeviceMapper deviceMapper;

    @InjectMocks
    private AssignmentService assignmentService;


    @Test
    public void createDeviceAssignment_whenDeviceIsAvailable_returnAssignment() {

        Assignment assignment = createAssignment();

        Employee employee = createEmployee();
        employee.setActive(Boolean.TRUE);

        Device device = createDevice();
        device.setStatus(DeviceStatus.AVAILABLE);

        AssignmentOutputDto outputDto = createOutputDto();

        when(assignmentRepository.save(any(Assignment.class))).thenReturn(assignment);
        when(assignmentMapper.toOutputDto(assignment)).thenReturn(outputDto);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(deviceRepository.findById(1L)).thenReturn(Optional.of(device));

        //act

        AssignmentOutputDto result = assignmentService.createDeviceAssignment(1L, 1L);

        //assert

        assertNotNull(result);
        assertEquals(DeviceStatus.ASSIGNED, device.getStatus());

        // A differenza di EmployeeService e DeviceService (dove è il mock del mapper a consegnare
        // al Service l'oggetto creato nell'Arrange, quindi la stessa istanza in memoria),
        // qui il Service istanzia "new Assignment()" internamente: la nostra variabile dell'Arrange
        // resta intatta (createdAt = null).
        // Usiamo argThat() per ispezionare l'oggetto reale passato a save() e verificarne i campi.
        verify(assignmentRepository, times(1)).save(argThat(savedAssignment ->
                savedAssignment.getCreatedAt() != null &&
                        savedAssignment.getStartDate() != null &&
                        savedAssignment.getEmployee().equals(employee) &&
                        savedAssignment.getDevice().equals(device)
        ));
        verify(deviceRepository, times(1)).save(any());


    }

    @Test
    public void createDeviceAssignment_whenDeviceIsNotAvailable_returnBusinessRuleException() {

        Employee employee = createEmployee();
        employee.setActive(Boolean.TRUE);

        Device device = createDevice();
        device.setStatus(DeviceStatus.ASSIGNED);

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(deviceRepository.findById(1L)).thenReturn(Optional.of(device));

        //act and assert

        assertThrows(BusinessRuleException.class, () -> assignmentService.createDeviceAssignment(1L, 1L));

        verify(assignmentRepository, never()).save(any());
        verify(deviceRepository, never()).save(any());

    }

    @Test
    public void createDeviceAssignment_whenEmployeeIsNotActive_returnBusinessRuleException() {

        Employee employee = createEmployee();
        employee.setActive(Boolean.FALSE);

        Device device = createDevice();
        device.setStatus(DeviceStatus.AVAILABLE);

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(deviceRepository.findById(1L)).thenReturn(Optional.of(device));

        //act and assert

        assertThrows(BusinessRuleException.class, () -> assignmentService.createDeviceAssignment(1L, 1L));

        verify(assignmentRepository, never()).save(any());
        verify(deviceRepository, never()).save(any());

    }

    @Test
    public void createDeviceAssignment_whenEmployeeIsNotExists_returnResourceNotFoundException() {

        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> assignmentService.createDeviceAssignment(1L, 1L));

        verify(assignmentRepository, never()).save(any());
    }

    @Test
    public void createDeviceAssignment_whenDeviceIsNotExists_returnResourceNotFoundException() {

        Employee employee = createEmployee();

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(deviceRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> assignmentService.createDeviceAssignment(1L, 1L));

        verify(assignmentRepository, never()).save(any());
        verify(deviceRepository, never()).save(any());

    }


    @Test
    public void deviceReturn_whenAllIsOk_returnAssignmentOutput() {
        Device device = createDevice();
        device.setStatus(DeviceStatus.ASSIGNED);

        Assignment assignment = createAssignment();
        assignment.setDevice(device);

        AssignmentOutputDto outputDto = createOutputDto();


        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(assignment));
        when(assignmentMapper.toOutputDto(assignment)).thenReturn(outputDto);
        when(assignmentRepository.save(assignment)).thenReturn(assignment);

        //act

        AssignmentOutputDto result = assignmentService.deviceReturn(1L);

        //assert

        assertNotNull(result);
        assertNotNull(assignment.getEndDate());
        assertEquals(DeviceStatus.AVAILABLE, device.getStatus());

        verify(assignmentRepository, times(1)).save(any());
        verify(deviceRepository, times(1)).save(any());

    }

    @Test
    public void deviceReturn_whenAssignmentIsNotExists_returnResourceNotFoundException() {

        when(assignmentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> assignmentService.deviceReturn(1L));

        verify(assignmentRepository, never()).save(any());
        verify(deviceRepository, never()).save(any());
    }

    @Test
    public void deviceReturn_whenEndDateExists_returnBusinessRuleException() {

        Assignment assignment = createAssignment();
        assignment.setEndDate(OffsetDateTime.now(ZoneOffset.UTC));
        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(assignment));

        assertThrows(BusinessRuleException.class, () -> assignmentService.deviceReturn(1L));
        verify(assignmentRepository, never()).save(any());
        verify(deviceRepository, never()).save(any());

    }

    @Test
    public void getAssignmentByDevice_whenAssignmentExists_returnAssignmentOutput() {
        Assignment assignment = createAssignment();
        AssignmentOutputDto outputDto = createOutputDto();

        when(assignmentRepository.findByDevice_IdAndEndDateIsNull(1L)).thenReturn(Optional.of(assignment));
        when(assignmentMapper.toOutputDto(assignment)).thenReturn(outputDto);

        //act
        AssignmentOutputDto result = assignmentService.getAssignmentByDevice(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());

    }

    @Test
    public void getAssignmentByDevice_whenAssignmentDoesNotExist_returnResourceNotFoundException() {

        when(assignmentRepository.findByDevice_IdAndEndDateIsNull(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> assignmentService.getAssignmentByDevice(1L));

    }

    @Test
    public void getAllDeviceByEmployee_whenEmployeeExists_returnListDevices() {
        Device device1 = createDevice();
        Device device2 = new Device();
        device2.setId(2L);
        device2.setSerialNumber("Device02");

        Assignment assignment = createAssignment();
        assignment.setDevice(device1);
        Assignment assignment2 = new Assignment();
        assignment2.setId(2L);
        assignment2.setDevice(device2);

        DeviceOutputDto out1 = new DeviceOutputDto();
        out1.setId(1L);
        DeviceOutputDto out2 = new DeviceOutputDto();
        out2.setId(2L);
        out2.setSerialNumber("Device02");


        when(assignmentRepository.findAllByEmployee_IdAndEndDateIsNull(1L)).thenReturn(List.of(assignment, assignment2));
        when(deviceMapper.toOutputDto(device1)).thenReturn(out1);
        when(deviceMapper.toOutputDto(device2)).thenReturn(out2);
        when(employeeRepository.existsById(1L)).thenReturn(Boolean.TRUE);

        List<DeviceOutputDto> listaResult = assignmentService.getAllDeviceByEmployee(1L);

        assertEquals(2, listaResult.size());

    }

    @Test
    public void getAllDeviceByEmployee_whenEmployeeDoesNotExist_returnResourceNotFoundException() {
        when(employeeRepository.existsById(1L)).thenReturn(Boolean.FALSE);

        assertThrows(ResourceNotFoundException.class, () -> assignmentService.getAllDeviceByEmployee(1L));
    }

    @Test
    public void getAssignmentHistoryByDevice_whenDeviceExists_returnAssignmentsPage() {
        //arrange
        OffsetDateTime date = OffsetDateTime.now(ZoneOffset.UTC);
        Assignment ass1 = createAssignment();
        ass1.setStartDate(OffsetDateTime.now(ZoneOffset.UTC));
        Assignment ass2 = new Assignment();
        ass2.setId(2L);
        ass2.setEndDate(date);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Assignment> page = new PageImpl<>(List.of(ass1, ass2), pageable, 2);

        AssignmentOutputDto out1 = createOutputDto();
        AssignmentOutputDto out2 = new AssignmentOutputDto();
        out2.setId(2L);
        out2.setEndDate(date);

        when(assignmentRepository.findAllByDevice_Id(1L, pageable)).thenReturn(page);
        when(assignmentMapper.toOutputDto(ass1)).thenReturn(out1);
        when(assignmentMapper.toOutputDto(ass2)).thenReturn(out2);
        when(deviceRepository.existsById(1L)).thenReturn(Boolean.TRUE);

        //Act

        PageResponse<AssignmentOutputDto> result = assignmentService.getAssignmentHistoryByDevice(1L, pageable);

        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals(0, result.getPage());
        assertEquals(10, result.getSize());
        assertEquals(2, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        assertTrue(result.isLast());
    }

    @Test
    public void getAssignmentHistoryByDevice_whenDeviceDoesNotExist_returnResourceNotFound() {
        //arrange
        Pageable pageable = PageRequest.of(0, 10);

        when(deviceRepository.existsById(1L)).thenReturn(Boolean.FALSE);

        //Act

        assertThrows(ResourceNotFoundException.class, () -> assignmentService.getAssignmentHistoryByDevice(1L, pageable));

        verify(assignmentRepository, never()).findAllByDevice_Id(1L, pageable);

    }

    @Test
    public void getAssignmentHistoryByDevice_whenDeviceExists_returnEmptyAssignmentPage() {
        //arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Assignment> page = Page.empty(pageable);


        when(assignmentRepository.findAllByDevice_Id(1L, pageable)).thenReturn(page);
        when(deviceRepository.existsById(1L)).thenReturn(Boolean.TRUE);

        //Act

        PageResponse<AssignmentOutputDto> result = assignmentService.getAssignmentHistoryByDevice(1L, pageable);

        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());
    }

    @Test
    public void getAssignmentHistoryByEmployee_whenEmployeeExists_returnAssignmentsPage() {
        //arrange
        OffsetDateTime date = OffsetDateTime.now(ZoneOffset.UTC);
        Assignment ass1 = createAssignment();
        ass1.setStartDate(OffsetDateTime.now(ZoneOffset.UTC));
        Assignment ass2 = new Assignment();
        ass2.setId(2L);
        ass2.setEndDate(date);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Assignment> page = new PageImpl<>(List.of(ass1, ass2), pageable, 2);

        AssignmentOutputDto out1 = createOutputDto();
        AssignmentOutputDto out2 = new AssignmentOutputDto();
        out2.setId(2L);
        out2.setEndDate(date);

        when(assignmentRepository.findAllByEmployee_Id(1L, pageable)).thenReturn(page);
        when(assignmentMapper.toOutputDto(ass1)).thenReturn(out1);
        when(assignmentMapper.toOutputDto(ass2)).thenReturn(out2);
        when(employeeRepository.existsById(1L)).thenReturn(Boolean.TRUE);

        //Act

        PageResponse<AssignmentOutputDto> result = assignmentService.getAssignmentHistoryByEmployee(1L, pageable);

        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals(0, result.getPage());
        assertEquals(10, result.getSize());
        assertEquals(2, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        assertTrue(result.isLast());
    }

    @Test
    public void getAssignmentHistoryByEmployee_whenEmployeeExists_returnEmptyAssignmentPage() {
        //arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Assignment> page = Page.empty(pageable);


        when(assignmentRepository.findAllByEmployee_Id(1L, pageable)).thenReturn(page);
        when(employeeRepository.existsById(1L)).thenReturn(Boolean.TRUE);

        //Act

        PageResponse<AssignmentOutputDto> result = assignmentService.getAssignmentHistoryByEmployee(1L, pageable);

        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());
    }

    @Test
    public void getAssignmentHistoryByEmployee_whenEmployeeDoesNotExist_returnResourceNotFound() {
        //arrange
        Pageable pageable = PageRequest.of(0, 10);

        when(employeeRepository.existsById(1L)).thenReturn(Boolean.FALSE);

        //Act

        assertThrows(ResourceNotFoundException.class, () -> assignmentService.getAssignmentHistoryByEmployee(1L, pageable));

        verify(assignmentRepository, never()).findAllByEmployee_Id(1L, pageable);
    }


    private static AssignmentOutputDto createOutputDto() {
        AssignmentOutputDto outputDto = new AssignmentOutputDto();
        outputDto.setId(1L);
        return outputDto;
    }

    private static Employee createEmployee() {
        Employee employee = new Employee();
        employee.setId(1L);
        employee.setName("Marco");
        employee.setSurname("Rossi");
        employee.setBadgeNumber("Badge-001");
        return employee;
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

    private static Assignment createAssignment() {
        Assignment assignment = new Assignment();
        assignment.setId(1L);
        return assignment;
    }
}
