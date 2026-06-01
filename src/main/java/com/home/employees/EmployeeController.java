package com.home.employees;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/employees")
public class EmployeeController {

    @Autowired
    EmployeeService employeeService;

    @GetMapping (produces = "application/json")
    public List<Employee> getAllEmployees(){
        return employeeService.findAllEmployees();
    }

    @GetMapping (value ="/{employeeId}" ,produces = "application/json")
    public Employee getEmployeeById(@PathVariable Long employeeId){
        return employeeService.findEmployeeById(employeeId);
    }

    @PostMapping(value="/createEmployee",
            consumes = "application/json",
            produces = "application/json")
    public Employee creteNewEmployee (@RequestBody Employee employee) {
        return employeeService.createNewEmployee(employee);

    }

    @PutMapping(value="/{employeeId}",
            consumes = "application/json",
            produces = "application/json")
    public Employee updateEmployee(@PathVariable Long employeeId,@RequestBody Employee employee){
        return employeeService.updateEmployee(employeeId,employee);
    }

    @DeleteMapping(value="/deleteEmployee/{employeeId}", produces = "application/json")
    public void deleteEmployee(@PathVariable Long employeeId){
        employeeService.deleteEmployee(employeeId);
    }
 ///  Update records using Mapper
    @PutMapping(value="/mapper/{employeeId}",
            consumes = "application/json",
            produces = "application/json")
    public Employee updateEmployeeUsingMapper(@PathVariable Long employeeId,@RequestBody Employee employee){
        return employeeService.updateUsingMapper(employeeId,employee);
    }

}
