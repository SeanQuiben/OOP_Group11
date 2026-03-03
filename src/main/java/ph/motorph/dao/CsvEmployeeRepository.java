/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ph.motorph.dao;

import ph.motorph.model.employee.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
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
        
        // 1. Tell Java how to read MM/DD/YYYY dates
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // skip header
            
            while ((line = reader.readLine()) != null) {
                try {
                    // 2. Advanced Split: Splits by comma, but IGNORES commas inside quotes!
                    String[] fields = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
                    
                    if (fields.length < 19) {
                        System.err.println("Skipping row (Not enough columns): " + line);
                        continue; 
                    }

                    // 3. Clean up the fields (remove the extra spaces and surrounding quotes)
                    for (int i = 0; i < fields.length; i++) {
                        fields[i] = fields[i].trim().replaceAll("^\"|\"$", "");
                    }

                    int employeeNumber = Integer.parseInt(fields[0]);
                    String lastName = fields[1];
                    String firstName = fields[2];
                    
                    // Parse the date using our custom formatter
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
                    System.err.println("Error parsing row: " + line);
                    System.err.println("Reason: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read employees CSV", e);
        }
    }

    private double parseDouble(String text) {
        try {
            // Removes commas and quotes before parsing to double
            return Double.parseDouble(text.replace(",", "").replace("\"", "").trim());
        } catch (NumberFormatException e) {
            return 0.0;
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
        // If you need writeAllToCsv(), you can add it here later!
    }

    @Override
    public void deleteById(int employeeNumber) {
        employeeMap.remove(employeeNumber);
    }
}
