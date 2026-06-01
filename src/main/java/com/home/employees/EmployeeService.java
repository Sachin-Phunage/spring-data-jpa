package com.home.employees;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {

    @Autowired
    EmployeeMapper employeeMapper;

    @Autowired
    EmployeeRepository employeeRepository;
    /*EmployeeService (EmployeeMapper employeeMapper,EmployeeRepository employeeRepository){
        this.employeeMapper = employeeMapper;
        this.employeeRepository = employeeRepository;
    }*/
    public List<Employee> findAllEmployees(){
        return employeeRepository.findAll();
    }

    public Employee findEmployeeById(Long employeeId){

        Optional<Employee> employee = employeeRepository.findById(employeeId);

        return employee.get();
    }

    public void deleteEmployee(Long employeeId){
        employeeRepository.deleteById(employeeId);
    }

    public Employee createNewEmployee(Employee employee){
        Employee newEmployee = employeeRepository.save(employee);
        return newEmployee;
    }

    public Employee updateEmployee(Long employeeId,Employee employeeRecordToUpdate){
        Optional<Employee> existingEmployeeRecord = employeeRepository.findById(employeeId);
        if(existingEmployeeRecord.isEmpty()){
              throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Employee record not found");
        }
        if(employeeRecordToUpdate.getFirstName()!=null){
            existingEmployeeRecord.get().setFirstName(employeeRecordToUpdate.getFirstName());
        }
        if(employeeRecordToUpdate.getLastName()!=null){
            existingEmployeeRecord.get().setLastName(employeeRecordToUpdate.getLastName());
        }
        Employee newEmployee = employeeRepository.save(existingEmployeeRecord.get());
        return newEmployee;
    }

    public Employee updateUsingMapper(Long employeeId,Employee employeeRecordToUpdate){

        Employee existingEmployee = employeeRepository.findById(employeeId).orElseThrow(() -> new EntityNotFoundException("Employee not found"));
        employeeRecordToUpdate.setEmployeeId(employeeId);//update the primary key
        employeeMapper.updateEmployeeRecord(employeeRecordToUpdate,existingEmployee);
        Employee updatedEmployee = employeeRepository.save(existingEmployee);
        return updatedEmployee;
    }
}
