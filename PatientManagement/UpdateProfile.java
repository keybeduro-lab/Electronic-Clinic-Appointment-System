/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package PatientManagement;

import Admins.PatientPanel;
import java.sql.Statement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import java.sql.ResultSet;
import javax.swing.ImageIcon;


/**
 *
 * @author USER
 */
public class UpdateProfile extends javax.swing.JFrame {
    private String loggedInUsername;
    private String loggedInDoctor;
    /**
     * Creates new form UpdateProfile
     */
    public UpdateProfile(String loggedInUsername, String loggedInDoctor) throws Exception {
        this.loggedInUsername = loggedInUsername;
        this.loggedInDoctor = loggedInDoctor;
        initComponents();
        
        ImageIcon ic = new ImageIcon(getClass().getResource("/Images/clinic2.png"));
        this.setIconImage(ic.getImage());
        
        loadUserDetails();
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

    
    private void updatePatient(String name, String birthday, String gender, int age, String address, String email, String contactNo, String username, String password) {
        if (username == null || username.isEmpty()){
            JOptionPane.showMessageDialog(this, "Please select a patient to update.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Make changes to your profile's details?", "Confirm Update", JOptionPane.YES_NO_OPTION);

        if(confirm != JOptionPane.YES_OPTION){
            return;
        }

        String selectQuery = "SELECT id, name, birthday, gender, age, address, email, contactNo, username, password FROM patients WHERE username = ?";

        String updateQuery = "UPDATE patients SET name = ?, birthday = ?, gender = ?, age = ?, address = ?, email = ?, contactNo = ?, username = ?, password = ? WHERE id = ?";

        try (Connection con = getConnection(); PreparedStatement selectSt = con.prepareStatement(selectQuery)) {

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
                    birthday.equals(currentBirthday) &&  gender.equals(currentGender) &&
                    age == currentAge &&  address.equals(currentAddress) &&
                    email.equals(currentEmail) &&
                    contactNo.equals(currentContactNo) &&
                    username.equals(currentUsername) &&  password.equals(currentPassword)) {
                    JOptionPane.showMessageDialog(this, "No changes were detected.");
                    return;
                }

                try (PreparedStatement updateSt = con.prepareStatement(updateQuery)) {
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
                        JOptionPane.showMessageDialog(this, "Profile updated successfully.");
                    } else{
                        JOptionPane.showMessageDialog(this, "No changes were made.");
                    }
                }
            }else{
                JOptionPane.showMessageDialog(this, "Profile not found in the database.");
              }
        } catch (java.sql.SQLException e){
            
            System.err.println("Error updating profile: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error updating profile. Please try again.");
        }
    }

    
    private void loadUserDetails() throws Exception {
        String queryUser = "SELECT name, birthday, gender, age, address, email, contactNo, username, password FROM patients WHERE username = ?";

        try(Connection con = getConnection(); PreparedStatement st = con.prepareStatement(queryUser)) {

            st.setString(1, loggedInUsername);
            ResultSet rs = st.executeQuery();

            if (rs.next()){
                
                fullNameField.setText(rs.getString("name"));
                String birthday = rs.getString("birthday");
                birthdayField.setText(formatDate(birthday)); 
                genderField.setText(rs.getString("gender"));
                ageField.setText(String.valueOf(rs.getInt("age")));
                addressField.setText(rs.getString("address"));
                emailField.setText(rs.getString("email"));
                contactField.setText(rs.getString("contactNo"));
                userSignUpField.setText(rs.getString("username"));
                passSignField.setText(rs.getString("password"));

                //para ma display sa text area
                String accountInfo = String.format(
                    "Full Name: %s%nBirthday: %s%nGender: %s%nAge: %d%nAddress: %s%nEmail: %s%nContact No: %s%nUsername: %s",
                    rs.getString("name"), formatDate(birthday), rs.getString("gender"), rs.getInt("age"),
                    rs.getString("address"), rs.getString("email"), rs.getString("contactNo"), rs.getString("username")
                );
                accountTextArea.setText(accountInfo);
            }else{
                JOptionPane.showMessageDialog(this, "User details not found.");
            }
        } catch(java.sql.SQLException e){
            System.err.println("Error loading user details: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error loading user details. Please try again.");
        }
    }

    private String parseUserInputDate(String userInputDate) throws Exception{
        SimpleDateFormat userInputFormat = new SimpleDateFormat("MM/dd/yyyy");
        SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date date = userInputFormat.parse(userInputDate); 
        return dbFormat.format(date); 
    }

    private String formatDate(String dbDate) throws Exception{
        SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat userOutputFormat = new SimpleDateFormat("MM/dd/yyyy");
        Date date = dbFormat.parse(dbDate); 
        return userOutputFormat.format(date); 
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
        jLabelTitle = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        profileTextArea = new javax.swing.JTextArea();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        accountTextArea = new javax.swing.JTextArea();
        jPanel3 = new javax.swing.JPanel();
        txtsignUpUsername = new javax.swing.JLabel();
        txtsignUpName = new javax.swing.JLabel();
        txtsignUpEmail = new javax.swing.JLabel();
        txtsignUpContact = new javax.swing.JLabel();
        txtsignUpPass = new javax.swing.JLabel();
        userSignUpField = new javax.swing.JTextField();
        fullNameField = new javax.swing.JTextField();
        emailField = new javax.swing.JTextField();
        contactField = new javax.swing.JTextField();
        passSignField = new javax.swing.JPasswordField();
        btnUpdate = new javax.swing.JButton();
        btnGoBack = new javax.swing.JButton();
        birthdayField = new javax.swing.JTextField();
        txtsignUpName1 = new javax.swing.JLabel();
        txtsignUpName2 = new javax.swing.JLabel();
        txtsignUpName3 = new javax.swing.JLabel();
        txtsignUpName4 = new javax.swing.JLabel();
        genderField = new javax.swing.JTextField();
        ageField = new javax.swing.JTextField();
        addressField = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Clinic Appointment System - Update My Profile (Patient)");

        jPanel1.setBackground(new java.awt.Color(0, 70, 118));
        jPanel1.setForeground(new java.awt.Color(102, 255, 153));

        jLabelTitle.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabelTitle.setForeground(new java.awt.Color(255, 255, 255));
        jLabelTitle.setText("My Profile");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(430, 430, 430)
                .addComponent(jLabelTitle)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabelTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 47, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel2.setBackground(new java.awt.Color(245, 249, 252));
        jPanel2.setForeground(new java.awt.Color(255, 255, 255));

        profileTextArea.setColumns(20);
        profileTextArea.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        profileTextArea.setRows(5);
        jScrollPane1.setViewportView(profileTextArea);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("My Account Information:");

        accountTextArea.setEditable(false);
        accountTextArea.setColumns(20);
        accountTextArea.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        accountTextArea.setRows(5);
        jScrollPane2.setViewportView(accountTextArea);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 436, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(25, 25, 25)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(82, 82, 82))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 430, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(245, 249, 252));

        txtsignUpUsername.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtsignUpUsername.setText("Username:");

        txtsignUpName.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtsignUpName.setText("Full Name:");

        txtsignUpEmail.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtsignUpEmail.setText("Email:");

        txtsignUpContact.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtsignUpContact.setText("Contact No:");

        txtsignUpPass.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtsignUpPass.setText("Password:");

        userSignUpField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                userSignUpFieldActionPerformed(evt);
            }
        });

        fullNameField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                fullNameFieldActionPerformed(evt);
            }
        });

        emailField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                emailFieldActionPerformed(evt);
            }
        });

        contactField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                contactFieldActionPerformed(evt);
            }
        });

        btnUpdate.setBackground(new java.awt.Color(0, 123, 138));
        btnUpdate.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        btnUpdate.setForeground(new java.awt.Color(255, 255, 255));
        btnUpdate.setText("Update");
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });

        btnGoBack.setBackground(new java.awt.Color(255, 0, 0));
        btnGoBack.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        btnGoBack.setForeground(new java.awt.Color(255, 255, 255));
        btnGoBack.setText("Go back");
        btnGoBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGoBackActionPerformed(evt);
            }
        });

        birthdayField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                birthdayFieldActionPerformed(evt);
            }
        });

        txtsignUpName1.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtsignUpName1.setText("Birthday:");

        txtsignUpName2.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtsignUpName2.setText("Address:");

        txtsignUpName3.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtsignUpName3.setText("Gender:");

        txtsignUpName4.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtsignUpName4.setText("Age:");

        genderField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                genderFieldActionPerformed(evt);
            }
        });

        ageField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ageFieldActionPerformed(evt);
            }
        });

        addressField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addressFieldActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnGoBack)
                        .addGap(78, 78, 78)
                        .addComponent(btnUpdate))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(68, 68, 68)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtsignUpEmail)
                            .addComponent(txtsignUpContact)
                            .addComponent(txtsignUpUsername)
                            .addComponent(txtsignUpName)
                            .addComponent(txtsignUpPass)
                            .addComponent(txtsignUpName1)
                            .addComponent(txtsignUpName3)
                            .addComponent(txtsignUpName2)
                            .addComponent(txtsignUpName4))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 30, Short.MAX_VALUE)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(userSignUpField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(passSignField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(contactField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(emailField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(birthdayField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(fullNameField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(genderField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(ageField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(addressField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(8, 8, 8)))
                .addGap(71, 71, 71))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap(45, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(txtsignUpName)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtsignUpName1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtsignUpName3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtsignUpName4, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(fullNameField, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(birthdayField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(genderField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(ageField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(txtsignUpName2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(addressField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(emailField, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtsignUpEmail))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtsignUpContact)
                    .addComponent(contactField, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(46, 46, 46)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtsignUpUsername, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(userSignUpField, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtsignUpPass)
                    .addComponent(passSignField, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(31, 31, 31)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGoBack, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(19, 19, 19))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(1, 1, 1)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 461, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void userSignUpFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_userSignUpFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_userSignUpFieldActionPerformed

    private void fullNameFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_fullNameFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_fullNameFieldActionPerformed

    private void emailFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_emailFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_emailFieldActionPerformed

    private void contactFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_contactFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_contactFieldActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        try {
            String name = fullNameField.getText().trim();
            String birthday = birthdayField.getText().trim();
            String gender = genderField.getText().trim();
            String ageText = ageField.getText().trim();
            String address = addressField.getText().trim();
            String email = emailField.getText().trim();
            String contactNo = contactField.getText().trim();
            String username = userSignUpField.getText().trim();
            String password = new String(passSignField.getPassword()).trim();

            if (name.isEmpty() || birthday.isEmpty() || gender.isEmpty() || ageText.isEmpty() || address.isEmpty() || email.isEmpty() || contactNo.isEmpty() || username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all the requirements.");
                return;
            }

            try{
                birthday = parseUserInputDate(birthday);
            }catch(Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid date format. Please use MM/DD/YYYY.");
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
                Date parsedDate = inputFormat.parse(birthday);
                birthday = dbFormat.format(parsedDate);
            }catch(ParseException e){
                JOptionPane.showMessageDialog(this, "Invalid birthday! Please use MM/DD/YYYY and valid date.");
                return;
            }

            int age;
            try{
                age = Integer.parseInt(ageText);
                if(age <= 0){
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
            
            loadUserDetails();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "An unexpected error occurred: " + ex.getMessage());
        }
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnGoBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGoBackActionPerformed
        PatientPanel patPanel = new PatientPanel(loggedInUsername, loggedInDoctor);
        patPanel.setVisible(true);
        dispose();
    }//GEN-LAST:event_btnGoBackActionPerformed

    private void birthdayFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_birthdayFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_birthdayFieldActionPerformed

    private void genderFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_genderFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_genderFieldActionPerformed

    private void ageFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ageFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ageFieldActionPerformed

    private void addressFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addressFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_addressFieldActionPerformed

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
            java.util.logging.Logger.getLogger(UpdateProfile.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(UpdateProfile.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(UpdateProfile.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(UpdateProfile.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        
        String loggedInUsername = null;
        String loggedInDoctor = null;
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    new UpdateProfile(loggedInUsername, loggedInDoctor).setVisible(true);
                } catch (Exception ex) {
                    Logger.getLogger(UpdateProfile.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextArea accountTextArea;
    private javax.swing.JTextField addressField;
    private javax.swing.JTextField ageField;
    private javax.swing.JTextField birthdayField;
    private javax.swing.JButton btnGoBack;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JTextField contactField;
    private javax.swing.JTextField emailField;
    private javax.swing.JTextField fullNameField;
    private javax.swing.JTextField genderField;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabelTitle;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JPasswordField passSignField;
    private javax.swing.JTextArea profileTextArea;
    private javax.swing.JLabel txtsignUpContact;
    private javax.swing.JLabel txtsignUpEmail;
    private javax.swing.JLabel txtsignUpName;
    private javax.swing.JLabel txtsignUpName1;
    private javax.swing.JLabel txtsignUpName2;
    private javax.swing.JLabel txtsignUpName3;
    private javax.swing.JLabel txtsignUpName4;
    private javax.swing.JLabel txtsignUpPass;
    private javax.swing.JLabel txtsignUpUsername;
    private javax.swing.JTextField userSignUpField;
    // End of variables declaration//GEN-END:variables

    
}
