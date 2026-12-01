package com.iagemini.asset_management.service;

import com.iagemini.asset_management.dto.employee.EmployeeInputDto;
import com.iagemini.asset_management.dto.employee.EmployeeOutputDto;
import com.iagemini.asset_management.exception.customexception.BusinessRuleException;
import com.iagemini.asset_management.exception.customexception.DuplicateResourceException;
import com.iagemini.asset_management.exception.customexception.ResourceNotFoundException;
import com.iagemini.asset_management.mapper.EmployeeMapper;
import com.iagemini.asset_management.model.entity.Assignment;
import com.iagemini.asset_management.model.entity.Employee;
import com.iagemini.asset_management.repository.AssignmentRepository;
import com.iagemini.asset_management.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import java.util.List;
import java.util.Optional;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {

    //crea oggetto finto di una dipendenza
    @Mock
    private EmployeeRepository employeeRepository;

    //crea oggetto finto di una dipendenza
    @Mock
    private EmployeeMapper employeeMapper;

    @Mock
    private AssignmentRepository assignmentRepository;

    //crea istanza reale della classe che si vuole testare e ci inietta i Mock dichiarati
    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void getEmployeeById_whenEmployeeExists_returnEmployee() {

        //ARRANGE
        Employee employee = new Employee();
        employee.setId(1L);
        employee.setName("Marco");
        employee.setSurname("Rossi");
        employee.setBadgeNumber("Badge-001");

        EmployeeOutputDto outputDto = new EmployeeOutputDto();
        outputDto.setId(1L);
        outputDto.setName("Marco");
        outputDto.setSurname("Rossi");
        outputDto.setBadgeNumber("Badge-001");

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeMapper.toOutputDto(employee)).thenReturn(outputDto);

        //ACT

        EmployeeOutputDto result = employeeService.getEmployeeById(1L);

        //ASSERT
        assertNotNull(result);
        assertEquals("Marco", result.getName());

    }

    @Test
    void getEmployeeById_whenEmployeeDoesNotExist_throwResourceNotFoundException() {
        //Arrange
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        //Act e assert
        assertThrows(ResourceNotFoundException.class, () -> employeeService.getEmployeeById(99L));

    }

    @Test
    void createEmployee_whenEmployeeDoesNotExist_returnEmployee() {
        //Arrange
        Employee employee = new Employee();
        employee.setId(1L);
        employee.setName("Marco");
        employee.setSurname("Rossi");
        employee.setBadgeNumber("Badge-001");

        EmployeeOutputDto outputDto = new EmployeeOutputDto();
        outputDto.setId(1L);
        outputDto.setName("Marco");
        outputDto.setSurname("Rossi");
        outputDto.setBadgeNumber("Badge-001");

        EmployeeInputDto inputDto = new EmployeeInputDto();
        inputDto.setName("Marco");
        inputDto.setSurname("Rossi");
        inputDto.setBadgeNumber("Badge-001");

        when(employeeRepository.save(employee)).thenReturn(employee);
        when(employeeMapper.toEmployee(inputDto)).thenReturn(employee);
        when(employeeMapper.toOutputDto(employee)).thenReturn(outputDto);

        //Act
        EmployeeOutputDto result = employeeService.createEmployee(inputDto);

        //Assert

        assertEquals(1L, result.getId());
        assertNotNull(result);
        assertTrue(employee.getActive());
        assertNotNull(employee.getCreatedAt());
        verify(employeeRepository, times(1)).save(any());

    }

    @Test
    void createEmployee_whenEmployeeBadgeNumberExists_returnThrowDuplicateException() {

        //Arrange

        EmployeeInputDto inputDto = new EmployeeInputDto();
        inputDto.setName("Marco");
        inputDto.setSurname("Rossi");
        inputDto.setBadgeNumber("Badge-001");


        when(employeeRepository.existsByBadgeNumberIgnoreCase(inputDto.getBadgeNumber())).thenReturn(true);

        //Assert

        assertThrows(DuplicateResourceException.class, () -> employeeService.createEmployee(inputDto));

        verify(employeeRepository, never()).save(any());


    }

    @Test
    void createEmployee_whenEmployeeEmailExists_returnThrowDuplicateException() {

        //Arrange

        EmployeeInputDto inputDto = new EmployeeInputDto();
        inputDto.setName("Marco");
        inputDto.setSurname("Rossi");
        inputDto.setEmail("marco-rossi@email.it");

        when(employeeRepository.existsByEmailIgnoreCase(inputDto.getEmail())).thenReturn(true);

        //Assert

        assertThrows(DuplicateResourceException.class, () -> employeeService.createEmployee(inputDto));
        verify(employeeRepository, never()).save(any());

    }

    @Test
    void deactivateEmployee_whenEmployeeExists_returnEmployee() {
        //Arrange
        Employee employee = new Employee();
        employee.setId(1L);
        employee.setName("Marco");
        employee.setSurname("Rossi");
        employee.setBadgeNumber("Badge-001");
        employee.setActive(Boolean.TRUE);

        EmployeeOutputDto outputDto = new EmployeeOutputDto();
        outputDto.setId(1L);
        outputDto.setName("Marco");
        outputDto.setSurname("Rossi");
        outputDto.setBadgeNumber("Badge-001");

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(employeeMapper.toOutputDto(employee)).thenReturn(outputDto);

        //act

        EmployeeOutputDto result = employeeService.deactivateEmployee(1L);

        //assert
        assertNotNull(result);
        assertEquals(false, employee.getActive());
        assertNotNull(employee.getUpdatedAt());
        verify(employeeRepository, times(1)).save(any());

    }

    @Test
    void deactivateEmployee_whenEmployeeIdNotExists_returnThrowResourceNotFoundException() {
        //Arrange

        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());

        //assert
        assertThrows(ResourceNotFoundException.class, () -> employeeService.deactivateEmployee(1L));
        verify(employeeRepository, never()).save(any());

    }

    @Test
    void deactivateEmployee_whenEmployeeAssignmentIsNotEmpty_returnThrowBusinessRuleException() {
        //Arrange

        Assignment assignment = new Assignment();

        Employee employee = new Employee();
        employee.setId(1L);
        employee.setName("Marco");
        employee.setSurname("Rossi");
        employee.setBadgeNumber("Badge-001");

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(assignmentRepository.findAllByEmployee_IdAndEndDateIsNull(1L)).thenReturn(List.of(assignment));

        //assert
        assertThrows(BusinessRuleException.class, () -> employeeService.deactivateEmployee(1L));
        verify(employeeRepository, never()).save(any());

    }

    @Test
    void getAllActiveEmployees_whenActiveEmployeesExist_returnEmployeeList() {

        // Arrange
        Employee emp1 = new Employee();
        emp1.setId(1L);
        emp1.setName("Marco");
        emp1.setActive(Boolean.TRUE);

        Employee emp2 = new Employee();
        emp2.setId(2L);
        emp2.setName("Luca");
        emp2.setActive(Boolean.TRUE);

        EmployeeOutputDto dto1 = new EmployeeOutputDto();
        dto1.setId(1L);
        dto1.setName("Marco");

        EmployeeOutputDto dto2 = new EmployeeOutputDto();
        dto2.setId(2L);
        dto2.setName("Luca");

        when(employeeRepository.findAllByActiveTrue()).thenReturn(List.of(emp1, emp2));
        when(employeeMapper.toOutputDto(emp1)).thenReturn(dto1);
        when(employeeMapper.toOutputDto(emp2)).thenReturn(dto2);

        // Act
        List<EmployeeOutputDto> result = employeeService.getAllActiveEmployees();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Marco", result.get(0).getName());
        assertEquals("Luca", result.get(1).getName());
    }

    @Test
    void getAllActiveEmployees_whenNoActiveEmployeesExist_returnEmptyList() {
        // Arrange
        when(employeeRepository.findAllByActiveTrue()).thenReturn(List.of());

        // Act
        List<EmployeeOutputDto> result = employeeService.getAllActiveEmployees();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
