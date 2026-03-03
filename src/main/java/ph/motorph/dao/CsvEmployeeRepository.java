/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ph.motorph.dao;

import ph.motorph.model.employee.*;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class CsvEmployeeRepository implements EmployeeRepository {

    private final String filePath;
    private final Map<Integer, Employee> employeeMap = new HashMap<>();

    public CsvEmployeeRepository(String filePath) {
        this.filePath = filePath;
        loadFromCsv();
    }

    private void loadFromCsv() {
        employeeMap.clear();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // skip header
            
            while ((line = reader.readLine()) != null) {
                // BUG FIX 1: Ignore completely blank lines at the bottom of the file
                if (line.trim().isEmpty()) {
                    continue; 
                }

                try {
                    String[] fields = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
                    
                    // BUG FIX 2: This prevents the "Index 18 out of bounds" error!
                    if (fields.length < 19) {
                        System.err.println("Skipped a bad/incomplete row: " + line);
                        continue; 
                    }

                    for (int i = 0; i < fields.length; i++) {
                        fields[i] = fields[i].trim().replaceAll("^\"|\"$", "");
                    }

                    int employeeNumber = Integer.parseInt(fields[0]);
                    String lastName = fields[1];
                    String firstName = fields[2];
                    LocalDate birthday = LocalDate.parse(fields[3], dateFormatter); 
                    String address = fields[4];
                    String phone = fields[5];
                    String sss = fields[6];
                    String philHealth = fields[7];
                    String tin = fields[8];
                    String pagIbig = fields[9];
                    String status = fields[10];
                    String positionTitle = fields[11];
                    String supervisorRaw = fields[12];
                    String supervisor = supervisorRaw.isEmpty() ? "None" : supervisorRaw;

                    double basicSalary = parseDouble(fields[13]);
                    double riceSubsidy = parseDouble(fields[14]);
                    double phoneAllowance = parseDouble(fields[15]);
                    double clothingAllowance = parseDouble(fields[16]);
                    double semiGross = parseDouble(fields[17]);
                    double hourlyRate = parseDouble(fields[18]);

                    EmployeeDetails details = new EmployeeDetails(
                            birthday, address, phone, sss, tin, philHealth, pagIbig
                    );
                    Position position = new Position(positionTitle, status, supervisor);
                    Compensation comp = new Compensation(
                            basicSalary, hourlyRate, riceSubsidy, phoneAllowance, clothingAllowance, semiGross
                    );

                    Employee employee;
                    if ("Regular".equalsIgnoreCase(status)) {
                        employee = new RegularEmployee(employeeNumber, firstName, lastName, details, position, comp);
                    } else {
                        employee = new ProbationaryEmployee(employeeNumber, firstName, lastName, details, position, comp);
                    }

                    employeeMap.put(employeeNumber, employee);
                    
                } catch (Exception e) {
                    System.err.println("Failed to parse row: " + line);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read employees CSV", e);
        }
    }

    private double parseDouble(String text) {
        if (text == null || text.trim().isEmpty()) return 0.0;
        try {
            return Double.parseDouble(text.replace(",", "").replace("\"", "").trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
    
    public void writeAllToCsv() {
        try (java.io.BufferedWriter writer = new java.io.BufferedWriter(new java.io.FileWriter(filePath))) {
            // Write the header
            writer.write("Employee #,Last Name,First Name,Birthday,Address,Phone Number,SSS #,Philhealth #,TIN #,Pag-ibig #,Status,Position,Immediate Supervisor,Basic Salary,Rice Subsidy,Phone Allowance,Clothing Allowance,Gross Semi-monthly Rate,Hourly Rate");
            writer.newLine();

            java.time.format.DateTimeFormatter dateFormatter = java.time.format.DateTimeFormatter.ofPattern("MM/dd/yyyy");
            
            // Get all employees and sort them by ID to keep the file neat
            List<Employee> employees = findAll();
            employees.sort(Comparator.comparingInt(Employee::getEmployeeNumber));

            for (Employee e : employees) {
                EmployeeDetails d = e.getDetails();
                Position p = e.getPosition();
                Compensation c = e.getCompensation();

                // Build the row, wrapping Address and Financials in quotes to protect commas
                String line = String.format("%d,%s,%s,%s,\"%s\",%s,%s,%s,%s,%s,%s,%s,%s,\"%,.2f\",\"%,.2f\",\"%,.2f\",\"%,.2f\",\"%,.2f\",%.2f",
                    e.getEmployeeNumber(),
                    e.getLastName(),
                    e.getFirstName(),
                    d.getBirthday().format(dateFormatter),
                    d.getAddress(),
                    d.getPhone(),
                    d.getSss(),
                    d.getPhilHealth(),
                    d.getTin(),
                    d.getPagIbig(),
                    p.getEmploymentStatus(),
                    p.getTitle(),
                    p.getImmediateSupervisor(),
                    c.getBasicSalary(),
                    c.getRiceSubsidy(),
                    c.getPhoneAllowance(),
                    c.getClothingAllowance(),
                    c.getSemiMonthlyGross(),
                    c.getHourlyRate()
                );
                // Remove .00 for clean formatting like the original file
                line = line.replace(".00\"", "\"").replace(".00,", ",");
                
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Database Error: Failed to write to CSV. " + e.getMessage());
        }
    }

    @Override
    public Optional<Employee> findById(int employeeNumber) {
        return Optional.ofNullable(employeeMap.get(employeeNumber));
    }

    @Override
    public List<Employee> findAll() {
        return new ArrayList<>(employeeMap.values());
    }

    @Override
    public void save(Employee employee) {
        employeeMap.put(employee.getEmployeeNumber(), employee);
       
    }

    @Override
    public void deleteById(int employeeNumber) {
        employeeMap.remove(employeeNumber);
        
    }
}