import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MembersPanel extends JPanel {
    private JTextField nameField;
    private JTextField contactField;
    private JTable membersTable;
    private DefaultTableModel tableModel;

    public MembersPanel() {
        setLayout(new BorderLayout());

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        inputPanel.add(new JLabel("Member Name:"));
        nameField = new JTextField();
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Contact:"));
        contactField = new JTextField();
        inputPanel.add(contactField);

        JButton addButton = new JButton("Add Member");
        addButton.addActionListener(e -> addMember());
        inputPanel.add(addButton);

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> deleteMember());
        inputPanel.add(deleteButton);

        add(inputPanel, BorderLayout.NORTH);

        // Table Panel
        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Contact"}, 0);
        membersTable = new JTable(tableModel);
        add(new JScrollPane(membersTable), BorderLayout.CENTER);

        loadMembers();
    }

    private void addMember() {
        String name = nameField.getText().trim();
        String contact = contactField.getText().trim();

        if (name.isEmpty() || contact.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String sql = "INSERT INTO Members(name, contact) VALUES(?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, contact);
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Member added successfully.");
            nameField.setText("");
            contactField.setText("");
            loadMembers();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error adding member: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteMember() {
        int selectedRow = membersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a member to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int memberId = (int) tableModel.getValueAt(selectedRow, 0);

        // Check if member has active issues
        String checkSql = "SELECT COUNT(*) FROM Issues WHERE member_id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setInt(1, memberId);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(this, "Cannot delete member with active book issues.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this member?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM Members WHERE id = ?";
            try (Connection conn = DatabaseHelper.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, memberId);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Member deleted successfully.");
                loadMembers();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error deleting member: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void loadMembers() {
        tableModel.setRowCount(0);
        String sql = "SELECT * FROM Members";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String contact = rs.getString("contact");
                tableModel.addRow(new Object[]{id, name, contact});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading members: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
