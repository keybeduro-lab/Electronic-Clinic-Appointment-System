/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package DoctorManagement;

import Admins.DoctorPanel;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.*;

/**
 *
 * @author USER
 */
public class CheckUp extends javax.swing.JFrame {
    private String loggedInDoctor;
    
    
    private ButtonGroup radioButtonGroup;
    /**
     * Creates new form CheckUp
     */
    public CheckUp(String loggedInDoctor) {
        initComponents();
        ImageIcon ic = new ImageIcon(getClass().getResource("/Images/clinic2.png"));
        this.setIconImage(ic.getImage());
        
        this.loggedInDoctor = loggedInDoctor;
        loadDisease();
        loadSymptoms();
        loadMedicine();
        loadLabTests();
        
        radioButtonGroup = new javax.swing.ButtonGroup();

        radioButtonGroup.add(morningRadioBtn);
        radioButtonGroup.add(morningEveningRadioBtn);
        radioButtonGroup.add(mordAftEveRadioBtn);
        radioButtonGroup.add(onceADayRadioButton);
        radioButtonGroup.add(beforeMealRadioButton);
        
        morningRadioBtn.setActionCommand("Morning");
        morningEveningRadioBtn.setActionCommand("Morning and Evening");
        mordAftEveRadioBtn.setActionCommand("Morning, Afternoon, Evening");
        onceADayRadioButton.setActionCommand("Once a Day");
        beforeMealRadioButton.setActionCommand("Before Meal");
        
        setCurrentDate();
        loadPatientsCbBox(false);
        
        
        
        
    }
    
    
    
    private Connection getConnection() throws java.sql.SQLException{
        String dbUrl = "jdbc:mysql://localhost:3306/clinic";
        String dbUser = "root";
        String dbPassword = "";
        
        try{
            
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
        }catch(ClassNotFoundException | java.sql.SQLException e){
            System.err.println("Error: " + e.getMessage());
            throw new java.sql.SQLException("Unable to connect to the database", e);
        }
    }
    
    private void loadDisease(){
        String[] diseases = {"Select a disease", "Hypertension", "Cold", "Chickenpox", "infection", "Anemia", "Kidney Disease", "Influenza", "Polio", "Gestational Diabetes", "Preeclamsia"};
        diseaseComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(diseases));
    }
    
    private void loadSymptoms(){
        String[] symptoms = {"Select a symptom", "High blood pressure", "Cough and headaches", "Skin rash", "Pain", "Fatigue", "Irregular urination", "Cough", "Fever", "Excessive urination", "Magnesium sulfate"};
        symptomsComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(symptoms));
    }
    
    private void loadMedicine(){
        String[] medicines = {"Select a medicine", "Losartan 50 mg", "Paracetamol 500 mg", "Amoxicillin 500 mg", "Cefuroxime 250 mg", "Folic Acid 5 mg", "Aspirin 81 mg", "Magnesium sulfate 10 g", "Ibuprofen 200 mg", "Metformin 500 mg", "Azithromycin 500 mg"};
        medicineComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(medicines));
    }
    
    private void loadLabTests() {
        String[] labTests = {
            "Select a laboratory test", 
            "Complete Blood Count (CBC)", 
            "Urinalysis", 
            "X-Ray (Chest)", 
            "X-Ray (Abdomen)", 
            "MRI Scan", 
            "CT Scan", 
            "Ultrasound", 
            "Liver Function Test", 
            "Kidney Function Test", 
            "Electrocardiogram (ECG)", 
            "Blood Glucose Test", 
            "Thyroid Function Test"
        };
        labComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(labTests));
    }
    
    private void updateCheckUp(String name, String date, String guardian, String disease, String prescription, String symptom, String laboratory, String dosage, String pulse, String bp, String temp, String remarks) {
        String queryCheckUp = "UPDATE check_up SET guardian = ?, disease = ?, prescription = ?, symptom = ?, laboratory = ?, dosage = ?, pulse = ?, bp = ?, temp = ?, remarks = ? WHERE name = ? AND date = ?";

        try (Connection con = getConnection(); PreparedStatement st = con.prepareStatement(queryCheckUp)) {
            st.setString(1, guardian);
            st.setString(2, disease);
            st.setString(3, prescription);
            st.setString(4, symptom);
            st.setString(5, laboratory);
            st.setString(6, dosage);
            st.setString(7, pulse);
            st.setString(8, bp);
            st.setString(9, temp);
            st.setString(10, remarks);
            st.setString(11, name);
            st.setString(12, date);

            int rowsUpdated = st.executeUpdate();

            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "Check-up record updated successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "No record found to update! Ensure the patient details are correct.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            System.err.println("Error: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Error updating Check-up record", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void setCurrentDate(){
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd"); 
        Date currentDate = new Date();
        checkUpDateField.setText(formatter.format(currentDate)); 
    }
    
    private void loadPatientsCbBox(boolean showMessage) {
        String queryLoadPatCb = "SELECT name, appointment_time FROM appointments WHERE TIMESTAMPDIFF(MINUTE, appointment_time, CURRENT_TIMESTAMP) BETWEEN 0 AND 30";

        try (Connection con = getConnection(); PreparedStatement st = con.prepareStatement(queryLoadPatCb)) {
            ResultSet rs = st.executeQuery();

            patientComboBox.removeAllItems();
            patientComboBox.addItem("Select a patient");

            boolean hasPatients = false;

            while (rs.next()) {
                hasPatients = true;
                patientComboBox.addItem(rs.getString("name"));
            }

            if (showMessage && !hasPatients) {
                JOptionPane.showMessageDialog(this, "No patients available for the current time range.", "Info", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (SQLException ex) {
            System.err.println("Error: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Error loading patients: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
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

        buttonGroup1 = new javax.swing.ButtonGroup();
        buttonGroup2 = new javax.swing.ButtonGroup();
        buttonGroup3 = new javax.swing.ButtonGroup();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabelTitle = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        checkUpDateField = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        patientComboBox = new javax.swing.JComboBox<>();
        guardianField1 = new javax.swing.JTextField();
        jLabel29 = new javax.swing.JLabel();
        pulseField = new javax.swing.JTextField();
        jLabel30 = new javax.swing.JLabel();
        bpField = new javax.swing.JTextField();
        jLabel31 = new javax.swing.JLabel();
        tempField = new javax.swing.JTextField();
        jLabel24 = new javax.swing.JLabel();
        diseaseComboBox = new javax.swing.JComboBox<>();
        btnAddDisease = new javax.swing.JButton();
        btnRemoveDisease = new javax.swing.JButton();
        jScrollPane6 = new javax.swing.JScrollPane();
        diseaseTextArea = new javax.swing.JTextArea();
        jLabel25 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        medicineComboBox = new javax.swing.JComboBox<>();
        btnAddMedicine = new javax.swing.JButton();
        btnRemoveMedicine = new javax.swing.JButton();
        jScrollPane7 = new javax.swing.JScrollPane();
        medicineTextArea = new javax.swing.JTextArea();
        jPanel4 = new javax.swing.JPanel();
        morningRadioBtn = new javax.swing.JRadioButton();
        morningEveningRadioBtn = new javax.swing.JRadioButton();
        mordAftEveRadioBtn = new javax.swing.JRadioButton();
        onceADayRadioButton = new javax.swing.JRadioButton();
        beforeMealRadioButton = new javax.swing.JRadioButton();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        symptomsComboBox = new javax.swing.JComboBox<>();
        btnAddSymptoms = new javax.swing.JButton();
        btnRemoveSymptoms = new javax.swing.JButton();
        jScrollPane8 = new javax.swing.JScrollPane();
        symptomTextArea = new javax.swing.JTextArea();
        jLabel32 = new javax.swing.JLabel();
        jLabel33 = new javax.swing.JLabel();
        labComboBox = new javax.swing.JComboBox<>();
        btnAddLab = new javax.swing.JButton();
        btnRemoveLab = new javax.swing.JButton();
        jScrollPane9 = new javax.swing.JScrollPane();
        remarksTextArea = new javax.swing.JTextArea();
        jLabel34 = new javax.swing.JLabel();
        jScrollPane10 = new javax.swing.JScrollPane();
        labTextArea = new javax.swing.JTextArea();
        jPanel5 = new javax.swing.JPanel();
        btnSaveCheckUp = new javax.swing.JLabel();
        btnGoBack = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Clinic Appointment System - Check-Up (Doctor)");
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(245, 249, 252));

        jPanel2.setBackground(new java.awt.Color(0, 70, 118));
        jPanel2.setForeground(new java.awt.Color(102, 255, 153));

        jLabelTitle.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        jLabelTitle.setForeground(new java.awt.Color(255, 255, 255));
        jLabelTitle.setText("Check-Up");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabelTitle)
                .addGap(506, 506, 506))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabelTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 47, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel3.setBackground(new java.awt.Color(0, 70, 118));

        checkUpDateField.setEditable(false);
        checkUpDateField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                checkUpDateFieldActionPerformed(evt);
            }
        });

        jLabel10.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("Date");

        jLabel11.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText("Select Patient");

        jLabel12.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 255, 255));
        jLabel12.setText("Father/Mother/Guardian");

        patientComboBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                patientComboBoxActionPerformed(evt);
            }
        });

        guardianField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                guardianField1ActionPerformed(evt);
            }
        });

        jLabel29.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        jLabel29.setForeground(new java.awt.Color(255, 255, 255));
        jLabel29.setText("Pulse");

        pulseField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pulseFieldActionPerformed(evt);
            }
        });

        jLabel30.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        jLabel30.setForeground(new java.awt.Color(255, 255, 255));
        jLabel30.setText("Blood Pressure");

        bpField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bpFieldActionPerformed(evt);
            }
        });

        jLabel31.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        jLabel31.setForeground(new java.awt.Color(255, 255, 255));
        jLabel31.setText("Temperature");

        tempField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tempFieldActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel12)
                            .addComponent(jLabel11)
                            .addComponent(jLabel10))
                        .addContainerGap(184, Short.MAX_VALUE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(checkUpDateField)
                            .addComponent(patientComboBox, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(guardianField1))
                        .addGap(27, 27, 27))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel31)
                            .addComponent(jLabel30)
                            .addComponent(jLabel29)
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(bpField, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 246, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(pulseField, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 246, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(tempField, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 246, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(checkUpDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel11)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(patientComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(guardianField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel29)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pulseField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel30)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(bpField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel31)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tempField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel24.setFont(new java.awt.Font("Segoe UI Semibold", 1, 14)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(0, 70, 118));
        jLabel24.setText("Details");

        diseaseComboBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                diseaseComboBoxActionPerformed(evt);
            }
        });

        btnAddDisease.setBackground(new java.awt.Color(0, 123, 138));
        btnAddDisease.setForeground(new java.awt.Color(255, 255, 255));
        btnAddDisease.setText("Add");
        btnAddDisease.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAddDisease.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddDiseaseActionPerformed(evt);
            }
        });

        btnRemoveDisease.setBackground(new java.awt.Color(0, 123, 138));
        btnRemoveDisease.setForeground(new java.awt.Color(255, 255, 255));
        btnRemoveDisease.setText("Remove");
        btnRemoveDisease.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnRemoveDisease.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRemoveDiseaseActionPerformed(evt);
            }
        });

        diseaseTextArea.setColumns(20);
        diseaseTextArea.setRows(5);
        jScrollPane6.setViewportView(diseaseTextArea);

        jLabel25.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(51, 51, 51));
        jLabel25.setText("Disease/s");

        jLabel26.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(51, 51, 51));
        jLabel26.setText("Precription/Medicine");

        btnAddMedicine.setBackground(new java.awt.Color(0, 123, 138));
        btnAddMedicine.setForeground(new java.awt.Color(255, 255, 255));
        btnAddMedicine.setText("Add");
        btnAddMedicine.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAddMedicine.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddMedicineActionPerformed(evt);
            }
        });

        btnRemoveMedicine.setBackground(new java.awt.Color(0, 123, 138));
        btnRemoveMedicine.setForeground(new java.awt.Color(255, 255, 255));
        btnRemoveMedicine.setText("Remove");
        btnRemoveMedicine.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnRemoveMedicine.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRemoveMedicineActionPerformed(evt);
            }
        });

        medicineTextArea.setColumns(20);
        medicineTextArea.setRows(5);
        jScrollPane7.setViewportView(medicineTextArea);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        morningRadioBtn.setText("Morning");
        morningRadioBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                morningRadioBtnActionPerformed(evt);
            }
        });

        morningEveningRadioBtn.setText("Morning + Evening");
        morningEveningRadioBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                morningEveningRadioBtnActionPerformed(evt);
            }
        });

        mordAftEveRadioBtn.setText("Morning + Afternoon + Evening");
        mordAftEveRadioBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mordAftEveRadioBtnActionPerformed(evt);
            }
        });

        onceADayRadioButton.setText("Once a day");
        onceADayRadioButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                onceADayRadioButtonActionPerformed(evt);
            }
        });

        beforeMealRadioButton.setText("Before Meal");
        beforeMealRadioButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                beforeMealRadioButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(morningRadioBtn)
                    .addComponent(morningEveningRadioBtn)
                    .addComponent(mordAftEveRadioBtn)
                    .addComponent(onceADayRadioButton)
                    .addComponent(beforeMealRadioButton))
                .addGap(0, 19, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(morningRadioBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(morningEveningRadioBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(mordAftEveRadioBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(onceADayRadioButton)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(beforeMealRadioButton)
                .addGap(0, 20, Short.MAX_VALUE))
        );

        jLabel27.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(51, 51, 51));
        jLabel27.setText("Dosage");

        jLabel28.setFont(new java.awt.Font("Segoe UI Semibold", 1, 14)); // NOI18N
        jLabel28.setForeground(new java.awt.Color(0, 70, 118));
        jLabel28.setText("Check-up");

        symptomsComboBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                symptomsComboBoxActionPerformed(evt);
            }
        });

        btnAddSymptoms.setBackground(new java.awt.Color(0, 123, 138));
        btnAddSymptoms.setForeground(new java.awt.Color(255, 255, 255));
        btnAddSymptoms.setText("Add");
        btnAddSymptoms.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAddSymptoms.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddSymptomsActionPerformed(evt);
            }
        });

        btnRemoveSymptoms.setBackground(new java.awt.Color(0, 123, 138));
        btnRemoveSymptoms.setForeground(new java.awt.Color(255, 255, 255));
        btnRemoveSymptoms.setText("Remove");
        btnRemoveSymptoms.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnRemoveSymptoms.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRemoveSymptomsActionPerformed(evt);
            }
        });

        symptomTextArea.setColumns(20);
        symptomTextArea.setRows(5);
        jScrollPane8.setViewportView(symptomTextArea);

        jLabel32.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        jLabel32.setForeground(new java.awt.Color(51, 51, 51));
        jLabel32.setText("Symptoms");

        jLabel33.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        jLabel33.setForeground(new java.awt.Color(51, 51, 51));
        jLabel33.setText("Scans/Laboratory/X-Ray");

        labComboBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                labComboBoxActionPerformed(evt);
            }
        });

        btnAddLab.setBackground(new java.awt.Color(0, 123, 138));
        btnAddLab.setForeground(new java.awt.Color(255, 255, 255));
        btnAddLab.setText("Add");
        btnAddLab.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAddLab.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddLabActionPerformed(evt);
            }
        });

        btnRemoveLab.setBackground(new java.awt.Color(0, 123, 138));
        btnRemoveLab.setForeground(new java.awt.Color(255, 255, 255));
        btnRemoveLab.setText("Remove");
        btnRemoveLab.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnRemoveLab.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRemoveLabActionPerformed(evt);
            }
        });

        remarksTextArea.setColumns(20);
        remarksTextArea.setRows(5);
        jScrollPane9.setViewportView(remarksTextArea);

        jLabel34.setFont(new java.awt.Font("Segoe UI Semibold", 0, 14)); // NOI18N
        jLabel34.setForeground(new java.awt.Color(51, 51, 51));
        jLabel34.setText("Remarks");

        labTextArea.setColumns(20);
        labTextArea.setRows(5);
        jScrollPane10.setViewportView(labTextArea);

        jPanel5.setBackground(new java.awt.Color(0, 123, 138));
        jPanel5.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btnSaveCheckUp.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnSaveCheckUp.setForeground(new java.awt.Color(255, 255, 255));
        btnSaveCheckUp.setText("Save");
        btnSaveCheckUp.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSaveCheckUp.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnSaveCheckUpMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(22, Short.MAX_VALUE)
                .addComponent(btnSaveCheckUp)
                .addGap(21, 21, 21))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnSaveCheckUp, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        btnGoBack.setBackground(new java.awt.Color(255, 0, 0));
        btnGoBack.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        btnGoBack.setForeground(new java.awt.Color(255, 255, 255));
        btnGoBack.setText("Go back");
        btnGoBack.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnGoBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGoBackActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel28)
                    .addComponent(jLabel24)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jScrollPane8, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 246, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(symptomsComboBox, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 246, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addGap(35, 35, 35)
                            .addComponent(btnAddSymptoms)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnRemoveSymptoms)
                            .addGap(31, 31, 31)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addComponent(jLabel25))
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addGap(31, 31, 31)
                            .addComponent(btnAddDisease)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnRemoveDisease)
                            .addGap(34, 34, 34))
                        .addComponent(jScrollPane6)
                        .addComponent(diseaseComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 246, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jLabel32)))
                .addGap(28, 28, 28)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                    .addComponent(btnAddLab)
                                    .addGap(36, 36, 36)
                                    .addComponent(btnRemoveLab)
                                    .addGap(35, 35, 35))
                                .addComponent(labComboBox, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 246, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addGap(18, 18, 18)
                                    .addComponent(jLabel33)))
                            .addComponent(jScrollPane10, javax.swing.GroupLayout.PREFERRED_SIZE, 246, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(47, 47, 47)
                                .addComponent(jLabel27))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(27, 27, 27)
                                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(19, 19, 19)
                                .addComponent(jLabel26))
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jScrollPane7, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 246, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(medicineComboBox, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 246, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(btnGoBack, javax.swing.GroupLayout.Alignment.TRAILING))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(38, 38, 38)
                                .addComponent(btnAddMedicine)
                                .addGap(42, 42, 42)
                                .addComponent(btnRemoveMedicine)))
                        .addGap(37, 37, 37)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel34)
                            .addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jPanel5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(30, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel24)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel27)
                                .addGap(8, 8, 8)
                                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel32)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(symptomsComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(btnAddSymptoms)
                                    .addComponent(btnRemoveSymptoms))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jScrollPane8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel33)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(labComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(btnAddLab)
                                    .addComponent(btnRemoveLab))
                                .addGap(12, 12, 12)
                                .addComponent(jScrollPane10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel28)
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel34)
                                .addGap(8, 8, 8)
                                .addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel26)
                                .addGap(8, 8, 8)
                                .addComponent(medicineComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(btnAddMedicine)
                                    .addComponent(btnRemoveMedicine))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel25)
                                .addGap(8, 8, 8)
                                .addComponent(diseaseComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(btnAddDisease)
                                    .addComponent(btnRemoveDisease))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(20, 20, 20)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnGoBack, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void checkUpDateFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_checkUpDateFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_checkUpDateFieldActionPerformed

    private void patientComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_patientComboBoxActionPerformed
        String selectedPatient = (String) patientComboBox.getSelectedItem();

    if (selectedPatient != null && !selectedPatient.equals("Select a patient")) {
        String query = "SELECT pulse, bp, temp FROM check_up WHERE name = ?";

        try (Connection con = getConnection(); PreparedStatement st = con.prepareStatement(query)) {
            st.setString(1, selectedPatient);

            ResultSet rs = st.executeQuery();

            if (rs.next()) {
                pulseField.setText(rs.getString("pulse"));
                bpField.setText(rs.getString("bp"));
                tempField.setText(rs.getString("temp"));
            } else {
                JOptionPane.showMessageDialog(this, "No initial check-up details found for the selected patient.", "Info", JOptionPane.INFORMATION_MESSAGE);

                pulseField.setText("");
                bpField.setText("");
                tempField.setText("");
            }
        } catch (SQLException ex) {
            System.err.println("Error: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Error loading patient details: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    } else {
        pulseField.setText("");
        bpField.setText("");
        tempField.setText("");
    }
    }//GEN-LAST:event_patientComboBoxActionPerformed

    private void guardianField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_guardianField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_guardianField1ActionPerformed

    private void btnAddDiseaseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddDiseaseActionPerformed
        String selectedDisease = (String) diseaseComboBox.getSelectedItem();
    
        if(selectedDisease != null && !selectedDisease.equals("Select a disease")){
            String currentText = diseaseTextArea.getText();

            
            if (!currentText.contains(selectedDisease)){
                if (!currentText.isEmpty()) {
                    diseaseTextArea.append("\n"); 
                }
                diseaseTextArea.append(selectedDisease); 
            } else{
                JOptionPane.showMessageDialog(this, "This disease is already added.", "Duplication found", javax.swing.JOptionPane.WARNING_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a valid disease.", "Invalid Selection", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnAddDiseaseActionPerformed

    private void btnRemoveDiseaseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRemoveDiseaseActionPerformed
        String selectedDisease = (String) diseaseComboBox.getSelectedItem();
    
        if (selectedDisease != null && !selectedDisease.equals("Select a disease")){
            String currentText = diseaseTextArea.getText();
            String[] lines = currentText.split("\n"); 
            StringBuilder updatedText = new StringBuilder();
            boolean isRemoved = false;

            for (String line : lines) {
                if(!line.equals(selectedDisease)){
                    if (updatedText.length() > 0){
                        updatedText.append("\n");
                    }
                    updatedText.append(line);
                } else {
                    isRemoved = true; 
                }
            }

            if(isRemoved){
                diseaseTextArea.setText(updatedText.toString());
            }else{
                JOptionPane.showMessageDialog(this, "Disease not found in the list.", "Not Found", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }else{
            JOptionPane.showMessageDialog(this, "Please select a valid disease.", "Invalid Selection", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnRemoveDiseaseActionPerformed

    private void btnAddMedicineActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddMedicineActionPerformed
        String selectedMedicine = (String) medicineComboBox.getSelectedItem();
    
        if (selectedMedicine != null && !selectedMedicine.equals("Select a medicine")){
            String currentText = medicineTextArea.getText();

            if (!currentText.contains(selectedMedicine)) {
                if (!currentText.isEmpty()) {
                    medicineTextArea.append("\n"); 
                }
                medicineTextArea.append(selectedMedicine); 
            }else{
                JOptionPane.showMessageDialog(this, "This medicine is already added.", "Duplication found", javax.swing.JOptionPane.WARNING_MESSAGE);
            }
        }else{
            JOptionPane.showMessageDialog(this, "Please select a valid medicine.", "Invalid Selection", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnAddMedicineActionPerformed

    private void btnRemoveMedicineActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRemoveMedicineActionPerformed
        String selectedMedicine = (String) medicineComboBox.getSelectedItem();
    
        if(selectedMedicine != null && !selectedMedicine.equals("Select a medicine")){
            String currentText = medicineTextArea.getText();
            String[] lines = currentText.split("\n"); 
            StringBuilder updatedText = new StringBuilder();
            boolean isRemoved = false;

            for(String line : lines){
                if (!line.equals(selectedMedicine)) {
                    if (updatedText.length() > 0) {
                        updatedText.append("\n");
                    }
                    updatedText.append(line);
                } else {
                    isRemoved = true; 
                }
            }

            if(isRemoved){
                medicineTextArea.setText(updatedText.toString());
            }else{
                JOptionPane.showMessageDialog(this, "Medicine not found in the list.", "Not Found", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }else{
            JOptionPane.showMessageDialog(this, "Please select a valid Medicine.", "Invalid Selection", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnRemoveMedicineActionPerformed

    private void morningRadioBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_morningRadioBtnActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_morningRadioBtnActionPerformed

    private void morningEveningRadioBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_morningEveningRadioBtnActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_morningEveningRadioBtnActionPerformed

    private void mordAftEveRadioBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mordAftEveRadioBtnActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_mordAftEveRadioBtnActionPerformed

    private void onceADayRadioButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_onceADayRadioButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_onceADayRadioButtonActionPerformed

    private void beforeMealRadioButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_beforeMealRadioButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_beforeMealRadioButtonActionPerformed

    private void pulseFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pulseFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_pulseFieldActionPerformed

    private void bpFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bpFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_bpFieldActionPerformed

    private void tempFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tempFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tempFieldActionPerformed

    private void btnAddSymptomsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddSymptomsActionPerformed
        String selectedSymptom = (String) symptomsComboBox.getSelectedItem();
    
        if(selectedSymptom != null && !selectedSymptom.equals("Select a symptom")){
            String currentText = symptomTextArea.getText();

            if(!currentText.contains(selectedSymptom)){
                if (!currentText.isEmpty()) {
                    symptomTextArea.append("\n"); 
                }
                symptomTextArea.append(selectedSymptom); 
            }else{
                JOptionPane.showMessageDialog(this, "This symptom is already added.", "Duplication found", javax.swing.JOptionPane.WARNING_MESSAGE);
            }
        }else{
            JOptionPane.showMessageDialog(this, "Please select a valid symptom.", "Invalid Selection", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnAddSymptomsActionPerformed

    private void btnRemoveSymptomsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRemoveSymptomsActionPerformed
        String selectedSymptom = (String) symptomsComboBox.getSelectedItem();
    
        if(selectedSymptom != null && !selectedSymptom.equals("Select a disease")){
            String currentText = symptomTextArea.getText();
            String[] lines = currentText.split("\n"); 
            
            StringBuilder updatedText = new StringBuilder();
            boolean isRemoved = false;

            for(String line : lines){
                if(!line.equals(selectedSymptom)){
                    if (updatedText.length() > 0){
                        updatedText.append("\n");
                    }
                    updatedText.append(line);
                }else{
                    isRemoved = true; 
                }
            }

            if(isRemoved){
                symptomTextArea.setText(updatedText.toString());
            }else{
                JOptionPane.showMessageDialog(this, "Symptom not found in the list.", "Not Found", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }else{
            JOptionPane.showMessageDialog(this, "Please select a valid symptom.", "Invalid Selection", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnRemoveSymptomsActionPerformed

    private void btnAddLabActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddLabActionPerformed
        String selectedLab = (String) labComboBox.getSelectedItem();
    
        if(selectedLab != null && !selectedLab.equals("Select a symptom")){
            String currentText = labTextArea.getText();

            if(!currentText.contains(selectedLab)){
                if (!currentText.isEmpty()) {
                    labTextArea.append("\n"); 
                }
                labTextArea.append(selectedLab); 
            }else{
                JOptionPane.showMessageDialog(this, "This Laboratory test is already added.", "Duplication found", javax.swing.JOptionPane.WARNING_MESSAGE);
            }
        }else{
            JOptionPane.showMessageDialog(this, "Please select a valid Laboratory test.", "Invalid Selection", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnAddLabActionPerformed

    private void btnRemoveLabActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRemoveLabActionPerformed
        String selectedLab = (String) labComboBox.getSelectedItem();
    
        if(selectedLab != null && !selectedLab.equals("Select a disease")){
            String currentText = labTextArea.getText();
            String[] lines = currentText.split("\n"); 
            StringBuilder updatedText = new StringBuilder();
            boolean isRemoved = false;

            for (String line : lines) {
                if (!line.equals(selectedLab)) {
                    if(updatedText.length() > 0){
                        updatedText.append("\n");
                    }
                    updatedText.append(line);
                }else{
                    isRemoved = true; 
                }
            }

            if(isRemoved){
                labTextArea.setText(updatedText.toString());
            }else{
                JOptionPane.showMessageDialog(this, "Laboratory test not found in the list.", "Not Found", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a valid Laboratory test.", "Invalid Selection", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnRemoveLabActionPerformed

    private void btnSaveCheckUpMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSaveCheckUpMouseClicked
        String name = (String) patientComboBox.getSelectedItem();
        String date = checkUpDateField.getText();
        String guardian = guardianField1.getText();
        String disease = diseaseTextArea.getText();
        String prescription = medicineTextArea.getText();
        String symptom = symptomTextArea.getText();
        String laboratory = labTextArea.getText();

        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to save " + name + " record?", "Saving Confirmation", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.NO_OPTION || choice == JOptionPane.CLOSED_OPTION) {
            return;
        }

        String dosage = null;
        if (radioButtonGroup.getSelection() != null) {
            dosage = radioButtonGroup.getSelection().getActionCommand(); 
        } else {
            JOptionPane.showMessageDialog(this, "Please select a dosage option!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return; 
        }

        String pulse = pulseField.getText();
        String bp = bpField.getText();
        String temp = tempField.getText();
        String remarks = remarksTextArea.getText();

        if (name == null || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a patient!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (date == null || date.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Date cannot be empty!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (name.equals("Select a patient")) {
            JOptionPane.showMessageDialog(this, "Invalid Patient! Patient cannot be empty.", "Patient Empty", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String checkQuery = "SELECT COUNT(*) FROM check_up WHERE name = ? AND date = ?";
        try (Connection con = getConnection(); PreparedStatement st = con.prepareStatement(checkQuery)) {
            st.setString(1, name);
            st.setString(2, date);

            ResultSet rs = st.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(this, "A record already exists for this patient on this date.", "Duplicate Record", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (SQLException ex) {
            System.err.println("Error: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Error checking existing records: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        updateCheckUp(name, date, guardian, disease, prescription, symptom, laboratory, dosage, pulse, bp, temp, remarks);

    }//GEN-LAST:event_btnSaveCheckUpMouseClicked

    private void btnGoBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGoBackActionPerformed
        DoctorPanel docPanel = new DoctorPanel(loggedInDoctor);
        docPanel.setVisible(true);
        dispose();
    }//GEN-LAST:event_btnGoBackActionPerformed

    private void diseaseComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_diseaseComboBoxActionPerformed
        
    }//GEN-LAST:event_diseaseComboBoxActionPerformed

    private void symptomsComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_symptomsComboBoxActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_symptomsComboBoxActionPerformed

    private void labComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_labComboBoxActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_labComboBoxActionPerformed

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
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(CheckUp.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(CheckUp.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(CheckUp.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(CheckUp.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        
        String loggedInDoctor = null; 
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new CheckUp(loggedInDoctor).setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JRadioButton beforeMealRadioButton;
    private javax.swing.JTextField bpField;
    private javax.swing.JButton btnAddDisease;
    private javax.swing.JButton btnAddLab;
    private javax.swing.JButton btnAddMedicine;
    private javax.swing.JButton btnAddSymptoms;
    private javax.swing.JButton btnGoBack;
    private javax.swing.JButton btnRemoveDisease;
    private javax.swing.JButton btnRemoveLab;
    private javax.swing.JButton btnRemoveMedicine;
    private javax.swing.JButton btnRemoveSymptoms;
    private javax.swing.JLabel btnSaveCheckUp;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.ButtonGroup buttonGroup2;
    private javax.swing.ButtonGroup buttonGroup3;
    private javax.swing.JTextField checkUpDateField;
    private javax.swing.JComboBox<String> diseaseComboBox;
    private javax.swing.JTextArea diseaseTextArea;
    private javax.swing.JTextField guardianField1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabelTitle;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane10;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JScrollPane jScrollPane8;
    private javax.swing.JScrollPane jScrollPane9;
    private javax.swing.JComboBox<String> labComboBox;
    private javax.swing.JTextArea labTextArea;
    private javax.swing.JComboBox<String> medicineComboBox;
    private javax.swing.JTextArea medicineTextArea;
    private javax.swing.JRadioButton mordAftEveRadioBtn;
    private javax.swing.JRadioButton morningEveningRadioBtn;
    private javax.swing.JRadioButton morningRadioBtn;
    private javax.swing.JRadioButton onceADayRadioButton;
    private javax.swing.JComboBox<String> patientComboBox;
    private javax.swing.JTextField pulseField;
    private javax.swing.JTextArea remarksTextArea;
    private javax.swing.JTextArea symptomTextArea;
    private javax.swing.JComboBox<String> symptomsComboBox;
    private javax.swing.JTextField tempField;
    // End of variables declaration//GEN-END:variables
}
