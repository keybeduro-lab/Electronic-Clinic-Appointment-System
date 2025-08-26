/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package AdminManagement;

import Admins.AdminPanel;
import Clinic.Clinic;
import com.mysql.cj.jdbc.PreparedStatementWrapper;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.sql.Statement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Vector;
import java.util.Date;


/**
 *
 * @author USER
 */
public class ManageReceptionist extends javax.swing.JFrame {

    /**
     * Creates new form ManageReceptionist
     */
    public ManageReceptionist() {
        initComponents();
        loadReceptionistToTable();
        receptionistListTable.addMouseListener(new java.awt.event.MouseAdapter(){
           public void mouseClicked(java.awt.event.MouseEvent evt){
               int selectedRow = receptionistListTable.getSelectedRow();
               if(selectedRow != -1){
                   fillUpFieldsFromTable(selectedRow);
               }
           } 
        });
    }
    
    private Connection getConnection() throws SQLException{
        String dbUrl = "jdbc:mysql://localhost:3306/clinic";
        String dbUser = "root";
        String dbPassword = "";
        
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
        }catch(ClassNotFoundException | SQLException e){
            System.err.println("Error: " + e.getMessage());
            throw new SQLException("Unable to connect to the database", e);
        }
    }
    
    private void loadReceptionistToTable(){
        String queryRecep = "SELECT * FROM receptionist";

        try (Connection con = getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(queryRecep)){

            DefaultTableModel modelRecep = (DefaultTableModel) receptionistListTable.getModel();
            modelRecep.setRowCount(0);

            SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd"); 
            SimpleDateFormat inputFormat = new SimpleDateFormat("MM/dd/yyyy"); 

            while(rs.next()){
                Vector<Object> row = new Vector<>();

                row.add(rs.getString("name"));

                String databaseDate = rs.getString("birthday"); 
                try{
                    Date date = dbFormat.parse(databaseDate);
                    String displayDate = inputFormat.format(date); 
                    row.add(displayDate); 
                } catch (ParseException e) {
                    row.add(databaseDate);
                }

                row.add(rs.getString("gender"));
                row.add(rs.getString("age"));
                row.add(rs.getString("address"));
                row.add(rs.getString("email"));
                row.add(rs.getString("contactNo"));
                row.add(rs.getString("username"));
                row.add(rs.getString("password"));

                modelRecep.addRow(row); 
            }

        }catch(SQLException ex) {
            System.err.println("Error loading receptionist: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Error loading receptionist. Please try again.");
        }
    }
    
    private void fillUpFieldsFromTable(int row){
        recNameField.setText(receptionistListTable.getValueAt(row, 0).toString());
        recBirthField.setText(receptionistListTable.getValueAt(row, 1).toString());
        recGenderField.setText(receptionistListTable.getValueAt(row, 2).toString());
        recAgeField.setText(receptionistListTable.getValueAt(row, 3).toString());
        recAddressField.setText(receptionistListTable.getValueAt(row, 4).toString());
        recEmailField.setText(receptionistListTable.getValueAt(row, 5).toString());
        recContactField.setText(receptionistListTable.getValueAt(row, 6).toString());
        recUsernameField.setText(receptionistListTable.getValueAt(row, 7).toString());
        recPasswordField.setText(receptionistListTable.getValueAt(row, 8).toString());
    }
    
    private void addReceptionist(String name, String birthday, String gender, int age, String address, String email, String contactNo, String username, String password){
        String queryAddRecep = "INSERT INTO receptionist (name, birthday, gender, age, address, email, contactNo, username, password) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(queryAddRecep)) {

            stmt.setString(1, name);
            stmt.setString(2, birthday);
            stmt.setString(3, gender);
            stmt.setInt(4, age);
            stmt.setString(5, address);
            stmt.setString(6, email);
            stmt.setString(7, contactNo);
            stmt.setString(8, username);
            stmt.setString(9, password);

            stmt.executeUpdate();
            
            JOptionPane.showMessageDialog(this, "Receptionist added successfully!");
            
            loadReceptionistToTable();

            recNameField.setText("");
            recBirthField.setText("");
            recGenderField.setText("");
            recAgeField.setText("");
            jlabel.setText("");
            recEmailField.setText("");
            recContactField.setText("");
            recUsernameField.setText("");
            recPasswordField.setText("");

            
            
        }catch(SQLException ex){
            
            if (ex.getSQLState().equals("23000")){ 
                if(ex.getMessage().contains("email")){
                    JOptionPane.showMessageDialog(this, "Error: The email is already in use. Please use a different email.");
                }else if(ex.getMessage().contains("username")){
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
    
    private void updateReceptionist(String name, String birthday, String gender, int age, String address, String email, String contactNo, String username, String password) {
        if(username == null || username.isEmpty()){
            JOptionPane.showMessageDialog(this, "Please select a receptionist to update.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Make changes to the receptionist's details?", "Confirm Update", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION){
            return;
        }

        String selectQuery = "SELECT id, name, birthday, gender, age, address, email, contactNo, username, password FROM receptionist WHERE username = ?";

        String updateQuery = "UPDATE receptionist SET name = ?, birthday = ?, gender = ?, age = ?, address = ?, email = ?, contactNo = ?, username = ?, password = ? WHERE id = ?";

        try (Connection conn = getConnection(); PreparedStatement selectStmt = conn.prepareStatement(selectQuery)) {

            selectStmt.setString(1, username); 
            ResultSet rs = selectStmt.executeQuery();

            if (rs.next()){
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

                if (name.equals(currentName) &&
                    birthday.equals(currentBirthday) &&
                    gender.equals(currentGender) &&
                    age == currentAge &&
                    address.equals(currentAddress) &&
                    email.equals(currentEmail) &&
                    contactNo.equals(currentContactNo) &&
                    username.equals(currentUsername) &&
                    password.equals(currentPassword)){
                    JOptionPane.showMessageDialog(this, "No changes were detected.");
                    return;
                }

                try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)){
                    updateStmt.setString(1, name);
                    updateStmt.setString(2, birthday);
                    updateStmt.setString(3, gender);
                    updateStmt.setInt(4, age);
                    updateStmt.setString(5, address);
                    updateStmt.setString(6, email);
                    updateStmt.setString(7, contactNo);
                    updateStmt.setString(8, username);
                    updateStmt.setString(9, password);
                    updateStmt.setInt(10, id); 

                    int rowsAffected = updateStmt.executeUpdate();

                    
                    if(rowsAffected > 0){
                        JOptionPane.showMessageDialog(this, "Receptionist updated successfully.");
                        loadReceptionistToTable();
                    } else {
                        JOptionPane.showMessageDialog(this, "No changes were made.");
                    }
                }
            } else{
                JOptionPane.showMessageDialog(this, "Receptionist not found in the database.");
            }
        }catch(SQLException e){
            
            System.err.println("Error updating receptionist: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error updating receptionist. Please try again.");
        }
    }

    
    

    
    private void loadReceptionistDetails(String username){
        String queryLoadRecep = "SELECT * FROM receptionist WHERE username = ?";
        
        try(Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(queryLoadRecep)){
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if(rs.next()){
                recNameField.setText(rs.getString("name"));
                recBirthField.setText(rs.getString("birthday"));
                recGenderField.setText(rs.getString("gender"));
                recAgeField.setText(String.valueOf(rs.getInt("age")));
                recAddressField.setText(rs.getString("address"));
                recEmailField.setText(rs.getString("email"));
                recContactField.setText(rs.getString("contactNo"));
                recUsernameField.setText(rs.getString("username"));
                recPasswordField.setText(rs.getString("password"));
            }else{
                JOptionPane.showMessageDialog(this, "Receptionist not found.");
            }
        }catch(SQLException e){
            System.err.println("Error loading receptionist details: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error loading receptionist details. Please try again.");
        }
    }
    
    private void deleteReceptionist(String username){
        
        if(username == null || username.isEmpty()){
            JOptionPane.showMessageDialog(this, "Please select a receptionist to delete.");
            return;
        }
        
        String recepName = recNameField.getText();
        
        int option = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete Receptionist " + recepName + "?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        
        if(option != JOptionPane.YES_OPTION){
            return;
        }
        
        String queryDeleteRecep = "DELETE from receptionist WHERE username = ?";
        
        try(Connection co = getConnection(); PreparedStatement st = co.prepareStatement(queryDeleteRecep)){
            
            st.setString(1, username);
            
            int rowsAffected = st.executeUpdate();
            
            if(rowsAffected > 0){
                JOptionPane.showMessageDialog(this, "Doctor deleted successfully!");
                
                loadReceptionistToTable();
                
                recNameField.setText("");
                recBirthField.setText("");
                recGenderField.setText("");
                recAgeField.setText("");
                jlabel.setText("");
                recEmailField.setText("");
                recContactField.setText("");
                recUsernameField.setText("");
                recPasswordField.setText("");
                
                
            }else{
                JOptionPane.showMessageDialog(this, "No receptionist was deleted. Please try again.");
            }
        }catch(SQLException e){
            
            System.err.println("Error deleting receptionist: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error deleting receptionist. Please try again.");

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
        recNameField = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        receptionistListTable = new javax.swing.JTable();
        jLabel3 = new javax.swing.JLabel();
        recBirthField = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        recGenderField = new javax.swing.JTextField();
        jlabel = new javax.swing.JLabel();
        recAddressField = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        recEmailField = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        recContactField = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        recUsernameField = new javax.swing.JTextField();
        jPanel3 = new javax.swing.JPanel();
        btnAddReceptionist = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        btnUpdateReceptionist = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        btndeleteReceptionist = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        recJoinedField = new javax.swing.JLabel();
        recAgeField = new javax.swing.JTextField();
        recPasswordField = new javax.swing.JTextField();
        btnGoBack = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Clinic Appointment System - Manage Receptionist (Admin)");
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(245, 249, 252));

        jPanel2.setBackground(new java.awt.Color(0, 70, 118));

        jLabelTitle2.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        jLabelTitle2.setForeground(new java.awt.Color(255, 255, 255));
        jLabelTitle2.setText("Manage Receptionist");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabelTitle2)
                .addGap(343, 343, 343))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabelTitle2)
                .addContainerGap())
        );

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 70, 118));
        jLabel1.setText("Manage Receptionist");

        recNameField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                recNameFieldActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel2.setText("Receptionist Name:");

        jScrollPane1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        receptionistListTable.setModel(new javax.swing.table.DefaultTableModel(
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
        receptionistListTable.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(receptionistListTable);

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel3.setText("Birthday:");

        recBirthField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                recBirthFieldActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel4.setText("Gender:");

        recGenderField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                recGenderFieldActionPerformed(evt);
            }
        });

        jlabel.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jlabel.setText("Address:");

        recAddressField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                recAddressFieldActionPerformed(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel6.setText("Email Address:");

        recEmailField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                recEmailFieldActionPerformed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel7.setText("Contact No:");

        recContactField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                recContactFieldActionPerformed(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel8.setText("Username:");

        jLabel9.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel9.setText("Password:");

        recUsernameField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                recUsernameFieldActionPerformed(evt);
            }
        });

        jPanel3.setBackground(new java.awt.Color(0, 123, 138));

        btnAddReceptionist.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnAddReceptionist.setForeground(new java.awt.Color(255, 255, 255));
        btnAddReceptionist.setText(" Add Reception");
        btnAddReceptionist.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAddReceptionist.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnAddReceptionist.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnAddReceptionistMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnAddReceptionist, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnAddReceptionist, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel4.setBackground(new java.awt.Color(51, 204, 0));

        btnUpdateReceptionist.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnUpdateReceptionist.setForeground(new java.awt.Color(255, 255, 255));
        btnUpdateReceptionist.setText("Update Receptionist");
        btnUpdateReceptionist.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnUpdateReceptionist.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnUpdateReceptionistMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnUpdateReceptionist, javax.swing.GroupLayout.DEFAULT_SIZE, 164, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnUpdateReceptionist, javax.swing.GroupLayout.DEFAULT_SIZE, 33, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel5.setBackground(new java.awt.Color(255, 0, 0));

        btndeleteReceptionist.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btndeleteReceptionist.setForeground(new java.awt.Color(255, 255, 255));
        btndeleteReceptionist.setText("Delete Receptionist");
        btndeleteReceptionist.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btndeleteReceptionist.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btndeleteReceptionistMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btndeleteReceptionist)
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btndeleteReceptionist, javax.swing.GroupLayout.DEFAULT_SIZE, 33, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(0, 70, 118));
        jLabel10.setText("Receptionist List");

        recJoinedField.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        recJoinedField.setText("Age:");

        recAgeField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                recAgeFieldActionPerformed(evt);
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
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(0, 417, Short.MAX_VALUE)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(35, 35, 35)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(35, 35, 35)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(40, 40, 40))
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnGoBack)
                    .addComponent(jLabel10)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 941, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(recNameField, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jlabel)
                            .addComponent(jLabel8))
                        .addGap(72, 72, 72)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(recAddressField, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(recUsernameField, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(33, 33, 33)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel6)
                                    .addComponent(jLabel9))
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                        .addGap(6, 6, 6)
                                        .addComponent(recEmailField, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(recPasswordField, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(recBirthField, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                            .addComponent(jLabel3))
                        .addGap(37, 37, 37)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel7)
                            .addComponent(recJoinedField)
                            .addComponent(jLabel4))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(recGenderField, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(recContactField, javax.swing.GroupLayout.DEFAULT_SIZE, 90, Short.MAX_VALUE)
                                .addComponent(recAgeField)))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(recNameField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3)
                    .addComponent(recBirthField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(recGenderField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jlabel)
                    .addComponent(recAddressField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6)
                    .addComponent(recEmailField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7)
                    .addComponent(recContactField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(recAgeField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(recJoinedField)
                    .addComponent(jLabel8)
                    .addComponent(jLabel9)
                    .addComponent(recPasswordField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(recUsernameField, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)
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

    private void btnGoBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGoBackActionPerformed
        AdminPanel adminPanel = new AdminPanel();
        adminPanel.setVisible(true);
        dispose();
    }//GEN-LAST:event_btnGoBackActionPerformed

    private void recNameFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_recNameFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_recNameFieldActionPerformed

    private void recBirthFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_recBirthFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_recBirthFieldActionPerformed

    private void recGenderFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_recGenderFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_recGenderFieldActionPerformed

    private void recAddressFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_recAddressFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_recAddressFieldActionPerformed

    private void recEmailFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_recEmailFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_recEmailFieldActionPerformed

    private void recContactFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_recContactFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_recContactFieldActionPerformed

    private void recUsernameFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_recUsernameFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_recUsernameFieldActionPerformed

    private void btnAddReceptionistMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAddReceptionistMouseClicked
        String name = recNameField.getText();
        String birthday = recBirthField.getText();  
        String gender = recGenderField.getText();
        String ageText = recAgeField.getText();
        String address = recAddressField.getText();
        String email = recEmailField.getText();
        String contactNo = recContactField.getText();
        String username = recUsernameField.getText();
        String password = recPasswordField.getText();

        if(name.isEmpty() || birthday.isEmpty() || gender.isEmpty() || ageText.isEmpty() || address.isEmpty() || email.isEmpty() || contactNo.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all the requirements.");
            return;
        }

        SimpleDateFormat inputFormat = new SimpleDateFormat("MM/dd/yyyy");
        inputFormat.setLenient(false);
        SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd");
        try{
            Date parsedDate = inputFormat.parse(birthday);
            birthday = dbFormat.format(parsedDate); 
        } catch(ParseException e){
            JOptionPane.showMessageDialog(this, "Invalid birthday format! Please use MM/DD/YYYY.");
            return;
        }

        int age;
        try{
            age = Integer.parseInt(ageText);
            if (age <= 0) {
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

        addReceptionist(name, birthday, gender, age, address, email, contactNo, username, password);

    }//GEN-LAST:event_btnAddReceptionistMouseClicked

    private void btnUpdateReceptionistMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnUpdateReceptionistMouseClicked
        try {
            
             String name = recNameField.getText().trim();
            String birthday = recBirthField.getText().trim();
            String gender = recGenderField.getText().trim();
            String ageText = recAgeField.getText().trim();
            String address = recAddressField.getText().trim();
            String email = recEmailField.getText().trim();
            String contactNo = recContactField.getText().trim();
            String username = recUsernameField.getText().trim();
            String password = recPasswordField.getText().trim();

            if (name.isEmpty() || birthday.isEmpty() || gender.isEmpty() || ageText.isEmpty() || address.isEmpty() || email.isEmpty() || contactNo.isEmpty() || username.isEmpty() || password.isEmpty()) {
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
            
            updateReceptionist(name, birthday, gender, age, address, email, contactNo, username, password);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "An unexpected error occurred: " + ex.getMessage());
        }
    }//GEN-LAST:event_btnUpdateReceptionistMouseClicked

    private void btndeleteReceptionistMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btndeleteReceptionistMouseClicked
        try{
            String username = recUsernameField.getText();
            deleteReceptionist(username);
        } catch(NumberFormatException e){
            JOptionPane.showMessageDialog(this, "Invalid receptionist username.");
        }
    }//GEN-LAST:event_btndeleteReceptionistMouseClicked

    private void recAgeFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_recAgeFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_recAgeFieldActionPerformed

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
            java.util.logging.Logger.getLogger(ManageReceptionist.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ManageReceptionist.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ManageReceptionist.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ManageReceptionist.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ManageReceptionist().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel btnAddReceptionist;
    private javax.swing.JButton btnGoBack;
    private javax.swing.JLabel btnUpdateReceptionist;
    private javax.swing.JLabel btndeleteReceptionist;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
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
    private javax.swing.JLabel jlabel;
    private javax.swing.JTextField recAddressField;
    private javax.swing.JTextField recAgeField;
    private javax.swing.JTextField recBirthField;
    private javax.swing.JTextField recContactField;
    private javax.swing.JTextField recEmailField;
    private javax.swing.JTextField recGenderField;
    private javax.swing.JLabel recJoinedField;
    private javax.swing.JTextField recNameField;
    private javax.swing.JTextField recPasswordField;
    private javax.swing.JTextField recUsernameField;
    private javax.swing.JTable receptionistListTable;
    // End of variables declaration//GEN-END:variables
}
