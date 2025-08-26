/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package AdminManagement;

import Admins.AdminPanel;
import Clinic.Clinic;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Vector;
import javax.swing.table.DefaultTableModel;
import java.sql.Statement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;

/**
 *
 * @author USER
 */
public class ManageDoctor extends javax.swing.JFrame {

    /**
     * Creates new form ManageDoctor
     */
    public ManageDoctor() {
        initComponents();
        loadDoctorsToTable(); 
        doctorListTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int selectedRow = doctorListTable.getSelectedRow();
                if (selectedRow != -1) {
                    fillFieldsFromTable(selectedRow);
                }
            }
        });
    }
    
    private String originalPassword; 

    private Connection getConnection() throws SQLException {
        String dbUrl = "jdbc:mysql://localhost:3306/clinic"; 
        String dbUser = "root"; 
        String dbPassword = "";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Error: " + e.getMessage());
            throw new SQLException("Unable to connect to the database", e);
        }
    }

    private void loadDoctorsToTable(){
        String docquery = "SELECT * FROM doctors";

        try (Connection con = getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(docquery)){

            DefaultTableModel modelDoc = (DefaultTableModel) doctorListTable.getModel();
            modelDoc.setRowCount(0); 

            while(rs.next()){
                Vector<Object> row = new Vector<>();
                
                row.add(rs.getInt("doctorID"));
                row.add(rs.getString("name"));
                row.add(rs.getString("gender"));
                row.add(rs.getString("address"));
                row.add(rs.getString("specialization"));
                row.add(rs.getString("contactNo"));
                row.add(rs.getString("username"));
                row.add(rs.getString("password"));
                
                
                
                modelDoc.addRow(row);
            }

        } catch (SQLException e){
            
            System.err.println("Error loading doctors: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error loading doctors. Please try again.");
        }
    }

    private void fillFieldsFromTable(int row){
        docIdField.setText(doctorListTable.getValueAt(row, 0).toString());
        DocNameField.setText(doctorListTable.getValueAt(row, 1).toString());
        docGenderField.setText(doctorListTable.getValueAt(row, 2).toString());
        docAddressField.setText(doctorListTable.getValueAt(row, 3).toString());
        docSpecializeField.setText(doctorListTable.getValueAt(row, 4).toString());
        docContactField.setText(doctorListTable.getValueAt(row, 5).toString());
        docUsernameField.setText(doctorListTable.getValueAt(row, 6).toString());
        docPasswordField.setText(doctorListTable.getValueAt(row, 7).toString());
    }
    
    private void addDoctor(int doctorID, String name, String gender, String address, String specialization, String contactNo, String username, String password){
        String queryInsDoc = "INSERT INTO doctors (doctorID, name, gender, address, specialization, contactNo, username, password) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = getConnection(); PreparedStatement st = con.prepareStatement(queryInsDoc)) {

            st.setInt(1, doctorID);  
            st.setString(2, name);
            st.setString(3, gender);
            st.setString(4, address);
            st.setString(5, specialization);
            st.setString(6, contactNo);
            st.setString(7, username);
            st.setString(8, password);  

            st.executeUpdate();
            JOptionPane.showMessageDialog(this, "Doctor added successfully!");
            loadDoctorsToTable(); 




            docIdField.setText("");
            DocNameField.setText("");
            docGenderField.setText("");
            docAddressField.setText("");
            docSpecializeField.setText("");
            docContactField.setText("");
            docUsernameField.setText("");
            docPasswordField.setText("");

            }catch(SQLException e){
            JOptionPane.showMessageDialog(this, "Error adding doctor. Username is already taken.");
            }
    }

    private void updateDoctor(int doctorID, String name, String gender, String address, String specialization, String contactNo, String username, String password){
        if(doctorID == 0){
            JOptionPane.showMessageDialog(this, "Please select a doctor to update.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Make changes to the doctor's details?", "Confirm Update", JOptionPane.YES_NO_OPTION);
        if(confirm != JOptionPane.YES_OPTION){
            return;
        }

        String selectQuery = "SELECT name, gender, address, specialization, contactNo, username, password FROM doctors WHERE doctorID = ?";

        String updateQuery = "UPDATE doctors SET name = ?, gender = ?, address = ?, specialization = ?, contactNo = ?, username = ?, password = ? WHERE doctorID = ?";

        try(Connection con = getConnection(); PreparedStatement selectSt = con.prepareStatement(selectQuery)) {

            selectSt.setInt(1, doctorID);
            ResultSet rs = selectSt.executeQuery();

            if (rs.next()) {
                String currentName = rs.getString("name");
                String currentGender = rs.getString("gender");
                String currentAddress = rs.getString("address");
                String currentSpecialization = rs.getString("specialization");
                String currentContactNo = rs.getString("contactNo");
                String currentUsername = rs.getString("username");
                String currentPassword = rs.getString("password");

                if(name.equals(currentName) && gender.equals(currentGender) && address.equals(currentAddress) && specialization.equals(currentSpecialization) && contactNo.equals(currentContactNo) && username.equals(currentUsername) && password.equals(currentPassword)){


                    JOptionPane.showMessageDialog(this, "No changes were detected.");
                    return; 
                }
            } else{
                JOptionPane.showMessageDialog(this, "Doctor not found.");
                    return;
            }

            try(PreparedStatement updateSt = con.prepareStatement(updateQuery)){
                
                updateSt.setString(1, name);
                updateSt.setString(2, gender);
                updateSt.setString(3, address);
                updateSt.setString(4, specialization);
                updateSt.setString(5, contactNo);
                updateSt.setString(6, username);
                updateSt.setString(7, password); 
                updateSt.setInt(8, doctorID);

                int rowsAffected = updateSt.executeUpdate();

                if(rowsAffected > 0){
                    JOptionPane.showMessageDialog(this, "Doctor updated successfully!");

                    loadDoctorsToTable(); 
                }else{

                    JOptionPane.showMessageDialog(this, "No changes were made.");
                }
            }

        }catch(SQLException e){


            System.err.println("Error updating doctor: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error updating doctor. Please try again.");
            }
}

    //Currently hindi pa nagagamit:
    private void loadDoctorDetails(int doctorID) {
        String queryLoadDoctors = "SELECT * FROM doctors WHERE doctorID = ?";

        try(Connection con = getConnection(); PreparedStatement st = con.prepareStatement(queryLoadDoctors)){

            st.setInt(1, doctorID);
            
            ResultSet rs = st.executeQuery();

            if(rs.next()){
                DocNameField.setText(rs.getString("name"));
                docGenderField.setText(rs.getString("gender"));
                docAddressField.setText(rs.getString("address"));
                
                docSpecializeField.setText(rs.getString("specialization"));
                docContactField.setText(rs.getString("contactNo"));
                docUsernameField.setText(rs.getString("username"));

                docPasswordField.setText(rs.getString("password")); 

            } else {
                JOptionPane.showMessageDialog(this, "Doctor not found.");
            }

        } catch(SQLException e){
            System.err.println("Error loading doctor details: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error loading doctor details. Please try again.");
        }
    }

    private void deleteDoctor(int doctorID){
        if(doctorID == 0){ 
            JOptionPane.showMessageDialog(this, "Please select a doctor to delete.");
            return;
        }

        String doctorName = DocNameField.getText();

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete Dr. " + doctorName + "?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if(confirm != JOptionPane.YES_OPTION){
            return; 
        }

        //para ma delete ang doctor: DELETE
        String queryDelete = "DELETE FROM doctors WHERE doctorID = ?";

        try(Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(queryDelete)) {

            stmt.setInt(1, doctorID); 

            int rowsAffected = stmt.executeUpdate(); 

            if(rowsAffected > 0){
                JOptionPane.showMessageDialog(this, "Doctor deleted successfully!");
                loadDoctorsToTable(); 
                
                //para ma clear ang fields txt
                docIdField.setText("");
                DocNameField.setText("");
                docGenderField.setText("");
                docAddressField.setText("");
                docSpecializeField.setText("");
                docContactField.setText("");
                docUsernameField.setText("");
                docPasswordField.setText("");
                }else{
                
                    JOptionPane.showMessageDialog(this, "No doctor was deleted. Please try again.");
                }

            } catch (SQLException e) {
                System.err.println("Error deleting doctor: " + e.getMessage());
                JOptionPane.showMessageDialog(this, "Error deleting doctor. Please try again.");
            }
    }

    
    
    //Not in used
    private int generateNewDoctorID(){
        String query = "SELECT MAX(doctorID) FROM doctors";

        try(Connection con = getConnection(); Statement stm = con.createStatement(); ResultSet rs = stm.executeQuery(query)) {

                if (rs.next()) {
                return rs.getInt(1) + 1;  
                } else {
                return 1001;
                
                }
            }catch(SQLException e){
                System.err.println("Error generating doctor ID: " + e.getMessage());
                return -1; 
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
        jPanel2 = new javax.swing.JPanel();
        jLabelTitle2 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        DocNameField = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        doctorListTable = new javax.swing.JTable();
        jLabel3 = new javax.swing.JLabel();
        docIdField = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        docGenderField = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        docAddressField = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        docSpecializeField = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        docContactField = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        docUsernameField = new javax.swing.JTextField();
        jPanel3 = new javax.swing.JPanel();
        btnAddDoctor = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        btnUpdateDoctor = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        btndeleteDoctor = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        docPasswordField = new javax.swing.JTextField();
        btnGoBack = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Clinic Appointment System - Manage Doctors (Admin)");
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(245, 249, 252));

        jPanel2.setBackground(new java.awt.Color(0, 70, 118));

        jLabelTitle2.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        jLabelTitle2.setForeground(new java.awt.Color(255, 255, 255));
        jLabelTitle2.setText("Manage Doctors");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabelTitle2)
                .addGap(372, 372, 372))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(9, Short.MAX_VALUE)
                .addComponent(jLabelTitle2)
                .addContainerGap())
        );

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 70, 118));
        jLabel1.setText("Manage Doctors");

        DocNameField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DocNameFieldActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel2.setText("Doctor Name:");

        jScrollPane1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        doctorListTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Doctor ID", "Name", "Gender", "Address", "Specialization", "Contact No.", "Username", "Password"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        doctorListTable.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(doctorListTable);

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel3.setText("Doctor ID:");

        docIdField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                docIdFieldActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel4.setText("Doctor Gender:");

        docGenderField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                docGenderFieldActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel5.setText("Address:");

        docAddressField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                docAddressFieldActionPerformed(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel6.setText("Specialization:");

        docSpecializeField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                docSpecializeFieldActionPerformed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel7.setText("Contact No:");

        docContactField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                docContactFieldActionPerformed(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel8.setText("Doctor Username:");

        jLabel9.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel9.setText("Doctor Password:");

        docUsernameField.setPreferredSize(new java.awt.Dimension(64, 25));
        docUsernameField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                docUsernameFieldActionPerformed(evt);
            }
        });

        jPanel3.setBackground(new java.awt.Color(0, 123, 138));

        btnAddDoctor.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnAddDoctor.setForeground(new java.awt.Color(255, 255, 255));
        btnAddDoctor.setText("Add Doctor");
        btnAddDoctor.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAddDoctor.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnAddDoctorMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(29, Short.MAX_VALUE)
                .addComponent(btnAddDoctor)
                .addGap(27, 27, 27))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnAddDoctor, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel4.setBackground(new java.awt.Color(51, 204, 0));

        btnUpdateDoctor.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnUpdateDoctor.setForeground(new java.awt.Color(255, 255, 255));
        btnUpdateDoctor.setText("Update Doctor");
        btnUpdateDoctor.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnUpdateDoctor.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnUpdateDoctorMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(btnUpdateDoctor)
                .addContainerGap(17, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnUpdateDoctor, javax.swing.GroupLayout.DEFAULT_SIZE, 33, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel5.setBackground(new java.awt.Color(255, 0, 0));

        btndeleteDoctor.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btndeleteDoctor.setForeground(new java.awt.Color(255, 255, 255));
        btndeleteDoctor.setText("Delete Doctor");
        btndeleteDoctor.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btndeleteDoctor.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btndeleteDoctorMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(btndeleteDoctor)
                .addContainerGap(16, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btndeleteDoctor, javax.swing.GroupLayout.DEFAULT_SIZE, 33, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(0, 70, 118));
        jLabel10.setText("Doctor List");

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
                .addGap(23, 23, 23)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5)
                            .addComponent(jLabel2))
                        .addGap(42, 42, 42)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(DocNameField, javax.swing.GroupLayout.DEFAULT_SIZE, 201, Short.MAX_VALUE)
                            .addComponent(docAddressField))
                        .addGap(42, 42, 42)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6)
                            .addComponent(jLabel3))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel4)
                            .addComponent(jLabel7))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(docContactField)
                            .addComponent(docGenderField, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(37, 37, 37))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnGoBack)
                        .addGap(61, 61, 61))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(374, 374, 374)
                                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(33, 33, 33)
                                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(28, 28, 28)
                                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel8)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(docUsernameField, javax.swing.GroupLayout.PREFERRED_SIZE, 201, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(42, 42, 42)
                                .addComponent(jLabel9)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(docSpecializeField, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(docPasswordField, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(docIdField, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(jLabel10)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 935, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 22, Short.MAX_VALUE))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(DocNameField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3)
                    .addComponent(docIdField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(docGenderField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(docAddressField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6)
                    .addComponent(docSpecializeField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7)
                    .addComponent(docContactField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(jLabel8)
                    .addComponent(docPasswordField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(docUsernameField, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(4, 4, 4)
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 215, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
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

    private void DocNameFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DocNameFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_DocNameFieldActionPerformed

    private void docIdFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_docIdFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_docIdFieldActionPerformed

    private void docGenderFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_docGenderFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_docGenderFieldActionPerformed

    private void docAddressFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_docAddressFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_docAddressFieldActionPerformed

    private void docSpecializeFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_docSpecializeFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_docSpecializeFieldActionPerformed

    private void docContactFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_docContactFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_docContactFieldActionPerformed

    private void docUsernameFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_docUsernameFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_docUsernameFieldActionPerformed

    private void btnAddDoctorMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAddDoctorMouseClicked
        
        String name = DocNameField.getText();
        String gender = docGenderField.getText();
        String address = docAddressField.getText();
        String specialization = docSpecializeField.getText();
        String contactNo = docContactField.getText();
        String username = docUsernameField.getText();
        String password = docPasswordField.getText();
    
        //walang use
        int newDoctorID = generateNewDoctorID();
        
        
        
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

        if(!contactNo.matches("^(09|\\+639)\\d{9}$")){
            JOptionPane.showMessageDialog(this, "Invalid Contact Number:! Please enter a valid Philippine number (ex: 09XXXXXXXXX or +639XXXXXXXXX).");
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

        if(name.isEmpty() || gender.isEmpty() || address.isEmpty() || specialization.isEmpty() || contactNo.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all the requirements.");
        }else if(newDoctorID == -1){
            JOptionPane.showMessageDialog(this, "Error generating new doctor ID.");
        }else{
            addDoctor(newDoctorID, name, gender, address, specialization, contactNo, username, password);
        }
    }//GEN-LAST:event_btnAddDoctorMouseClicked

    private void btnUpdateDoctorMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnUpdateDoctorMouseClicked
        try{
            
            int doctorID = Integer.parseInt(docIdField.getText());
            String name = DocNameField.getText();
            String gender = docGenderField.getText();
            String address = docAddressField.getText();
            String specialization = docSpecializeField.getText();
            String contactNo = docContactField.getText();
            String username = docUsernameField.getText();
            String password = docPasswordField.getText();
            
            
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

            if(!contactNo.matches("^(09|\\+639)\\d{9}$")){
                JOptionPane.showMessageDialog(this, "Invalid Contact Number:! Please enter a valid Philippine number (ex: 09XXXXXXXXX or +639XXXXXXXXX).");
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
            

            if (name.isEmpty() || gender.isEmpty() || address.isEmpty() || specialization.isEmpty() ||
                    contactNo.isEmpty() || username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            } else {
                updateDoctor(doctorID, name, gender, address, specialization, contactNo, username, password);
            }
        }catch(NumberFormatException e){
            JOptionPane.showMessageDialog(this, "Please select a doctor to update.");
        }
    }//GEN-LAST:event_btnUpdateDoctorMouseClicked

    private void btndeleteDoctorMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btndeleteDoctorMouseClicked
        try{
            int doctorID = Integer.parseInt(docIdField.getText());
            deleteDoctor(doctorID);
            
        }catch(NumberFormatException e){
            JOptionPane.showMessageDialog(this, "Invalid Doctor ID!");
        }
    }//GEN-LAST:event_btndeleteDoctorMouseClicked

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
            java.util.logging.Logger.getLogger(ManageDoctor.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ManageDoctor.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ManageDoctor.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ManageDoctor.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ManageDoctor().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField DocNameField;
    private javax.swing.JLabel btnAddDoctor;
    private javax.swing.JButton btnGoBack;
    private javax.swing.JLabel btnUpdateDoctor;
    private javax.swing.JLabel btndeleteDoctor;
    private javax.swing.JTextField docAddressField;
    private javax.swing.JTextField docContactField;
    private javax.swing.JTextField docGenderField;
    private javax.swing.JTextField docIdField;
    private javax.swing.JTextField docPasswordField;
    private javax.swing.JTextField docSpecializeField;
    private javax.swing.JTextField docUsernameField;
    private javax.swing.JTable doctorListTable;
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
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
