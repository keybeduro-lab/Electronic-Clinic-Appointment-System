/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package AdminManagement;

import Admins.AdminPanel;
import Clinic.Clinic;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author USER
 */
public class ManagePatient extends javax.swing.JFrame {

    /**
     * Creates new form ManagePatient
     */
    public ManagePatient() {
        initComponents();
        loadPatientToTable();
        patientListTable.addMouseListener(new java.awt.event.MouseAdapter(){
           public void mouseClicked(java.awt.event.MouseEvent evt){
               int selectedRow = patientListTable.getSelectedRow();
               if(selectedRow != -1){
                   fillUpFieldsFromTable(selectedRow);
               }
           } 
        });
        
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
    
    private void loadPatientToTable(){
        String queryPat = "SELECT * FROM patients";

        try (Connection con = getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(queryPat)) {

            DefaultTableModel modelPat = (DefaultTableModel) patientListTable.getModel();
            modelPat.setRowCount(0);

            SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd"); 
            SimpleDateFormat inputFormat = new SimpleDateFormat("MM/dd/yyyy"); 

            while(rs.next()){
                
                Vector<Object> row = new Vector<>();

                row.add(rs.getString("name"));

                
                String dDate = rs.getString("birthday"); 
                
                try{
                    Date date = dbFormat.parse(dDate);
                    String displayDate = inputFormat.format(date); 
                    row.add(displayDate); 
                } catch (ParseException e) {
                    row.add(dDate);
                }

                row.add(rs.getString("gender"));
                row.add(rs.getString("age"));
                row.add(rs.getString("address"));
                row.add(rs.getString("email"));
                row.add(rs.getString("contactNo"));
                row.add(rs.getString("username"));
                row.add(rs.getString("password"));

                modelPat.addRow(row); 
            }

        }catch (java.sql.SQLException ex){
            System.err.println("Error loading patients: " + ex.getMessage());
            
            JOptionPane.showMessageDialog(this, "Error loading patients. Please try again.");
        }
    }
    
    private void fillUpFieldsFromTable(int row){
        patNameField.setText(patientListTable.getValueAt(row, 0).toString());
        patBirthField.setText(patientListTable.getValueAt(row, 1).toString());
        patGenderField.setText(patientListTable.getValueAt(row, 2).toString());
        patAgeField.setText(patientListTable.getValueAt(row, 3).toString());
        patAddressField.setText(patientListTable.getValueAt(row, 4).toString());
        patEmailField.setText(patientListTable.getValueAt(row, 5).toString());
        patContactField.setText(patientListTable.getValueAt(row, 6).toString());
        patUsernameField.setText(patientListTable.getValueAt(row, 7).toString());
        recPasswordField.setText(patientListTable.getValueAt(row, 8).toString());
    }
    
    private void addPatient(String name, String birthday, String gender, int age, String address, String email, String contactNo, String username, String password) {
        String queryAddPat = "INSERT INTO patients (name, birthday, gender, age, address, email, contactNo, username, password) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try(Connection con = getConnection(); PreparedStatement st = con.prepareStatement(queryAddPat)){

            st.setString(1, name);
            st.setString(2, birthday);
            st.setString(3, gender);
            st.setInt(4, age);
            st.setString(5, address);
            st.setString(6, email);
            st.setString(7, contactNo);
            st.setString(8, username);
            st.setString(9, password);

            st.executeUpdate();
            JOptionPane.showMessageDialog(this, "Patient added successfully!");
            
            loadPatientToTable();

            
            
            patNameField.setText("");
            patBirthField.setText("");
            patGenderField.setText("");
            patAgeField.setText("");
            patAddressField.setText("");
            patEmailField.setText("");
            patContactField.setText("");
            patUsernameField.setText("");
            recPasswordField.setText("");

        } catch(java.sql.SQLException ex){
            if (ex.getSQLState().equals("23000")){ 
                if(ex.getMessage().contains("email")){
                    JOptionPane.showMessageDialog(this, "Error: The email is already in use. Please use a different email.");
                }else if (ex.getMessage().contains("username")){
                    JOptionPane.showMessageDialog(this, "Error: The username is already in use. Please choose a different username.");
                }else{
                    
                    JOptionPane.showMessageDialog(this, "Error: Duplicate entry detected.");
                }
            }else{
                
                System.err.println("Error: " + ex.getMessage());
                
                JOptionPane.showMessageDialog(this, "Error adding receptionist. Please try again.");
            }
        }
    }
    
    private void updatePatient(String name, String birthday, String gender, int age, String address, String email, String contactNo, String username, String password) {
        if(username == null || username.isEmpty()){
            JOptionPane.showMessageDialog(this, "Please select a patient to update.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Make changes to the patient's details?", "Confirm Update", JOptionPane.YES_NO_OPTION);

        if(confirm != JOptionPane.YES_OPTION){
            return;
        }

        String selectQuery = "SELECT id, name, birthday, gender, age, address, email, contactNo, username, password FROM patients WHERE username = ?";

        String updateQuery = "UPDATE patients SET name = ?, birthday = ?, gender = ?, age = ?, address = ?, email = ?, contactNo = ?, username = ?, password = ? WHERE id = ?";

        try(Connection con = getConnection(); PreparedStatement selectSt = con.prepareStatement(selectQuery)){

            selectSt.setString(1, username); 
            ResultSet rs = selectSt.executeQuery();

            if(rs.next()){
                int id = rs.getInt("id");
                String currentName = rs.getString("name");
                String currentBirthday = rs.getString("birthday");
                String currentGender = rs.getString("gender");
                int currentAge = rs.getInt("age");
                String currentAddress = rs.getString("address");
                String currentEmail = rs.getString("email");
                String currentContactNo = rs.getString("contactNo");
                String currentUsername = rs.getString("username");
                String currentPassword = rs.getString("password");

                if(name.equals(currentName) &&
                    birthday.equals(currentBirthday) 
                       &&  gender.equals(currentGender) &&
                        
                    age == currentAge &&
                    address.equals(currentAddress) &&
                    email.equals(currentEmail) && contactNo.equals(currentContactNo) &&
                    username.equals(currentUsername) &&
                    password.equals(currentPassword)) {
                    
                    JOptionPane.showMessageDialog(this, "No changes were detected.");
                    return;
                }

                try(PreparedStatement updateSt = con.prepareStatement(updateQuery)) {
                    updateSt.setString(1, name);
                    updateSt.setString(2, birthday);
                    updateSt.setString(3, gender);
                    updateSt.setInt(4, age);
                    updateSt.setString(5, address);
                    
                    updateSt.setString(6, email);
                    updateSt.setString(7, contactNo);
                    updateSt.setString(8, username);
                    updateSt.setString(9, password);
                    updateSt.setInt(10, id); 

                    int rowsAffected = updateSt.executeUpdate();

                    if(rowsAffected > 0){
                        JOptionPane.showMessageDialog(this, "Patient updated successfully.");
                        loadPatientToTable();
                    } else{
                        JOptionPane.showMessageDialog(this, "No changes were made.");
                    }
                }
            }else{
                JOptionPane.showMessageDialog(this, "Patient not found in the database.");
            }
        } catch(java.sql.SQLException e){
            System.err.println("Error updating patient: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error updating patient. Please try again.");
        }
    }

    
    private String formatDate(String birthday) throws Exception{
        SimpleDateFormat inputFormat = new SimpleDateFormat("MM/dd/yyyy");
        SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date date = inputFormat.parse(birthday); 
        return outputFormat.format(date);      
    }

    //No use pa
    private void loadPatientDetails(String username){
        String queryLoadPat = "SELECT * FROM patients WHERE username = ?";
        
        try(Connection conn = getConnection(); PreparedStatement stm = conn.prepareStatement(queryLoadPat)){
            
            stm.setString(1, username);
            ResultSet rs = stm.executeQuery();
            
            if(rs.next()){
                patNameField.setText(rs.getString("name"));
                patBirthField.setText(rs.getString("birthday"));
                patGenderField.setText(rs.getString("gender"));
                patAgeField.setText(String.valueOf(rs.getInt("age")));
                patAddressField.setText(rs.getString("address"));
                patEmailField.setText(rs.getString("email"));
                patContactField.setText(rs.getString("contactNo"));
                patUsernameField.setText(rs.getString("username"));
                recPasswordField.setText(rs.getString("password"));
            } else {
                JOptionPane.showMessageDialog(this, "Patient not found.");
            }
        }catch(java.sql.SQLException e){
            
            System.err.println("Error loading patient details: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error loading patient details. Please try again.");
        }
    }
    
    private void deletePatient(String username){
        if(username == null || username.isEmpty()){
            JOptionPane.showMessageDialog(this, "Please select a patient to delete.");
            return;
        }
        
        String patientName = patNameField.getText();
        
        int option = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete Receptionist " + patientName + "?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        
        if(option != JOptionPane.YES_OPTION){
            return;
        }
        
        String queryDeletePat = "DELETE from patients WHERE username = ?";
        
        try(Connection con = getConnection(); PreparedStatement st = con.prepareStatement(queryDeletePat)){
            
            st.setString(1, username);
            
            int rowsAffected = st.executeUpdate();
            
            if(rowsAffected > 0){
                JOptionPane.showMessageDialog(this, "Doctor deleted successfully!");
                loadPatientToTable();
                patNameField.setText("");
                patBirthField.setText("");
                patGenderField.setText("");
                patAgeField.setText("");
                patAddressField.setText("");
                patEmailField.setText("");
                patContactField.setText("");
                patUsernameField.setText("");
                recPasswordField.setText("");
                
                
            }else{
                JOptionPane.showMessageDialog(this, "No patient was deleted. Please try again.");
            }
        }catch(java.sql.SQLException e){
            
            System.err.println("Error deleting patient: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error deleting patient. Please try again.");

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

        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        btnAddPatient = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        patientListTable = new javax.swing.JTable();
        jLabel6 = new javax.swing.JLabel();
        patEmailField = new javax.swing.JTextField();
        jPanel7 = new javax.swing.JPanel();
        btnUpdatePatient = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabelTitle2 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        patUsernameField = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        patAgeField = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        recPasswordField = new javax.swing.JTextField();
        patContactField = new javax.swing.JTextField();
        patBirthField = new javax.swing.JTextField();
        patNameField = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        patGenderField = new javax.swing.JTextField();
        jPanel6 = new javax.swing.JPanel();
        btndeletePatient = new javax.swing.JLabel();
        jlabel = new javax.swing.JLabel();
        patAddressField = new javax.swing.JTextField();
        btnGoBack = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Clinic Appointment System - Manage Patients (Admin)");
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(245, 249, 252));

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel2.setText("Patient Name:");

        jPanel8.setBackground(new java.awt.Color(0, 123, 138));

        btnAddPatient.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnAddPatient.setForeground(new java.awt.Color(255, 255, 255));
        btnAddPatient.setText(" Add Patient");
        btnAddPatient.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAddPatient.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnAddPatient.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnAddPatientbtnAddReceptionistMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(btnAddPatient)
                .addContainerGap(28, Short.MAX_VALUE))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(btnAddPatient, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(0, 70, 118));
        jLabel10.setText("Patient List");

        jScrollPane1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        patientListTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Name", "Birthday", "Gender", "Age", "Address", "Email Address", "Contact No.", "Username", "Password"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        patientListTable.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(patientListTable);

        jLabel6.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel6.setText("Email Address:");

        patEmailField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                patEmailFieldActionPerformed(evt);
            }
        });

        jPanel7.setBackground(new java.awt.Color(51, 204, 0));

        btnUpdatePatient.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnUpdatePatient.setForeground(new java.awt.Color(255, 255, 255));
        btnUpdatePatient.setText("Update Patient");
        btnUpdatePatient.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnUpdatePatient.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnUpdatePatientMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(btnUpdatePatient, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(19, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnUpdatePatient, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel7.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel7.setText("Contact No:");

        jPanel2.setBackground(new java.awt.Color(0, 70, 118));

        jLabelTitle2.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        jLabelTitle2.setForeground(new java.awt.Color(255, 255, 255));
        jLabelTitle2.setText("Manage Patients");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(371, 371, 371)
                .addComponent(jLabelTitle2)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabelTitle2)
                .addContainerGap(9, Short.MAX_VALUE))
        );

        jLabel9.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel9.setText("Password:");

        patUsernameField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                patUsernameFieldActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel5.setText("Age:");

        patAgeField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                patAgeFieldActionPerformed(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel3.setText("Birthday:");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 70, 118));
        jLabel1.setText("Manage Patient");

        patContactField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                patContactFieldActionPerformed(evt);
            }
        });

        patBirthField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                patBirthFieldActionPerformed(evt);
            }
        });

        patNameField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                patNameFieldActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel4.setText("Gender:");

        jLabel8.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel8.setText("Username:");

        patGenderField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                patGenderFieldActionPerformed(evt);
            }
        });

        jPanel6.setBackground(new java.awt.Color(255, 0, 0));

        btndeletePatient.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btndeletePatient.setForeground(new java.awt.Color(255, 255, 255));
        btndeletePatient.setText("Delete Patient");
        btndeletePatient.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btndeletePatient.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btndeletePatientMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(btndeletePatient)
                .addContainerGap(15, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btndeletePatient, javax.swing.GroupLayout.DEFAULT_SIZE, 33, Short.MAX_VALUE)
                .addContainerGap())
        );

        jlabel.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jlabel.setText("Address:");

        patAddressField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                patAddressFieldActionPerformed(evt);
            }
        });

        btnGoBack.setBackground(new java.awt.Color(255, 0, 0));
        btnGoBack.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        btnGoBack.setForeground(new java.awt.Color(255, 255, 255));
        btnGoBack.setText("Go Back");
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
                .addGap(27, 27, 27)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnGoBack)
                    .addComponent(jLabel1)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 930, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel10)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addGap(410, 410, 410)
                            .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 21, Short.MAX_VALUE)
                            .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(27, 27, 27)
                            .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel2)
                                .addComponent(jlabel)
                                .addComponent(jLabel8))
                            .addGap(18, 18, 18)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(patUsernameField, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                                .addComponent(patNameField)
                                .addComponent(patAddressField))
                            .addGap(40, 40, 40)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(jLabel9)
                                    .addGap(40, 40, 40)
                                    .addComponent(recPasswordField, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel6)
                                        .addComponent(jLabel3))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(patEmailField, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                                        .addComponent(patBirthField))))
                            .addGap(40, 40, 40)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel7)
                                .addComponent(jLabel5)
                                .addComponent(jLabel4))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(patContactField, javax.swing.GroupLayout.DEFAULT_SIZE, 96, Short.MAX_VALUE)
                                .addComponent(patAgeField)
                                .addComponent(patGenderField)))))
                .addContainerGap(23, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(patBirthField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4)
                            .addComponent(patGenderField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(patEmailField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(patAddressField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5)
                            .addComponent(patAgeField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel9)
                            .addComponent(recPasswordField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7)
                            .addComponent(patContactField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 30, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(patNameField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jlabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel8)
                            .addComponent(patUsernameField, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel10)
                        .addGap(4, 4, 4)))
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 214, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnGoBack, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(11, 11, 11))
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

    private void btnAddPatientbtnAddReceptionistMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAddPatientbtnAddReceptionistMouseClicked
        String name = patNameField.getText();
        String birthday = patBirthField.getText();
        String gender = patGenderField.getText();
        String ageText = patAgeField.getText();
        String address = patAddressField.getText();
        String email = patEmailField.getText();
        String contactNo = patContactField.getText();
        String username = patUsernameField.getText();
        String password = recPasswordField.getText();

        if(name.isEmpty() || birthday.isEmpty() || gender.isEmpty() || ageText.isEmpty() || address.isEmpty() || email.isEmpty() || contactNo.isEmpty() || username.isEmpty() || password.isEmpty()){
            JOptionPane.showMessageDialog(this, "Please fill in all the requirements.");
            return;
        }
        
        if(!name.matches("^[A-Za-z ]+$")){ 
            JOptionPane.showMessageDialog(this, "Invalid Name! Name should contain letters and spaces only.");
            return;
        }

        if(!gender.equalsIgnoreCase("Male") && !gender.equalsIgnoreCase("Female") && !gender.equalsIgnoreCase("Other")){
            JOptionPane.showMessageDialog(this, "Invalid Gender! Please enter Male, Female, or Other.");
            return;
        }
        
        if(!address.matches("^[A-Za-z0-9 .,-]+$")){
            JOptionPane.showMessageDialog(this, "Invalid Address! Please use letters, numbers, spaces, commas, periods, and dashes only.");
            return;
        }

        if(!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")){
            JOptionPane.showMessageDialog(this, "Invalid Email! Please enter a valid email address.");
            return;
        }

        if(!contactNo.matches("^(09|\\+639)\\d{9}$")){
            JOptionPane.showMessageDialog(this, "Invalid Contact Number:! Please enter a valid Philippine number (ex: 09XXXXXXXXX or +639XXXXXXXXX).");
            return;
        }

        SimpleDateFormat inputFormat = new SimpleDateFormat("MM/dd/yyyy");
        inputFormat.setLenient(false); // naka strict ang date meaning bawal ang invalid date
        SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd");
        try{
            Date newDate = inputFormat.parse(birthday);
            birthday = dbFormat.format(newDate);
        }catch(ParseException e){
            JOptionPane.showMessageDialog(this, "Invalid birthday! Please use MM/DD/YYYY and valid date.");
            return;
        }

        int age;
        try{
            age = Integer.parseInt(ageText);
            if(age <= 0 || age > 100){
                JOptionPane.showMessageDialog(this, "Age must be a positive number.");
                return;
            }
        }catch(NumberFormatException e){
            JOptionPane.showMessageDialog(this, "Invalid age! Please enter a valid number.");
            return;
        }

        if(!gender.equalsIgnoreCase("Male") && !gender.equalsIgnoreCase("Female")){
            JOptionPane.showMessageDialog(this, "Invalid gender! Please enter 'Male' or 'Female'.");
            return;
        }
        
        if(password.length() < 8){
            JOptionPane.showMessageDialog(this, "Invalid Password! Password must be at least 8 characters long.");
            return;
        }
        
        

        

        if(username.equalsIgnoreCase(password)){
            JOptionPane.showMessageDialog(this, "Invalid Input! Username and Password cannot be the same.");
            return;
        }

        
        
        addPatient(name, birthday, gender, age, address, email, contactNo, username, password);
    }//GEN-LAST:event_btnAddPatientbtnAddReceptionistMouseClicked

    private void patEmailFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_patEmailFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_patEmailFieldActionPerformed

    private void btnUpdatePatientMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnUpdatePatientMouseClicked
        try{
            String name = patNameField.getText().trim();
            String birthday = patBirthField.getText().trim();
            String gender = patGenderField.getText().trim();
            String ageText = patAgeField.getText().trim();
            String address = patAddressField.getText().trim();
            String email = patEmailField.getText().trim();
            String contactNo = patContactField.getText().trim();
            String username = patUsernameField.getText().trim();
            String password = recPasswordField.getText().trim();

            if(name.isEmpty() || birthday.isEmpty() || gender.isEmpty() || ageText.isEmpty() || address.isEmpty() || email.isEmpty() || contactNo.isEmpty() || username.isEmpty() || password.isEmpty()){
            JOptionPane.showMessageDialog(this, "Please fill in all the requirements.");
            return;
            }

            if(!name.matches("^[A-Za-z ]+$")){ 
                JOptionPane.showMessageDialog(this, "Invalid Name! Name should contain letters and spaces only.");
                return;
            }

            if(!gender.equalsIgnoreCase("Male") && !gender.equalsIgnoreCase("Female") && !gender.equalsIgnoreCase("Other")){
                JOptionPane.showMessageDialog(this, "Invalid Gender! Please enter Male, Female, or Other.");
                return;
            }

            if(!address.matches("^[A-Za-z0-9 .,-]+$")){
                JOptionPane.showMessageDialog(this, "Invalid Address! Please use letters, numbers, spaces, commas, periods, and dashes only.");
                return;
            }

            if(!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")){
                JOptionPane.showMessageDialog(this, "Invalid Email! Please enter a valid email address.");
                return;
            }

            if(!contactNo.matches("^(09|\\+639)\\d{9}$")){
                JOptionPane.showMessageDialog(this, "Invalid Contact Number:! Please enter a valid Philippine number (ex: 09XXXXXXXXX or +639XXXXXXXXX).");
                return;
            }

            SimpleDateFormat inputFormat = new SimpleDateFormat("MM/dd/yyyy");
            inputFormat.setLenient(false);
            SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd");
            try{
                Date newDate = inputFormat.parse(birthday);
                birthday = dbFormat.format(newDate);
            }catch(ParseException e){
                JOptionPane.showMessageDialog(this, "Invalid birthday! Please use MM/DD/YYYY and valid date.");
                return;
            }

            int age;
            try{
                age = Integer.parseInt(ageText);
                if(age <= 0 || age > 100){
                    JOptionPane.showMessageDialog(this, "Age must be a positive number.");
                    return;
                }
            }catch(NumberFormatException e){
                JOptionPane.showMessageDialog(this, "Invalid age! Please enter a valid number.");
                return;
            }

            if(!gender.equalsIgnoreCase("Male") && !gender.equalsIgnoreCase("Female")){
                JOptionPane.showMessageDialog(this, "Invalid gender! Please enter 'Male' or 'Female'.");
                return;
            }

            if(password.length() < 8){
                JOptionPane.showMessageDialog(this, "Invalid Password! Password must be at least 8 characters long.");
                return;
            }

            if(username.equalsIgnoreCase(password)){
                JOptionPane.showMessageDialog(this, "Invalid Input! Username and Password cannot be the same.");
                return;
            }

            
            
            
            updatePatient(name, birthday, gender, age, address, email, contactNo, username, password);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "An unexpected error occurred: " + ex.getMessage());
        }
    }//GEN-LAST:event_btnUpdatePatientMouseClicked

    private void patUsernameFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_patUsernameFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_patUsernameFieldActionPerformed

    private void patAgeFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_patAgeFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_patAgeFieldActionPerformed

    private void patContactFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_patContactFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_patContactFieldActionPerformed

    private void patBirthFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_patBirthFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_patBirthFieldActionPerformed

    private void patNameFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_patNameFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_patNameFieldActionPerformed

    private void patGenderFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_patGenderFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_patGenderFieldActionPerformed

    private void btndeletePatientMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btndeletePatientMouseClicked
        
        try{
            String username = patUsernameField.getText();
            deletePatient(username);
            
        }catch(NumberFormatException e){
            JOptionPane.showMessageDialog(this, "Invalid patient username.");
        }
    }//GEN-LAST:event_btndeletePatientMouseClicked

    private void patAddressFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_patAddressFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_patAddressFieldActionPerformed

    private void btnGoBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGoBackActionPerformed
        AdminPanel adminPanel = new AdminPanel();
        adminPanel.setVisible(true);
        dispose();
    }//GEN-LAST:event_btnGoBackActionPerformed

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
            java.util.logging.Logger.getLogger(ManagePatient.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ManagePatient.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ManagePatient.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ManagePatient.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ManagePatient().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel btnAddPatient;
    private javax.swing.JButton btnGoBack;
    private javax.swing.JLabel btnUpdatePatient;
    private javax.swing.JLabel btndeletePatient;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabelTitle2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel jlabel;
    private javax.swing.JTextField patAddressField;
    private javax.swing.JTextField patAgeField;
    private javax.swing.JTextField patBirthField;
    private javax.swing.JTextField patContactField;
    private javax.swing.JTextField patEmailField;
    private javax.swing.JTextField patGenderField;
    private javax.swing.JTextField patNameField;
    private javax.swing.JTextField patUsernameField;
    private javax.swing.JTable patientListTable;
    private javax.swing.JTextField recPasswordField;
    // End of variables declaration//GEN-END:variables
}
