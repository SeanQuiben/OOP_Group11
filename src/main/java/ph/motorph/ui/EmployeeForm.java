/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package ph.motorph.ui;

public class EmployeeForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(EmployeeForm.class.getName());
    
    // Class Variables
    private ph.motorph.service.EmployeeDirectory directory;
    private int currentEmployeeId = -1; // -1 means we are Adding a new employee

    // ---------------------------------------------------------
    // CONSTRUCTOR 1: Use this for "ADD" Mode
    // ---------------------------------------------------------
    public EmployeeForm(ph.motorph.service.EmployeeDirectory directory) {
        this.directory = directory;
        initComponents();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE); 
        
        setupComboBoxes();
        clearDefaultText(); 
    }

    // ---------------------------------------------------------
    // CONSTRUCTOR 2: Use this for "VIEW" or "EDIT" Mode
    // ---------------------------------------------------------
    public EmployeeForm(ph.motorph.service.EmployeeDirectory directory, ph.motorph.model.employee.Employee emp, boolean isViewOnly) {
        this.directory = directory;
        this.currentEmployeeId = emp.getEmployeeNumber(); 
        initComponents();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        
        setupComboBoxes();
        populateData(emp);

        if (isViewOnly) {
            lockFieldsForViewOnly();
        }
    }

    // ---------------------------------------------------------
    // HELPER METHODS FOR SETUP
    // ---------------------------------------------------------
    private void setupComboBoxes() {
        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Regular", "Probationary"}));
        
        // The UI asks the Service for the dynamic arrays
        cmbPosition.setModel(new javax.swing.DefaultComboBoxModel<>(directory.getAvailablePositions()));
        cmbSupervisor.setModel(new javax.swing.DefaultComboBoxModel<>(directory.getAvailableSupervisors()));
    }

    private void clearDefaultText() {
        txtLastName.setText(""); txtFirstName.setText(""); txtBirthday.setText("");
        txtAddress.setText(""); txtPhoneNumber.setText(""); txtSss.setText("");
        txtPhilHealth.setText(""); txtTIN.setText(""); txtPAGIBIG.setText("");
        txtBasicSalary.setText(""); txtRiceSubsidy.setText(""); txtPhoneAllowance.setText("");
        txClothingAllowance.setText(""); txtGrossSemiMonthly.setText(""); txtHourlyRate.setText("");
    }

    private void populateData(ph.motorph.model.employee.Employee emp) {
        java.time.format.DateTimeFormatter dateFormatter = java.time.format.DateTimeFormatter.ofPattern("MM/dd/yyyy");

        txtLastName.setText(emp.getLastName());
        txtFirstName.setText(emp.getFirstName());
        txtBirthday.setText(emp.getDetails().getBirthday().format(dateFormatter));
        txtAddress.setText(emp.getDetails().getAddress());
        txtPhoneNumber.setText(emp.getDetails().getPhone());
        txtSss.setText(emp.getDetails().getSss());
        txtPhilHealth.setText(emp.getDetails().getPhilHealth());
        txtTIN.setText(emp.getDetails().getTin());
        txtPAGIBIG.setText(emp.getDetails().getPagIbig());
        
        java.text.DecimalFormat df = new java.text.DecimalFormat("#.##");
        txtBasicSalary.setText(df.format(emp.getCompensation().getBasicSalary()));
        txtRiceSubsidy.setText(df.format(emp.getCompensation().getRiceSubsidy()));
        txtPhoneAllowance.setText(df.format(emp.getCompensation().getPhoneAllowance()));
        txClothingAllowance.setText(df.format(emp.getCompensation().getClothingAllowance()));
        txtGrossSemiMonthly.setText(df.format(emp.getCompensation().getSemiMonthlyGross()));
        txtHourlyRate.setText(df.format(emp.getCompensation().getHourlyRate()));

        cmbStatus.setSelectedItem(emp.getPosition().getEmploymentStatus());
        cmbPosition.setSelectedItem(emp.getPosition().getTitle());
        
        String supervisorToSelect = emp.getPosition().getImmediateSupervisor();
        if (supervisorToSelect == null || supervisorToSelect.equals("N/A") || supervisorToSelect.equals("None")) {
            cmbSupervisor.setSelectedItem("None");
        } else {
            cmbSupervisor.setSelectedItem(supervisorToSelect);
        }
    }

    private void lockFieldsForViewOnly() {
        txtLastName.setEditable(false); txtFirstName.setEditable(false); txtBirthday.setEditable(false);
        txtAddress.setEditable(false); txtPhoneNumber.setEditable(false); txtSss.setEditable(false);
        txtPhilHealth.setEditable(false); txtTIN.setEditable(false); txtPAGIBIG.setEditable(false);
        txtBasicSalary.setEditable(false); txtRiceSubsidy.setEditable(false); txtPhoneAllowance.setEditable(false);
        txClothingAllowance.setEditable(false); txtGrossSemiMonthly.setEditable(false); txtHourlyRate.setEditable(false);
        
        cmbStatus.setEnabled(false); cmbPosition.setEnabled(false); cmbSupervisor.setEnabled(false);
        
        // Hide the save button if they are only viewing
        if (btnSave != null) {
            btnSave.setVisible(false);
        }
    }

    // ---------------------------------------------------------
    // ACTION METHODS
    // ---------------------------------------------------------
    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {                                        
        try {
            // The UI's ONLY job is to harvest the text from the screen and pass it to the Service
            directory.saveOrUpdateEmployee(
                currentEmployeeId,
                txtLastName.getText().trim(),
                txtFirstName.getText().trim(),
                txtBirthday.getText().trim(),
                txtAddress.getText().trim(),
                txtPhoneNumber.getText().trim(),
                txtSss.getText().trim(),
                txtPhilHealth.getText().trim(),
                txtTIN.getText().trim(),
                txtPAGIBIG.getText().trim(),
                cmbStatus.getSelectedItem().toString(),
                cmbPosition.getSelectedItem().toString(),
                cmbSupervisor.getSelectedItem().toString(),
                txtBasicSalary.getText().trim(),
                txtRiceSubsidy.getText().trim(),
                txtPhoneAllowance.getText().trim(),
                txClothingAllowance.getText().trim(), // Note: Kept your typo txClothingAllowance
                txtGrossSemiMonthly.getText().trim(),
                txtHourlyRate.getText().trim()
            );

            javax.swing.JOptionPane.showMessageDialog(this, "Employee saved successfully!", "Success", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            
            // If you have a reference back to EmployeeManagementUI, you'd refresh the table here.
            // For now, closing the form is standard.
            this.dispose(); 

        } catch (java.time.format.DateTimeParseException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Invalid Date Format. Please use MM/dd/yyyy", "Input Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Invalid Number Format. Please check salary and allowances. Do not include commas.", "Input Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "An error occurred: " + e.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblLastName = new javax.swing.JLabel();
        lblFirstName = new javax.swing.JLabel();
        lblBirthday = new javax.swing.JLabel();
        lblAddress = new javax.swing.JLabel();
        lblPhoneNumber = new javax.swing.JLabel();
        lblSss = new javax.swing.JLabel();
        lblPhilhealth = new javax.swing.JLabel();
        lblTIN = new javax.swing.JLabel();
        lblPAGIBIG = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>();
        lblPosition = new javax.swing.JLabel();
        cmbPosition = new javax.swing.JComboBox<>();
        lblSupervisor = new javax.swing.JLabel();
        cmbSupervisor = new javax.swing.JComboBox<>();
        lblBasicSalary = new javax.swing.JLabel();
        lblRiceSubsidy = new javax.swing.JLabel();
        lblPhoneAllowance = new javax.swing.JLabel();
        lblClothingAllowance = new javax.swing.JLabel();
        lblGrossSemiMonthly = new javax.swing.JLabel();
        lblHourlyRate = new javax.swing.JLabel();
        txtLastName = new javax.swing.JTextField();
        txtFirstName = new javax.swing.JTextField();
        txtBirthday = new javax.swing.JTextField();
        txtAddress = new javax.swing.JTextField();
        txtPhoneNumber = new javax.swing.JTextField();
        txtSss = new javax.swing.JTextField();
        txtPhilHealth = new javax.swing.JTextField();
        txtTIN = new javax.swing.JTextField();
        txtPAGIBIG = new javax.swing.JTextField();
        txtBasicSalary = new javax.swing.JTextField();
        txtRiceSubsidy = new javax.swing.JTextField();
        txtPhoneAllowance = new javax.swing.JTextField();
        txClothingAllowance = new javax.swing.JTextField();
        txtGrossSemiMonthly = new javax.swing.JTextField();
        txtHourlyRate = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblLastName.setText("Last Name");

        lblFirstName.setText("First Name");

        lblBirthday.setText("Birthday");

        lblAddress.setText("Address");

        lblPhoneNumber.setText("Phone Number");

        lblSss.setText("SSS #");

        lblPhilhealth.setText("Philhealth #");

        lblTIN.setText("TIN #");

        lblPAGIBIG.setText("Pag-ibig #");

        lblStatus.setText("Status");

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblPosition.setText("Position");

        cmbPosition.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblSupervisor.setText("Immediate Supervisor");

        cmbSupervisor.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblBasicSalary.setText("Basic Salary");

        lblRiceSubsidy.setText("Rice Subsidy");

        lblPhoneAllowance.setText("Phone Allowance");

        lblClothingAllowance.setText("Clothng Allowance");

        lblGrossSemiMonthly.setText("Gross-Semi Monthly");

        lblHourlyRate.setText("Hourly Rate");

        txtLastName.setText("jTextField1");

        txtFirstName.setText("jTextField2");

        txtBirthday.setText("jTextField3");

        txtAddress.setText("jTextField4");

        txtPhoneNumber.setText("jTextField5");

        txtSss.setText("jTextField6");

        txtPhilHealth.setText("jTextField7");

        txtTIN.setText("jTextField8");

        txtPAGIBIG.setText("jTextField9");

        txtBasicSalary.setText("jTextField10");

        txtRiceSubsidy.setText("jTextField11");

        txtPhoneAllowance.setText("jTextField12");

        txClothingAllowance.setText("jTextField13");

        txtGrossSemiMonthly.setText("jTextField14");

        txtHourlyRate.setText("jTextField15");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblPAGIBIG)
                        .addGap(45, 45, 45)
                        .addComponent(txtPAGIBIG, javax.swing.GroupLayout.DEFAULT_SIZE, 92, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblTIN)
                            .addGap(74, 74, 74)
                            .addComponent(txtTIN, javax.swing.GroupLayout.DEFAULT_SIZE, 92, Short.MAX_VALUE))
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblPhilhealth)
                            .addGap(37, 37, 37)
                            .addComponent(txtPhilHealth))
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblSss)
                            .addGap(69, 69, 69)
                            .addComponent(txtSss))
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblPhoneNumber)
                            .addGap(18, 18, 18)
                            .addComponent(txtPhoneNumber))
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblAddress)
                            .addGap(55, 55, 55)
                            .addComponent(txtAddress))
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblBirthday)
                            .addGap(55, 55, 55)
                            .addComponent(txtBirthday))
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblFirstName)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtFirstName, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                            .addComponent(lblLastName)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtLastName, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(91, 91, 91)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblHourlyRate)
                        .addGap(18, 18, 18)
                        .addComponent(txtHourlyRate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblGrossSemiMonthly)
                        .addGap(18, 18, 18)
                        .addComponent(txtGrossSemiMonthly, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblClothingAllowance)
                        .addGap(18, 18, 18)
                        .addComponent(txClothingAllowance, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblRiceSubsidy)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtRiceSubsidy, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblBasicSalary)
                        .addGap(18, 18, 18)
                        .addComponent(txtBasicSalary, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblSupervisor)
                        .addGap(18, 18, 18)
                        .addComponent(cmbSupervisor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblStatus)
                            .addComponent(lblPosition))
                        .addGap(38, 38, 38)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbPosition, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblPhoneAllowance)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtPhoneAllowance, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(141, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblLastName)
                    .addComponent(lblStatus)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtLastName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFirstName)
                    .addComponent(lblPosition)
                    .addComponent(cmbPosition, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtFirstName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBirthday)
                    .addComponent(lblSupervisor)
                    .addComponent(cmbSupervisor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtBirthday, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblAddress)
                    .addComponent(lblBasicSalary)
                    .addComponent(txtAddress, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtBasicSalary, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(9, 9, 9)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPhoneNumber)
                    .addComponent(lblRiceSubsidy)
                    .addComponent(txtPhoneNumber, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtRiceSubsidy, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSss)
                    .addComponent(lblPhoneAllowance)
                    .addComponent(txtSss, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtPhoneAllowance, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPhilhealth)
                    .addComponent(lblClothingAllowance)
                    .addComponent(txtPhilHealth, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txClothingAllowance, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTIN)
                    .addComponent(lblGrossSemiMonthly)
                    .addComponent(txtTIN, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtGrossSemiMonthly, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPAGIBIG)
                    .addComponent(lblHourlyRate)
                    .addComponent(txtPAGIBIG, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtHourlyRate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(85, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new EmployeeForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> cmbPosition;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JComboBox<String> cmbSupervisor;
    private javax.swing.JLabel lblAddress;
    private javax.swing.JLabel lblBasicSalary;
    private javax.swing.JLabel lblBirthday;
    private javax.swing.JLabel lblClothingAllowance;
    private javax.swing.JLabel lblFirstName;
    private javax.swing.JLabel lblGrossSemiMonthly;
    private javax.swing.JLabel lblHourlyRate;
    private javax.swing.JLabel lblLastName;
    private javax.swing.JLabel lblPAGIBIG;
    private javax.swing.JLabel lblPhilhealth;
    private javax.swing.JLabel lblPhoneAllowance;
    private javax.swing.JLabel lblPhoneNumber;
    private javax.swing.JLabel lblPosition;
    private javax.swing.JLabel lblRiceSubsidy;
    private javax.swing.JLabel lblSss;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSupervisor;
    private javax.swing.JLabel lblTIN;
    private javax.swing.JTextField txClothingAllowance;
    private javax.swing.JTextField txtAddress;
    private javax.swing.JTextField txtBasicSalary;
    private javax.swing.JTextField txtBirthday;
    private javax.swing.JTextField txtFirstName;
    private javax.swing.JTextField txtGrossSemiMonthly;
    private javax.swing.JTextField txtHourlyRate;
    private javax.swing.JTextField txtLastName;
    private javax.swing.JTextField txtPAGIBIG;
    private javax.swing.JTextField txtPhilHealth;
    private javax.swing.JTextField txtPhoneAllowance;
    private javax.swing.JTextField txtPhoneNumber;
    private javax.swing.JTextField txtRiceSubsidy;
    private javax.swing.JTextField txtSss;
    private javax.swing.JTextField txtTIN;
    // End of variables declaration//GEN-END:variables
}