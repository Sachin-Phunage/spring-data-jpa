package com.home.employees;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {

    @Mock
    EmployeeRepository employeeRepository;

    @Mock
    EmployeeMapper employeeMapper;

    @InjectMocks
    EmployeeService employeeService;

    @Test
    void findAllEmployees_returnsAllEmployees() {
        Employee e1 = new Employee();
        e1.setEmployeeId(1L);
        e1.setFirstName("John");

        Employee e2 = new Employee();
        e2.setEmployeeId(2L);
        e2.setFirstName("Jane");

        when(employeeRepository.findAll()).thenReturn(List.of(e1, e2));

        List<Employee> result = employeeService.findAllEmployees();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("John", result.get(0).getFirstName());
        assertEquals("Jane", result.get(1).getFirstName());

        verify(employeeRepository, times(1)).findAll();
        verifyNoMoreInteractions(employeeRepository, employeeMapper);
    }

    @Test
    void findEmployeeById_returnsEmployee_whenPresent() {
        Employee e = new Employee();
        e.setEmployeeId(10L);
        e.setFirstName("Alice");

        when(employeeRepository.findById(10L)).thenReturn(Optional.of(e));

        Employee result = employeeService.findEmployeeById(10L);

        assertNotNull(result);
        assertEquals(10L, result.getEmployeeId());
        assertEquals("Alice", result.getFirstName());

        verify(employeeRepository).findById(10L);
    }

    @Test
    void findEmployeeById_throwsNoSuchElement_whenNotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> employeeService.findEmployeeById(99L));

        verify(employeeRepository).findById(99L);
    }

    @Test
    void createNewEmployee_savesAndReturns() {
        Employee input = new Employee();
        input.setFirstName("New");
        Employee saved = new Employee();
        saved.setEmployeeId(5L);
        saved.setFirstName("New");

        when(employeeRepository.save(input)).thenReturn(saved);

        Employee result = employeeService.createNewEmployee(input);

        assertNotNull(result);
        assertEquals(5L, result.getEmployeeId());
        assertEquals("New", result.getFirstName());

        verify(employeeRepository).save(input);
    }

    @Test
    void deleteEmployee_callsRepository() {
        doNothing().when(employeeRepository).deleteById(7L);

        employeeService.deleteEmployee(7L);

        verify(employeeRepository).deleteById(7L);
    }

    @Test
    void updateEmployee_updatesFields_whenPresent() {
        Employee existing = new Employee();
        existing.setEmployeeId(20L);
        existing.setFirstName("Old");
        existing.setLastName("Name");

        Employee update = new Employee();
        update.setFirstName("Updated");
        update.setLastName(null); // should not overwrite

        when(employeeRepository.findById(20L)).thenReturn(Optional.of(existing));
        when(employeeRepository.save(existing)).thenReturn(existing);

        Employee result = employeeService.updateEmployee(20L, update);

        assertNotNull(result);
        assertEquals("Updated", result.getFirstName());
        assertEquals("Name", result.getLastName()); // unchanged

        verify(employeeRepository).findById(20L);
        verify(employeeRepository).save(existing);
    }

    @Test
    void updateEmployee_throwsNotFound_whenMissing() {
        when(employeeRepository.findById(30L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> employeeService.updateEmployee(30L, new Employee()));

        verify(employeeRepository).findById(30L);
    }

    @Test
    void updateUsingMapper_updatesUsingMapper_andSaves_whenExists() {
        Employee existing = new Employee();
        existing.setEmployeeId(40L);
        existing.setFirstName("Before");

        Employee incoming = new Employee();
        incoming.setFirstName("After");

        when(employeeRepository.findById(40L)).thenReturn(Optional.of(existing));
        // simulate mapper copying non-null fields from source to target
        doAnswer((Answer<Void>) invocation -> {
            Employee src = invocation.getArgument(0);
            Employee tgt = invocation.getArgument(1);
            if (src.getFirstName() != null) tgt.setFirstName(src.getFirstName());
            if (src.getLastName() != null) tgt.setLastName(src.getLastName());
            return null;
        }).when(employeeMapper).updateEmployeeRecord(any(Employee.class), any(Employee.class));

        when(employeeRepository.save(existing)).thenReturn(existing);

        Employee result = employeeService.updateUsingMapper(40L, incoming);

        assertNotNull(result);
        assertEquals("After", result.getFirstName());

        verify(employeeRepository).findById(40L);
        verify(employeeMapper).updateEmployeeRecord(incoming, existing);
        verify(employeeRepository).save(existing);
    }

    @Test
    void updateUsingMapper_throwsEntityNotFound_whenMissing() {
        when(employeeRepository.findById(50L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> employeeService.updateUsingMapper(50L, new Employee()));

        verify(employeeRepository).findById(50L);
        verifyNoMoreInteractions(employeeRepository, employeeMapper);
    }
}
