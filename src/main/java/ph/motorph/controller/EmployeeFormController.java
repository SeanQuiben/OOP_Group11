/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ph.motorph.controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.format.DateTimeFormatter;
import ph.motorph.model.employee.Employee;
import ph.motorph.service.EmployeeDirectory;
import ph.motorph.ui.EmployeeForm;

public class EmployeeFormController {

    private final EmployeeForm view;
    private final EmployeeDirectory service;
    private final int currentEmployeeId; // -1 for Add, >0 for Edit/View
    private final Runnable onSaveCallback; // Triggers UI refresh on the parent list

    // Constructor handles the setup based on the "mode"
    public EmployeeFormController(EmployeeDirectory service, int employeeId, String mode, Runnable onSaveCallback) {
        this.service = service;
        this.view = new EmployeeForm();
        this.currentEmployeeId = employeeId;
        this.onSaveCallback = onSaveCallback;

        setupView(mode);
        attachListeners();
        
        view.setVisible(true);
    }

    private void setupView(String mode) {
        view.setAvailablePositions(service.getAvailablePositions());
        view.setAvailableSupervisors(service.getAvailableSupervisors());
        view.setAvailableStatuses(new String[]{"Regular", "Probationary"});

        if ("ADD".equals(mode)) {
            view.setTitle("Add New Employee");
            view.setFormMode("ADD");
        } else {
            Employee emp = service.getEmployee(currentEmployeeId);
            if (emp != null) {
                populateView(emp);
                view.setTitle(mode.equals("VIEW") ? "View Employee" : "Edit Employee");
                view.setFormMode(mode);
            }
        }
    }

    private void populateView(Employee emp) {
        java.time.format.DateTimeFormatter dateFormatter = java.time.format.DateTimeFormatter.ofPattern("MM/dd/yyyy");
        java.text.DecimalFormat df = new java.text.DecimalFormat("#.##");

        // Basic Info
        view.setFirstName(emp.getFirstName());
        view.setLastName(emp.getLastName());
        view.setBirthday(emp.getDetails().getBirthday().format(dateFormatter));
        
        // Contact & Government Details
        view.setAddress(emp.getDetails().getAddress());
        view.setPhoneNumber(emp.getDetails().getPhone());
        view.setSss(emp.getDetails().getSss());
        view.setPhilHealth(emp.getDetails().getPhilHealth());
        view.setTin(emp.getDetails().getTin());
        view.setPagibig(emp.getDetails().getPagIbig());
        
        // Compensation Details
        view.setBasicSalary(df.format(emp.getCompensation().getBasicSalary()));
        view.setRiceSubsidy(df.format(emp.getCompensation().getRiceSubsidy()));
        view.setPhoneAllowance(df.format(emp.getCompensation().getPhoneAllowance()));
        view.setClothingAllowance(df.format(emp.getCompensation().getClothingAllowance()));
        view.setGrossSemiMonthly(df.format(emp.getCompensation().getSemiMonthlyGross()));
        view.setHourlyRate(df.format(emp.getCompensation().getHourlyRate()));

        // Employment Details (Combo Boxes)
        view.setStatus(emp.getPosition().getEmploymentStatus());
        view.setPosition(emp.getPosition().getTitle());
        
        String supervisorToSelect = emp.getPosition().getImmediateSupervisor();
        if (supervisorToSelect == null || supervisorToSelect.equals("N/A") || supervisorToSelect.isEmpty()) {
            view.setSupervisor("None");
        } else {
            view.setSupervisor(supervisorToSelect);
        }
    }

    private void attachListeners() {
        view.addSaveListener(new SaveAction());
        view.addCancelListener(e -> view.dispose());
    }

    // Inner class to handle the save button click
    // Inner class to handle the save button click
    class SaveAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                // Controller harvests data from View and passes to Service IN THE EXACT ORDER
                service.saveOrUpdateEmployee(
                    currentEmployeeId,
                    view.getLastName(),
                    view.getFirstName(),
                    view.getBirthday(),
                    view.getAddress(),
                    view.getPhoneNumber(),
                    view.getSss(),
                    view.getPhilHealth(),
                    view.getTin(),
                    view.getPagibig(),          
                    view.getStatus(),
                    view.getPosition(),
                    view.getSupervisor(),
                    view.getBasicSalary(),
                    view.getRiceSubsidy(),
                    view.getPhoneAllowance(),   
                    view.getClothingAllowance(),
                    view.getGrossSemiMonthly(),
                    view.getHourlyRate()
                );
                
                view.displaySuccessMessage("Employee saved successfully!");
                view.dispose(); // Close form
                
                // Refresh the parent table if a callback was provided
                if (onSaveCallback != null) {
                    onSaveCallback.run();
                }

            } catch (Exception ex) {
                view.displayErrorMessage("Failed to save: " + ex.getMessage());
            }
        }
    }
}
