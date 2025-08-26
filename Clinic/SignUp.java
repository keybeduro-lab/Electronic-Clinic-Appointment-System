package Clinic;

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
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;

public class SignUp extends javax.swing.JFrame {

    /**
     * Creates new form SignUp
     */
    public SignUp() {
        initComponents();
        
        applyInputVerifier(fullNameField, "Full Name cannot be empty!");
        applyInputVerifier(birthdayField, "Birthday cannot be empty!");
        applyInputVerifier(genderField, "Gender cannot be empty!");
        applyInputVerifier(ageField, "Age cannot be empty!");
        applyInputVerifier(addressField, "Address cannot be empty!");
        applyInputVerifier(emailField, "Email cannot be empty!");
        applyInputVerifier(contactField, "Contact Number cannot be empty!");
        applyInputVerifier(userSignUpField, "Username cannot be empty!");
        applyInputVerifier(passSignField, "Password cannot be empty!");
        
        ImageIcon ic = new ImageIcon(getClass().getResource("/Images/clinic2.png"));
        this.setIconImage(ic.getImage());

    }
    
    Connection con;
    Statement st;
    
    private static final String DbName = "clinic";
    private static final String DbDriver = "com.mysql.cj.jdbc.Driver";
    private static final String DbUrl = "jdbc:mysql://localhost:3306/" + DbName;
    private static final String DbUsername = "root";
    private static final String DbPassword = "";
    
    
    private Connection getConnection() throws java.sql.SQLException{
        String dbUrl = "jdbc:mysql://localhost:3306/clinic";
        String dbUser = "root";
        String dbPassword = "";
        
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
        }  catch(ClassNotFoundException | java.sql.SQLException e){
            System.err.println("Error: " + e.getMessage());
            throw new java.sql.SQLException("Unable to connect to the database", e);
        }
    }

    
    private void addPatient(String name, String birthday, String gender, int age, String address, String email, String contactNo, String username, String password){
        String querySignPat = "INSERT INTO patients (name, birthday, gender, age, address, email, contactNo, username, password) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = getConnection(); PreparedStatement st = con.prepareStatement(querySignPat))  {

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
            
            JOptionPane.showMessageDialog(this, "Registration successful!");

            fullNameField.setText("");
            birthdayField.setText("");
            genderField.setText("");
            ageField.setText("");
            addressField.setText("");
            emailField.setText("");
            contactField.setText("");
            userSignUpField.setText("");
            passSignField.setText("");
            
            int choice = JOptionPane.showConfirmDialog(this, "Do you want to proceed logging in?", "Want to login?", JOptionPane.YES_NO_OPTION);
            if(choice == JOptionPane.NO_OPTION){
                return;
            }else{
                Patient patLogin = new Patient();
                patLogin.setVisible(true);
                dispose();
            }

        }catch(java.sql.SQLException ex){
            
            if (ex.getSQLState().equals("23000")){ 
                if(ex.getMessage().contains("email")){
                    JOptionPane.showMessageDialog(this, "Error: The email is already in use. Please use a different email.");
                }else if(ex.getMessage().contains("username")){
                    JOptionPane.showMessageDialog(this, "Error: The username is already in use. Please choose a different username.");
                }else{
                    JOptionPane.showMessageDialog(this, "Error: Duplication detected.");
                }
            }else{
                System.err.println("Error: " + ex.getMessage());
                JOptionPane.showMessageDialog(this, "Error registering your account. Please try again.");
            }
        }
    }
    
    private void applyInputVerifier(javax.swing.JTextField field, String errorMessage) {
        field.setInputVerifier(new javax.swing.InputVerifier() {
            @Override
            public boolean verify(javax.swing.JComponent input) {
                javax.swing.JTextField textField = (javax.swing.JTextField) input;
                if (textField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(null, errorMessage, "Input Error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
                return true;
            }
        });
    }
    
    private void applyFocusValidation(javax.swing.JTextField field, String errorMessage) {
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (field.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(null, errorMessage, "Input Error", JOptionPane.ERROR_MESSAGE);
                    field.requestFocus(); // Force focus back to the field
                }
            }
        });
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        txtsignUpUser3 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        registerTitle = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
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
        btnRegister = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();
        haveAccountjLabel = new javax.swing.JLabel();
        loginLabel = new javax.swing.JLabel();
        loginLabel.setText("<html><u>SignUp</u></html>");
        birthdayField = new javax.swing.JTextField();
        txtsignUpName1 = new javax.swing.JLabel();
        txtsignUpName2 = new javax.swing.JLabel();
        txtsignUpName3 = new javax.swing.JLabel();
        txtsignUpName4 = new javax.swing.JLabel();
        genderField = new javax.swing.JTextField();
        ageField = new javax.swing.JTextField();
        addressField = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();

        txtsignUpUser3.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        txtsignUpUser3.setText("Email:");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Clinic Appointment System - Register Patient Account");
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(0, 70, 118));
        jPanel1.setForeground(new java.awt.Color(102, 255, 153));

        registerTitle.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        registerTitle.setForeground(new java.awt.Color(255, 255, 255));
        registerTitle.setText("Register");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(208, 208, 208)
                .addComponent(registerTitle)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(registerTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 47, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel2.setBackground(new java.awt.Color(245, 249, 252));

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

        btnRegister.setBackground(new java.awt.Color(0, 123, 138));
        btnRegister.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        btnRegister.setForeground(new java.awt.Color(255, 255, 255));
        btnRegister.setText("Register");
        btnRegister.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegisterActionPerformed(evt);
            }
        });

        btnCancel.setBackground(new java.awt.Color(255, 0, 0));
        btnCancel.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        btnCancel.setForeground(new java.awt.Color(255, 255, 255));
        btnCancel.setText("Cancel");
        btnCancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelActionPerformed(evt);
            }
        });

        haveAccountjLabel.setForeground(new java.awt.Color(102, 102, 102));
        haveAccountjLabel.setText("I already have an account!");

        loginLabel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        loginLabel.setForeground(new java.awt.Color(0, 153, 255));
        loginLabel.setText("Login");
        loginLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                loginLabelMouseClicked(evt);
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

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        jLabel1.setText("(MM/DD/YYYY)");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        jLabel2.setText("(Male, female, others)");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        jLabel3.setText("(09*********)");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        jLabel4.setText("Minimum of 8 ");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnCancel)
                        .addGap(78, 78, 78)
                        .addComponent(btnRegister)
                        .addGap(65, 65, 65))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(68, 68, 68)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtsignUpEmail)
                            .addComponent(txtsignUpContact)
                            .addComponent(txtsignUpUsername)
                            .addComponent(txtsignUpName)
                            .addComponent(txtsignUpPass)
                            .addComponent(haveAccountjLabel)
                            .addComponent(txtsignUpName1)
                            .addComponent(txtsignUpName3)
                            .addComponent(txtsignUpName2)
                            .addComponent(txtsignUpName4))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(loginLabel)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(userSignUpField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(passSignField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(contactField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(emailField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(birthdayField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(fullNameField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(genderField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(ageField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(addressField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel2)
                                    .addComponent(jLabel1)
                                    .addComponent(jLabel3)
                                    .addComponent(jLabel4))))))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap(50, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(txtsignUpName)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtsignUpName1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtsignUpName3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtsignUpName4, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(fullNameField, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(birthdayField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel1))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(genderField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(ageField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(txtsignUpName2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(addressField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(emailField, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtsignUpEmail))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtsignUpContact)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(contactField, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel3)))
                .addGap(46, 46, 46)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtsignUpUsername, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(userSignUpField, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtsignUpPass)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(passSignField, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel4)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(haveAccountjLabel)
                    .addComponent(loginLabel))
                .addGap(3, 3, 3)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnRegister, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(19, 19, 19))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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

    private void btnRegisterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegisterActionPerformed
        String name = fullNameField.getText();
        String birthday = birthdayField.getText();
        String gender = genderField.getText();
        String ageText = ageField.getText();
        String address = addressField.getText();
        String email = emailField.getText();
        String contactNo = contactField.getText();
        String username = userSignUpField.getText();
        String password = new String(passSignField.getPassword());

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

        addPatient(name, birthday, gender, age, address, email, contactNo, username, password);
    }//GEN-LAST:event_btnRegisterActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        Patient patient = new Patient();
        patient.setVisible(true);
        dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    private void loginLabelMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_loginLabelMouseClicked
        Patient patient = new Patient();
        patient.setVisible(true);
        dispose();
    }//GEN-LAST:event_loginLabelMouseClicked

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
            java.util.logging.Logger.getLogger(SignUp.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(SignUp.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(SignUp.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(SignUp.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new SignUp().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField addressField;
    private javax.swing.JTextField ageField;
    private javax.swing.JTextField birthdayField;
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnRegister;
    private javax.swing.JTextField contactField;
    private javax.swing.JTextField emailField;
    private javax.swing.JTextField fullNameField;
    private javax.swing.JTextField genderField;
    private javax.swing.JLabel haveAccountjLabel;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel loginLabel;
    private javax.swing.JPasswordField passSignField;
    private javax.swing.JLabel registerTitle;
    private javax.swing.JLabel txtsignUpContact;
    private javax.swing.JLabel txtsignUpEmail;
    private javax.swing.JLabel txtsignUpName;
    private javax.swing.JLabel txtsignUpName1;
    private javax.swing.JLabel txtsignUpName2;
    private javax.swing.JLabel txtsignUpName3;
    private javax.swing.JLabel txtsignUpName4;
    private javax.swing.JLabel txtsignUpPass;
    private javax.swing.JLabel txtsignUpUser3;
    private javax.swing.JLabel txtsignUpUsername;
    private javax.swing.JTextField userSignUpField;
    // End of variables declaration//GEN-END:variables
}
