/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ph.motorph.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import ph.motorph.dao.EmployeeRepository;
import ph.motorph.model.employee.*;

public class EmployeeDirectory {

    private final EmployeeRepository repository;

    public EmployeeDirectory(EmployeeRepository repository) {
        this.repository = repository;
    }

    // Business Logic: Creating a new or updating an existing employee
    public void saveOrUpdateEmployee(
            int empId, String lastName, String firstName, String birthdayStr, 
            String address, String phone, String sss, String philHealth, String tin, String pagIbig, 
            String status, String positionTitle, String supervisor, 
            String basicSalaryStr, String riceStr, String phoneAllowStr, 
            String clothingStr, String grossStr, String hourlyStr) throws Exception {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        LocalDate birthday = LocalDate.parse(birthdayStr, formatter);

        double basicSalary = Double.parseDouble(basicSalaryStr.replace(",", ""));
        double riceSubsidy = Double.parseDouble(riceStr.replace(",", ""));
        double phoneAllowance = Double.parseDouble(phoneAllowStr.replace(",", ""));
        double clothingAllowance = Double.parseDouble(clothingStr.replace(",", ""));
        double semiGross = Double.parseDouble(grossStr.replace(",", ""));
        double hourlyRate = Double.parseDouble(hourlyStr.replace(",", ""));

        if (empId == -1) {
            int maxId = 0;
            for (Employee e : getAllEmployees()) {
                if (e.getEmployeeNumber() > maxId) maxId = e.getEmployeeNumber();
            }
            empId = maxId + 1; // Auto-increment ID
        }

        EmployeeDetails details = new EmployeeDetails(birthday, address, phone, sss, tin, philHealth, pagIbig);
        Position position = new Position(positionTitle, status, supervisor);
        Compensation comp = new Compensation(basicSalary, hourlyRate, riceSubsidy, phoneAllowance, clothingAllowance, semiGross);

        Employee employee;
        if ("Regular".equalsIgnoreCase(status)) {
            employee = new RegularEmployee(empId, firstName, lastName, details, position, comp);
        } else {
            employee = new ProbationaryEmployee(empId, firstName, lastName, details, position, comp);
        }

        repository.save(employee);
    }

    public Employee getEmployee(int employeeNumber) {
        return repository.findById(employeeNumber).orElse(null);
    }

    public List<Employee> getAllEmployees() {
        return repository.findAll();
    }

    public void deleteEmployee(int employeeNumber) {
        repository.deleteById(employeeNumber);
    }
    
    public String[] getAvailablePositions() {
        java.util.Set<String> positions = new java.util.TreeSet<>();
        for (Employee e : getAllEmployees()) {
            positions.add(e.getPosition().getTitle());
        }
        return positions.toArray(new String[0]);
    }

    public String[] getAvailableSupervisors() {
        java.util.Set<String> supervisors = new java.util.TreeSet<>();
        supervisors.add("None");
        for (Employee e : getAllEmployees()) {
            supervisors.add(e.getLastName() + ", " + e.getFirstName());
        }
        return supervisors.toArray(new String[0]);
    }
}
