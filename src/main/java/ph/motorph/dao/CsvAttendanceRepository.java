/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ph.motorph.dao;

import ph.motorph.model.payroll.AttendanceRecord;

import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class CsvAttendanceRepository {
    
    private final String filePath;
    private final List<AttendanceRecord> attendanceList;

    public CsvAttendanceRepository(String filePath) {
        this.filePath = filePath;
        this.attendanceList = new ArrayList<>();
        loadRecords();
    }
    
    // 1. Read the CSV and convert rows to objects
    private void loadRecords() {
        // Pattern matches: "06/03/2024 8:59:00 AM"
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M/d/yyyy h:mm:ss a");

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            
            // Skip the header row ("Employee #,Last Name,First Name,Date,Log In,Log Out")
            br.readLine(); 

            while ((line = br.readLine()) != null) {
                // Split by comma
                String[] values = line.split(",");
                
                // Ensure the row has enough columns to prevent crashes
                if (values.length < 6) continue;

                try {
                    int employeeId = Integer.parseInt(values[0].trim());
                    String dateStr = values[3].trim();
                    String logInStr = values[4].trim();
                    String logOutStr = values[5].trim();

                    // Combine Date and Time strings before parsing into LocalDateTime
                    String timeInString = dateStr + " " + logInStr;
                    String timeOutString = dateStr + " " + logOutStr;

                    LocalDateTime timeIn = LocalDateTime.parse(timeInString, formatter);
                    LocalDateTime timeOut = LocalDateTime.parse(timeOutString, formatter);

                    // Use your AttendanceRecord constructor
                    AttendanceRecord record = new AttendanceRecord(employeeId, timeIn, timeOut);
                    attendanceList.add(record);
                    
                } catch (Exception e) {
                    System.err.println("Warning: Could not parse row: " + line);
                }
            }
        } catch (Exception e) {
            System.err.println("Error reading attendance file: " + e.getMessage());
        }
    }

    // 2. Helper Method: Get all records for an employee within a specific Pay Period
    public List<AttendanceRecord> getRecordsByEmployeeAndDateRange(int employeeId, LocalDate from, LocalDate to) {
        List<AttendanceRecord> result = new ArrayList<>();
        
        for (AttendanceRecord record : attendanceList) {
            if (record.getEmployeeId() == employeeId) {
                LocalDate recordDate = record.getTimeIn().toLocalDate();
                
                // Check if the record's date falls on or between 'from' and 'to'
                if ((recordDate.isEqual(from) || recordDate.isAfter(from)) && 
                    (recordDate.isEqual(to) || recordDate.isBefore(to))) {
                    result.add(record);
                }
            }
        }
        return result;
    }

    // 3. Main Business Value: Calculate the exact total hours worked for the PayrollService
    public double calculateTotalHoursWorked(int employeeId, LocalDate from, LocalDate to) {
        List<AttendanceRecord> empRecords = getRecordsByEmployeeAndDateRange(employeeId, from, to);
        double totalHours = 0;
        
        for (AttendanceRecord rec : empRecords) {
            // Uses the getHoursWorked() method you built into the model!
            totalHours += rec.getHoursWorked(); 
        }
        
        return totalHours;
    }
}
