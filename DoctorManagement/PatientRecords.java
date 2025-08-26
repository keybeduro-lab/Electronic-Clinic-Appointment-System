/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package DoctorManagement;

import Admins.DoctorPanel;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import javax.swing.ImageIcon;

/**
 *
 * @author USER
 */
public class PatientRecords extends javax.swing.JFrame {
    private String loggedInDoctor;
    /**
     * Creates new form PatientRecords
     */
    public PatientRecords() {
        initComponents();
        ImageIcon ic = new ImageIcon(getClass().getResource("/Images/clinic2.png"));
        this.setIconImage(ic.getImage());
        
        patientRecordsToTable();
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
    
    
    private void patientRecordsToTable(){
        String queryPatRecord = "SELECT * FROM check_up";

        try(Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(queryPatRecord)) {

            DefaultTableModel modelPatRecord = (DefaultTableModel) patientRecordTable.getModel();
            modelPatRecord.setRowCount(0);

            SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd"); 
            SimpleDateFormat inputFormat = new SimpleDateFormat("MM/dd/yyyy"); 

            while(rs.next()){
                
                Vector<Object> row = new Vector<>();

                row.add(rs.getInt("id"));  
                row.add(rs.getString("name"));

                String databaseDate = rs.getString("date"); 
                try{
                    Date date = dbFormat.parse(databaseDate);
                    String displayDate = inputFormat.format(date); 
                    row.add(displayDate); 
                }catch (ParseException e)    {
                    row.add(databaseDate);
                }
                    row.add(rs.getString("guardian"));               
                    row.add(rs.getString("disease"));                  
                    row.add(rs.getString("prescription"));              
                    row.add(rs.getString("symptom"));       
                    row.add(rs.getString("laboratory"));            
                    row.add(rs.getString("dosage"));             
                    row.add(rs.getString("pulse"));              
                    row.add(rs.getString("bp"));           
                    row.add(rs.getString("temp"));             
                    row.add(rs.getString("remarks"));  
                
                    
                modelPatRecord.addRow(row); 
            }

        }catch(java.sql.SQLException ex){
            System.err.println("Error loading patient records: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Error loading patient record. Please try again.");
        }
    }
    
    private void searchPatient(String searchTerm){
        String querySearchPat = "SELECT * FROM check_up WHERE name LIKE ?";  

        try (Connection con = getConnection(); PreparedStatement st = con.prepareStatement(querySearchPat)) {
            st.setString(1, "%" + searchTerm + "%");  

            try (ResultSet rs = st.executeQuery()) {
                DefaultTableModel modelSearchRecord = (DefaultTableModel) patientRecordTable.getModel();
                modelSearchRecord.setRowCount(0);  

                SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd"); 
                SimpleDateFormat inputFormat = new SimpleDateFormat("MM/dd/yyyy"); 

                while (rs.next()){

                    //..
                    Vector<Object> row = new Vector<>();

                    row.add(rs.getInt("id"));
                    row.add(rs.getString("name"));

                    String dbDate = rs.getString("date");
                    try{
                        Date date = dbFormat.parse(dbDate);

                        String displayDate = inputFormat.format(date);
                        row.add(displayDate);
                    } catch(ParseException e){

                        row.add(dbDate);
                    }

                    row.add(rs.getString("guardian"));
                    row.add(rs.getString("disease"));
                    row.add(rs.getString("prescription"));
                    row.add(rs.getString("symptom"));
                    row.add(rs.getString("laboratory"));
                    row.add(rs.getString("dosage"));
                    row.add(rs.getString("pulse"));
                    row.add(rs.getString("bp"));
                    row.add(rs.getString("temp"));
                    row.add(rs.getString("remarks"));



                    modelSearchRecord.addRow(row);
                }
            }

        } catch (java.sql.SQLException ex){

            System.err.println("Error searching patient: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Error searching for patient. Please try again.");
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
        jScrollPane1 = new javax.swing.JScrollPane();
        patientRecordTable = new javax.swing.JTable();
        searchTextField = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        searchButton = new javax.swing.JButton();
        btnGoBack = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Clinic Appointment System - Patient Records (Doctor)");
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(245, 249, 252));

        jPanel2.setBackground(new java.awt.Color(0, 70, 118));

        jLabelTitle2.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        jLabelTitle2.setForeground(new java.awt.Color(255, 255, 255));
        jLabelTitle2.setText("Patient Record");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabelTitle2)
                .addGap(384, 384, 384))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabelTitle2)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        patientRecordTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Appointment Id", "Full Name", "Date", "Guardian", "Disease", "Prescription", "Symptom/s", "Laboratory test", "Dosage", "Pulse", "Bp", "Temp", "Remarks"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane1.setViewportView(patientRecordTable);

        searchTextField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchTextFieldActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jLabel4.setText("Search patient:");

        searchButton.setBackground(new java.awt.Color(0, 123, 138));
        searchButton.setForeground(new java.awt.Color(255, 255, 255));
        searchButton.setText("Search");
        searchButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchButtonActionPerformed(evt);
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

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(495, 495, 495)
                        .addComponent(jLabel4)
                        .addGap(18, 18, 18)
                        .addComponent(searchTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 189, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(searchButton))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 940, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnGoBack))))
                .addContainerGap(19, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(searchTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel4))
                    .addComponent(searchButton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 378, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnGoBack, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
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

    private void searchButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchButtonActionPerformed
        String searchTerm = searchTextField.getText().trim();
        if (!searchTerm.isEmpty()){
            searchPatient(searchTerm);
        }else{
            patientRecordsToTable(); 
        }
    }//GEN-LAST:event_searchButtonActionPerformed

    private void btnGoBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGoBackActionPerformed
        DoctorPanel docPanel = new DoctorPanel(loggedInDoctor);
        docPanel.setVisible(true);
        dispose();
    }//GEN-LAST:event_btnGoBackActionPerformed

    private void searchTextFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchTextFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_searchTextFieldActionPerformed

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
            java.util.logging.Logger.getLogger(PatientRecords.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(PatientRecords.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(PatientRecords.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(PatientRecords.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new PatientRecords().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGoBack;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabelTitle2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable patientRecordTable;
    private javax.swing.JButton searchButton;
    private javax.swing.JTextField searchTextField;
    // End of variables declaration//GEN-END:variables
}
