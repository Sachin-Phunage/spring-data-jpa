package com.home.employees;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import org.hibernate.annotations.DynamicUpdate;

@Entity
@Table (name="Employees")
@DynamicUpdate // Generates SQL statements containing only modified columns
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long EmployeeId;
    private String FirstName;
    private String LastName;

    protected Employee(){

    }

    @JsonCreator
    public Employee(

            @JsonProperty("FirstName") String firstName,
            @JsonProperty("LastName") String lastName) {

        FirstName = firstName;
        LastName = lastName;
    }

    public long getEmployeeId() {
        return EmployeeId;
    }

    public String getFirstName() {
        return FirstName;
    }

    public String getLastName() {
        return LastName;
    }

    public void setEmployeeId(long employeeId) {
        EmployeeId = employeeId;
    }

    public void setFirstName(String firstName) {
        FirstName = firstName;
    }

    public void setLastName(String lastName) {
        LastName = lastName;
    }
}
