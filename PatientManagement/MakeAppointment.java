/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package PatientManagement;

import Admins.PatientPanel;
import java.sql.Connection;
import java.sql.DriverManager;
import Admins.PatientPanel;
import DoctorManagement.appointmentToDoctor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.sql.Statement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.time.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import java.sql.ResultSet;
import java.util.HashSet;
import java.sql.*;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.ImageIcon;

/**
 *
 * @author USER
 */
public class MakeAppointment extends javax.swing.JFrame {
    private String loggedInUsername;
    private String loggedInDoctor;
    /**
     * Creates new form MakeAppointment
     */
    public MakeAppointment(String loggedInUsername, String loggedInDoctor) {
        this.loggedInUsername = loggedInUsername;
        this.loggedInDoctor = loggedInDoctor;
        initComponents();
        
        ImageIcon ic = new ImageIcon(getClass().getResource("/Images/clinic2.png"));
        this.setIconImage(ic.getImage());
        
        loadUsername();
        loadDoctorsToCbBox();
        loadDisease();
        
        apptDateField.addFocusListener(new java.awt.event.FocusAdapter() {
    public void focusLost(java.awt.event.FocusEvent evt) {
        String selectedDate = apptDateField.getText();
        if (selectedDate != null && !selectedDate.trim().isEmpty()) {
            refreshAvailableTimes(selectedDate);
        }
    }
});
        
        doctorComboBox.addActionListener(new java.awt.event.ActionListener() {
    public void actionPerformed(java.awt.event.ActionEvent evt) {
        String selectedDoctor = (String) doctorComboBox.getSelectedItem();
        String selectedDate = apptDateField.getText();
        if (selectedDoctor != null && !selectedDoctor.equals("Select a doctor") && selectedDate != null && !selectedDate.trim().isEmpty()) {
            refreshAvailableTimes(selectedDate);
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
    
    private void loadUsername(){
        usernameComboBox.setEditable(false);
        if (loggedInUsername != null && !loggedInUsername.isEmpty()){
            
            usernameComboBox.addItem(loggedInUsername); 
        } else{
            JOptionPane.showMessageDialog(this, "No username found for the logged-in user.");
        }
    }
    
    private void displayUserProfile(String username){
        Connection con = null;
        PreparedStatement st = null;
        ResultSet rs = null;

        try{
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/clinic", "root", "");

            String sqlUser = "SELECT name, birthday, gender, age, address, email, contactNo FROM patients WHERE username = ?";
            st = con.prepareStatement(sqlUser);
            st.setString(1, username);
            
            rs = st.executeQuery();
            
            SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd"); 
            SimpleDateFormat inputFormat = new SimpleDateFormat("MM/dd/yyyy"); 
            

            if (rs.next()){
                fullNameField.setText(rs.getString("name"));
                String databaseDate = rs.getString("birthday"); 
                try{
                    Date date = dbFormat.parse(databaseDate);
                    String displayDate = inputFormat.format(date); 
                    birthdayField.setText(displayDate);
                } catch(ParseException e){
                    birthdayField.setText(databaseDate);
                }
                genderField.setText(rs.getString("gender"));
                ageField.setText(String.valueOf(rs.getInt("age")));
                addressField.setText(rs.getString("address"));
                emailField.setText(rs.getString("email"));
                contactField.setText(rs.getString("contactNo"));
            }else {
                JOptionPane.showMessageDialog(this, "Username: " + username + " was not found.");
            }
        }catch (SQLException e){
            System.err.println("Error: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }finally{
            try {
                if (rs != null) rs.close();
                if (st != null) st.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    private void loadDoctorsToCbBox() {
        String queryDoctorCb = "SELECT name, specialization FROM doctors";

        try (Connection con = getConnection(); PreparedStatement st = con.prepareStatement(queryDoctorCb)) {
            ResultSet rs = st.executeQuery();

            doctorComboBox.removeAllItems();
            
            doctorComboBox.addItem("Select a doctor");
            
            doctorComboBox.setEnabled(true);

            while(rs.next()){
                doctorComboBox.addItem(rs.getString("name") + " - " + rs.getString("specialization"));
            }

        } catch (SQLException ex){
            System.err.println("Error: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Error loading doctors: " + ex.getMessage());
        }
    }
    
    private void loadDisease(){
        String[] diseases = {"Select a disease", "Hypertension", "Cold", "Chickenpox", "Infection", "Anemia", "Kidney Disease", "Influenza", "Polio", "Gestational Diabetes", "Preeclamsia", "Others"};
        diseaseComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(diseases));
    }

    
    private void bookAppointment(String name, String birthday, String gender, int age, String address, String email, String contactNo, String username, String bloodType, String disease, String doctor, String apptDate, String apptTime) {
        //String docName = (String) doctorComboBox.getSelectedItem();
        //String tableName = "appointments_dr_" + doctorName.toLowerCase().replace(" ", "_"); 

        String query = "INSERT INTO appointments (name, birthday, gender, age, address, email, contactNo, username, bloodType, disease, doctor, appointment_date, appointment_time) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try(Connection con = getConnection(); PreparedStatement st = con.prepareStatement(query)) {
            st.setString(1, name);
            st.setString(2, birthday);
            st.setString(3, gender);
            st.setInt(4, age);
            st.setString(5, address);
            st.setString(6, email);
            st.setString(7, contactNo);
            st.setString(8, username);
            st.setString(9, bloodType);
            st.setString(10, disease);
            st.setString(11, doctor);
            st.setString(12, apptDate);
            st.setString(13, apptTime);

            st.executeUpdate();
            
            
            JOptionPane.showMessageDialog(this, "Appointment booked successfully!");
            
            bloodTypeField.setText("");
            diseaseComboBox.setSelectedIndex(0);
            doctorComboBox.setSelectedIndex(0);
            apptDateField.setText("");
            apptTimeComboBox.setSelectedIndex(0);
            
            
        } catch (SQLException ex) {
            System.err.println("Error: " + ex.getMessage());
        }
    }

    
    
    
    private String formatTime(String inputTime) throws ParseException {
        String[] timeFormats = {"hh:mma", "hh:mm"}; 
        SimpleDateFormat inputFormat;
        SimpleDateFormat outputFormat = new SimpleDateFormat("HH:mm:ss"); 

        for (String format : timeFormats) {
            try {
                inputFormat = new SimpleDateFormat(format);
                inputFormat.setLenient(false); 
                Date date = inputFormat.parse(inputTime);
                return outputFormat.format(date); 
            } catch (ParseException ignored) {
                
            }
        }
        throw new ParseException("Unparseable time: " + inputTime, 0);
    }

    private boolean isSlotAvailable(String doctor, String date, String time) {
        String query = "SELECT COUNT(*) FROM appointments WHERE doctor = ? AND appointment_date = ? AND appointment_time = ?";
        try (Connection con = getConnection(); PreparedStatement st = con.prepareStatement(query)) {
            st.setString(1, doctor);
            st.setString(2, date);
            st.setString(3, formatTime(time)); 
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) == 0; 
            }
        } catch (SQLException | ParseException ex) {
            JOptionPane.showMessageDialog(this, "Error checking slot: " + ex.getMessage());
        }
        return false;
    }

    private void refreshAvailableTimes(String selectedDate) {
        List<String> allTimes = Arrays.asList(
            "8:00AM", "8:30AM", "9:00AM", "9:30AM", "10:00AM", "10:30AM", 
            "11:00AM", "11:30AM", "1:00PM", "1:30PM", "2:00PM", "2:30PM", 
            "3:00PM", "3:30PM", "4:00PM", "4:30PM"
        );

        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("MM/dd/yyyy");
            SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd");
            Date parsedDate = inputFormat.parse(selectedDate);
            String formattedDate = dbFormat.format(parsedDate);

            String selectedDoctor = (String) doctorComboBox.getSelectedItem();
            if (selectedDoctor == null || selectedDoctor.equals("Select a doctor")) {
                return; 
            }

            List<String> bookedTimes = getBookedTimes(formattedDate, selectedDoctor);

            apptTimeComboBox.removeAllItems();
            apptTimeComboBox.addItem("Select Time");

            List<String> availableTimes = new ArrayList<>(allTimes);
            availableTimes.removeAll(bookedTimes); 

            for (String time : availableTimes) {
                apptTimeComboBox.addItem(time);
            }
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Please use MM/dd/yyyy.");
        }
    }



    private String convertTo24HourFormat(String time12Hour) throws ParseException {
        SimpleDateFormat inputFormat = new SimpleDateFormat("hh:mma");
        SimpleDateFormat outputFormat = new SimpleDateFormat("HH:mm:ss");
        Date date = inputFormat.parse(time12Hour);
        return outputFormat.format(date); 
    }
    
    private List<String> getBookedTimes(String appointmentDate, String doctor) {
        List<String> bookedTimes = new ArrayList<>();
        String query = "SELECT appointment_time FROM appointments WHERE appointment_date = ? AND doctor = ?";

        try (Connection con = getConnection(); PreparedStatement st = con.prepareStatement(query)) {
            st.setString(1, appointmentDate);
            st.setString(2, doctor);
            ResultSet rs = st.executeQuery();

            while (rs.next()) {
                bookedTimes.add(rs.getString("appointment_time"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error fetching booked times: " + e.getMessage());
        }
        return bookedTimes;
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
        jPanel2 = new javax.swing.JPanel();
        jLabelTitle = new javax.swing.JLabel();
        txtsignUpUsername = new javax.swing.JLabel();
        txtsignUpName = new javax.swing.JLabel();
        fullNameField = new javax.swing.JTextField();
        txtsignUpName1 = new javax.swing.JLabel();
        birthdayField = new javax.swing.JTextField();
        txtsignUpName3 = new javax.swing.JLabel();
        genderField = new javax.swing.JTextField();
        txtsignUpName4 = new javax.swing.JLabel();
        ageField = new javax.swing.JTextField();
        txtsignUpName2 = new javax.swing.JLabel();
        addressField = new javax.swing.JTextField();
        txtsignUpEmail = new javax.swing.JLabel();
        emailField = new javax.swing.JTextField();
        txtDesease = new javax.swing.JLabel();
        contactField = new javax.swing.JTextField();
        btnGoBack = new javax.swing.JButton();
        btnBookAppointment = new javax.swing.JButton();
        txtsignUpContact1 = new javax.swing.JLabel();
        txtBloodType1 = new javax.swing.JLabel();
        txtselectDoctor = new javax.swing.JLabel();
        txtADate = new javax.swing.JLabel();
        txtATime = new javax.swing.JLabel();
        bloodTypeField = new javax.swing.JTextField();
        apptDateField = new javax.swing.JTextField();
        apptTimeComboBox = new javax.swing.JComboBox<>();
        usernameComboBox = new javax.swing.JComboBox<>();
        doctorComboBox = new javax.swing.JComboBox<>();
        diseaseComboBox = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Clinic Appointment System - Make Appointment (Patient)");
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(245, 249, 252));
        jPanel1.setForeground(new java.awt.Color(255, 255, 255));

        jPanel2.setBackground(new java.awt.Color(0, 70, 118));
        jPanel2.setForeground(new java.awt.Color(102, 255, 153));

        jLabelTitle.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabelTitle.setForeground(new java.awt.Color(255, 255, 255));
        jLabelTitle.setText("Make Appointment");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(380, 380, 380)
                .addComponent(jLabelTitle)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabelTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 47, Short.MAX_VALUE)
                .addContainerGap())
        );

        txtsignUpUsername.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtsignUpUsername.setText("Username:");

        txtsignUpName.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtsignUpName.setText("Full Name:");

        fullNameField.setEditable(false);
        fullNameField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                fullNameFieldActionPerformed(evt);
            }
        });

        txtsignUpName1.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtsignUpName1.setText("Birthday:");

        birthdayField.setEditable(false);
        birthdayField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                birthdayFieldActionPerformed(evt);
            }
        });

        txtsignUpName3.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtsignUpName3.setText("Gender:");

        genderField.setEditable(false);
        genderField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                genderFieldActionPerformed(evt);
            }
        });

        txtsignUpName4.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtsignUpName4.setText("Age:");

        ageField.setEditable(false);
        ageField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ageFieldActionPerformed(evt);
            }
        });

        txtsignUpName2.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtsignUpName2.setText("Address:");

        addressField.setEditable(false);
        addressField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addressFieldActionPerformed(evt);
            }
        });

        txtsignUpEmail.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtsignUpEmail.setText("Email:");

        emailField.setEditable(false);
        emailField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                emailFieldActionPerformed(evt);
            }
        });

        txtDesease.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtDesease.setText("Disease/Reason:");

        contactField.setEditable(false);
        contactField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                contactFieldActionPerformed(evt);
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

        btnBookAppointment.setBackground(new java.awt.Color(0, 123, 138));
        btnBookAppointment.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        btnBookAppointment.setForeground(new java.awt.Color(255, 255, 255));
        btnBookAppointment.setText("Book Appointment");
        btnBookAppointment.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBookAppointmentActionPerformed(evt);
            }
        });

        txtsignUpContact1.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtsignUpContact1.setText("Contact No:");

        txtBloodType1.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtBloodType1.setText("Blood Type:");

        txtselectDoctor.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtselectDoctor.setText("Select doctor:");

        txtADate.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtADate.setText("Appointment Date:");

        txtATime.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txtATime.setText("Appointment Time:");

        apptDateField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                apptDateFieldFocusLost(evt);
            }
        });
        apptDateField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                apptDateFieldActionPerformed(evt);
            }
        });

        apptTimeComboBox.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                apptTimeComboBoxFocusLost(evt);
            }
        });
        apptTimeComboBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                apptTimeComboBoxActionPerformed(evt);
            }
        });

        usernameComboBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                usernameComboBoxActionPerformed(evt);
            }
        });

        doctorComboBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                doctorComboBoxActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(179, 179, 179)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(ageField, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(addressField, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(emailField, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(26, 26, 26)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(btnGoBack)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                            .addComponent(txtsignUpContact1)
                                            .addGap(28, 28, 28)
                                            .addComponent(contactField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addComponent(txtsignUpEmail)
                                        .addComponent(txtsignUpName2)
                                        .addComponent(txtsignUpName4)
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                            .addComponent(txtsignUpName3)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(genderField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                            .addComponent(txtsignUpName1)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(birthdayField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                                .addComponent(txtsignUpUsername)
                                                .addComponent(txtsignUpName))
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(fullNameField, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(usernameComboBox, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)))))))
                        .addGap(61, 61, 61)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtBloodType1)
                            .addComponent(txtselectDoctor)
                            .addComponent(txtADate)
                            .addComponent(txtATime)
                            .addComponent(txtDesease))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 56, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(apptDateField, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(apptTimeComboBox, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(bloodTypeField, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(doctorComboBox, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(diseaseComboBox, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(17, 17, 17))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnBookAppointment)))
                .addGap(46, 46, 46))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(36, 36, 36)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtsignUpUsername)
                            .addComponent(usernameComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtBloodType1, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                            .addComponent(bloodTypeField))))
                .addGap(10, 10, 10)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(txtDesease)
                        .addGap(1, 1, 1))
                    .addComponent(fullNameField)
                    .addComponent(txtsignUpName, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(diseaseComboBox))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(txtsignUpName1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(birthdayField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtselectDoctor, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(doctorComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtsignUpName3)
                            .addComponent(genderField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(apptDateField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(apptTimeComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(txtADate)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(ageField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtsignUpName4, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtATime, javax.swing.GroupLayout.Alignment.TRAILING))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(addressField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtsignUpName2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(emailField, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtsignUpEmail))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(contactField, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtsignUpContact1))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 69, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGoBack, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBookAppointment, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(22, 22, 22))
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

    private void addressFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addressFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_addressFieldActionPerformed

    private void ageFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ageFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ageFieldActionPerformed

    private void genderFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_genderFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_genderFieldActionPerformed

    private void birthdayFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_birthdayFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_birthdayFieldActionPerformed

    private void btnGoBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGoBackActionPerformed
        PatientPanel patPanel = new PatientPanel(loggedInUsername, loggedInDoctor);
        patPanel.setVisible(true);
        dispose();
    }//GEN-LAST:event_btnGoBackActionPerformed

    private void btnBookAppointmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBookAppointmentActionPerformed
        String name = fullNameField.getText();
    String birthday = birthdayField.getText();
    String gender = genderField.getText();
    String ageText = ageField.getText();
    String address = addressField.getText();
    String email = emailField.getText();
    String contactNo = contactField.getText();
    String username = (String) usernameComboBox.getSelectedItem();
    String bloodType = bloodTypeField.getText();
    String disease = (String) diseaseComboBox.getSelectedItem();
    String doctor = (String) doctorComboBox.getSelectedItem();
    String apptDate = apptDateField.getText();
    String apptTime = (String) apptTimeComboBox.getSelectedItem(); // e.g., "8:30AM"

    // Validate Input
    if (apptTime.equals("Select Time") || disease.equals("Select a disease") || doctor.equals("Select a doctor")) {
        JOptionPane.showMessageDialog(this, "Please complete all required fields.");
        return;
    }

    if (!bloodType.matches("^(A|B|AB|O)[+-]$")) {
        JOptionPane.showMessageDialog(this, "Invalid Blood Type. Use format: A+, O-, etc.");
        return;
    }

    try {
        // Convert Time to 24-Hour Format
        String formattedTime = convertTo24HourFormat(apptTime); // Converts "8:30AM" to "08:30:00"

        SimpleDateFormat inputFormat = new SimpleDateFormat("MM/dd/yyyy");
        SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd");

        Date parsedDate = inputFormat.parse(birthday);
        birthday = dbFormat.format(parsedDate);

        parsedDate = inputFormat.parse(apptDate);
        if (parsedDate.before(new Date())) {
            JOptionPane.showMessageDialog(this, "Appointment date cannot be in the past.");
            return;
        }
        apptDate = dbFormat.format(parsedDate);

        // Save to Database
        String query = "INSERT INTO appointments (name, birthday, gender, age, address, email, contactNo, username, bloodType, disease, doctor, appointment_date, appointment_time) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = getConnection(); PreparedStatement st = con.prepareStatement(query)) {
            st.setString(1, name);
            st.setString(2, birthday);
            st.setString(3, gender);
            st.setInt(4, Integer.parseInt(ageText));
            st.setString(5, address);
            st.setString(6, email);
            st.setString(7, contactNo);
            st.setString(8, username);
            st.setString(9, bloodType);
            st.setString(10, disease);
            st.setString(11, doctor);
            st.setString(12, apptDate);
            st.setString(13, formattedTime); // Insert formatted time

            st.executeUpdate();
            JOptionPane.showMessageDialog(this, "Appointment booked successfully!");

        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this, "This time slot is already booked for the selected doctor. Please choose another time.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error saving appointment: " + ex.getMessage());
        }
    } catch (ParseException e) {
        JOptionPane.showMessageDialog(this, "Invalid time format. Use format like 8:30AM or 9:30PM.");
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Invalid age format. Please enter a valid number for age.");
    }
    }//GEN-LAST:event_btnBookAppointmentActionPerformed

    private void contactFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_contactFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_contactFieldActionPerformed

    private void emailFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_emailFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_emailFieldActionPerformed

    private void fullNameFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_fullNameFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_fullNameFieldActionPerformed

    private void usernameComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_usernameComboBoxActionPerformed
        String selectedUser = (String) usernameComboBox.getSelectedItem();
        if(selectedUser != null){
            displayUserProfile(selectedUser);
        }
    }//GEN-LAST:event_usernameComboBoxActionPerformed

    private void doctorComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_doctorComboBoxActionPerformed
        String selectedDate = apptDateField.getText(); // Get the date from the text field
        if (!selectedDate.isEmpty()) {
            refreshAvailableTimes(selectedDate); // Refresh available times
        }
    }//GEN-LAST:event_doctorComboBoxActionPerformed

    private void apptTimeComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_apptTimeComboBoxActionPerformed
       
    }//GEN-LAST:event_apptTimeComboBoxActionPerformed

    private void apptTimeComboBoxFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_apptTimeComboBoxFocusLost
        
    }//GEN-LAST:event_apptTimeComboBoxFocusLost

    private void apptDateFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_apptDateFieldActionPerformed
        String selectedDate = apptDateField.getText(); // Get the date from the text field
        refreshAvailableTimes(selectedDate); // Refresh available times

    }//GEN-LAST:event_apptDateFieldActionPerformed

    private void apptDateFieldFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_apptDateFieldFocusLost
        // TODO add your handling code here:
    }//GEN-LAST:event_apptDateFieldFocusLost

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
            java.util.logging.Logger.getLogger(MakeAppointment.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(MakeAppointment.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(MakeAppointment.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MakeAppointment.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        String loggedInUsername = null;
        String loggedInDoctor = null;
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                new MakeAppointment(loggedInUsername, loggedInDoctor).setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField addressField;
    private javax.swing.JTextField ageField;
    private javax.swing.JTextField apptDateField;
    private javax.swing.JComboBox<String> apptTimeComboBox;
    private javax.swing.JTextField birthdayField;
    private javax.swing.JTextField bloodTypeField;
    private javax.swing.JButton btnBookAppointment;
    private javax.swing.JButton btnGoBack;
    private javax.swing.JTextField contactField;
    private javax.swing.JComboBox<String> diseaseComboBox;
    private javax.swing.JComboBox<String> doctorComboBox;
    private javax.swing.JTextField emailField;
    private javax.swing.JTextField fullNameField;
    private javax.swing.JTextField genderField;
    private javax.swing.JLabel jLabelTitle;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel txtADate;
    private javax.swing.JLabel txtATime;
    private javax.swing.JLabel txtBloodType1;
    private javax.swing.JLabel txtDesease;
    private javax.swing.JLabel txtselectDoctor;
    private javax.swing.JLabel txtsignUpContact1;
    private javax.swing.JLabel txtsignUpEmail;
    private javax.swing.JLabel txtsignUpName;
    private javax.swing.JLabel txtsignUpName1;
    private javax.swing.JLabel txtsignUpName2;
    private javax.swing.JLabel txtsignUpName3;
    private javax.swing.JLabel txtsignUpName4;
    private javax.swing.JLabel txtsignUpUsername;
    private javax.swing.JComboBox<String> usernameComboBox;
    // End of variables declaration//GEN-END:variables
}
