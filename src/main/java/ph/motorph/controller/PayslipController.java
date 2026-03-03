/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ph.motorph.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import ph.motorph.dao.CsvAttendanceRepository;
import ph.motorph.model.payroll.Payslip;
import ph.motorph.service.EmployeeDirectory;
import ph.motorph.service.PayrollService;

public class PayslipController {

    private final EmployeeDirectory employeeDirectory;
    private final CsvAttendanceRepository attendanceRepo;
    private final PayrollService payrollService;
    
    // We pass in an interface or the specific Panel that displays the payslip
    private final PayslipPanel view; 

    public PayslipController(EmployeeDirectory employeeDirectory, 
                             CsvAttendanceRepository attendanceRepo, 
                             PayrollService payrollService, 
                             PayslipPanel view) {
        this.employeeDirectory = employeeDirectory;
        this.attendanceRepo = attendanceRepo;
        this.payrollService = payrollService;
        this.view = view;
    }

    /**
     *  The method that UI will call when a user clicks a Pay Period.
     */
    public void generateAndDisplayPayslip(int employeeId, LocalDate fromDate, LocalDate toDate) {
        try {
            // 1. Ask the Attendance DAO for exactly how many hours this employee worked in this date range
            double hoursWorked = attendanceRepo.calculateTotalHoursWorked(employeeId, fromDate, toDate);

            // 2. Pass the hours to your existing PayrollService to do all the tax/deduction math
            Payslip payslip = payrollService.generatePayslip(employeeId, fromDate, toDate, hoursWorked);

            // 3. Hand the results over to the View (UI) to display
            updateViewWithPayslip(payslip);

        } catch (IllegalArgumentException e) {
            view.displayError("Error generating payslip: " + e.getMessage());
        }
    }

    private void updateViewWithPayslip(Payslip payslip) {
        java.text.DecimalFormat df = new java.text.DecimalFormat("#,##0.00");
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy");

        String periodString = payslip.getStartDate().format(dateFormatter) + " - " + payslip.getEndDate().format(dateFormatter);

        // Tell the "dumb" view what to put in its labels
        view.setEmployeeName(payslip.getEmployee().getFullName());
        view.setEmployeeId(String.valueOf(payslip.getEmployee().getEmployeeNumber()));
        view.setPayPeriod(periodString);
        
        view.setGrossPay(df.format(payslip.getGrossPay()));
        view.setSssDeduction(df.format(payslip.getSssDeduction()));
        view.setPhilhealthDeduction(df.format(payslip.getPhilhealthDeduction()));
        view.setPagibigDeduction(df.format(payslip.getPagibigDeduction()));
        view.setTaxDeduction(df.format(payslip.getWithholdingTax()));
        
        view.setNetPay(df.format(payslip.getNetPay()));
    }
}

