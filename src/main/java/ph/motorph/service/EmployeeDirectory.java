/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ph.motorph.service;

import java.util.List;
import java.util.Optional;
import ph.motorph.dao.EmployeeRepository;
import ph.motorph.model.employee.Employee;

public class EmployeeDirectory {
    
    // -------------------------------------------------------------
    // UI HELPER METHODS (Keeps the UI Dumb)
    // -------------------------------------------------------------

    public String[] getAvailablePositions() {
        java.util.Set<String> positions = new java.util.TreeSet<>();
        for (ph.motorph.model.employee.Employee e : getAllEmployees()) {
            positions.add(e.getPosition().getTitle());
        }
        return positions.toArray(new String[0]);
    }

    public String[] getAvailableSupervisors() {
        java.util.Set<String> supervisors = new java.util.TreeSet<>();
        supervisors.add("None");
        for (ph.motorph.model.employee.Employee e : getAllEmployees()) {
            supervisors.add(e.getLastName() + ", " + e.getFirstName());
        }
        return supervisors.toArray(new String[0]);
    }

    // -------------------------------------------------------------
    // BUSINESS LOGIC: SAVE / UPDATE EMPLOYEE
    // -------------------------------------------------------------
    public void saveOrUpdateEmployee(
            int empId, String lastName, String firstName, String birthdayStr, 
            String address, String phone, String sss, String philHealth, String tin, String pagIbig, 
            String status, String positionTitle, String supervisor, 
            String basicSalaryStr, String riceStr, String phoneAllowStr, 
            String clothingStr, String grossStr, String hourlyStr) throws Exception {

        // 1. Data Parsing & Validation (Service layer handles the math/formatting)
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("MM/dd/yyyy");
        java.time.LocalDate birthday = java.time.LocalDate.parse(birthdayStr, formatter);

        double basicSalary = Double.parseDouble(basicSalaryStr.replace(",", ""));
        double riceSubsidy = Double.parseDouble(riceStr.replace(",", ""));
        double phoneAllowance = Double.parseDouble(phoneAllowStr.replace(",", ""));
        double clothingAllowance = Double.parseDouble(clothingStr.replace(",", ""));
        double semiGross = Double.parseDouble(grossStr.replace(",", ""));
        double hourlyRate = Double.parseDouble(hourlyStr.replace(",", ""));

        // 2. Generate an ID if this is a NEW employee (-1)
        if (empId == -1) {
            int maxId = 0;
            for (ph.motorph.model.employee.Employee e : getAllEmployees()) {
                if (e.getEmployeeNumber() > maxId) maxId = e.getEmployeeNumber();
            }
            empId = maxId + 1; // Auto-increment ID
        }

        // 3. Object Creation
        ph.motorph.model.employee.EmployeeDetails details = new ph.motorph.model.employee.EmployeeDetails(
                birthday, address, phone, sss, tin, philHealth, pagIbig);
        ph.motorph.model.employee.Position position = new ph.motorph.model.employee.Position(
                positionTitle, status, supervisor);
        ph.motorph.model.employee.Compensation comp = new ph.motorph.model.employee.Compensation(
                basicSalary, hourlyRate, riceSubsidy, phoneAllowance, clothingAllowance, semiGross);

        ph.motorph.model.employee.Employee employee;
        if ("Regular".equalsIgnoreCase(status)) {
            employee = new ph.motorph.model.employee.RegularEmployee(empId, firstName, lastName, details, position, comp);
        } else {
            employee = new ph.motorph.model.employee.ProbationaryEmployee(empId, firstName, lastName, details, position, comp);
        }

        // 4. Delegate to DAO (which will auto-save to CSV)
        repository.save(employee);
    }

    private final EmployeeRepository repository;

    public EmployeeDirectory(EmployeeRepository repository) {
        this.repository = repository;
    }

    public Optional<Employee> findEmployee(int employeeNumber) {
        return repository.findById(employeeNumber);
    }

    public Employee getEmployee(int employeeNumber) {
        return repository.findById(employeeNumber).orElse(null);
    }

    public List<Employee> getAllEmployees() {
        return repository.findAll();
    }

    public void saveEmployee(Employee employee) {
        repository.save(employee);
    }

    public void deleteEmployee(int employeeNumber) {
        repository.deleteById(employeeNumber);
    }
    
}
