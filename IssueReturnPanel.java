import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;

public class IssueReturnPanel extends JPanel {
    private JComboBox<Book> bookComboBox;
    private JComboBox<Member> memberComboBox;
    private JTable issueTable;
    private DefaultTableModel tableModel;

    public IssueReturnPanel() {
        setLayout(new BorderLayout());

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        inputPanel.add(new JLabel("Select Book:"));
        bookComboBox = new JComboBox<>();
        inputPanel.add(bookComboBox);

        inputPanel.add(new JLabel("Select Member:"));
        memberComboBox = new JComboBox<>();
        inputPanel.add(memberComboBox);

        JButton issueButton = new JButton("Issue Book");
        issueButton.addActionListener(e -> issueBook());
        inputPanel.add(issueButton);

        JButton returnButton = new JButton("Return Selected Book");
        returnButton.addActionListener(e -> returnBook());
        inputPanel.add(returnButton);

        add(inputPanel, BorderLayout.NORTH);

        // Table Panel
        tableModel = new DefaultTableModel(new String[]{"Issue ID", "Book", "Member", "Issue Date"}, 0);
        issueTable = new JTable(tableModel);
        add(new JScrollPane(issueTable), BorderLayout.CENTER);

        refreshData();
    }

    private void issueBook() {
        Book selectedBook = (Book) bookComboBox.getSelectedItem();
        Member selectedMember = (Member) memberComboBox.getSelectedItem();

        if (selectedBook == null || selectedMember == null) {
            JOptionPane.showMessageDialog(this, "Please select both a book and a member.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String issueDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());

        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Insert into Issues
                String insertSql = "INSERT INTO Issues(book_id, member_id, issue_date) VALUES(?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                    pstmt.setInt(1, selectedBook.getId());
                    pstmt.setInt(2, selectedMember.getId());
                    pstmt.setString(3, issueDate);
                    pstmt.executeUpdate();
                }

                // Update Book Status
                String updateSql = "UPDATE Books SET is_issued = 1 WHERE id = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                    pstmt.setInt(1, selectedBook.getId());
                    pstmt.executeUpdate();
                }

                conn.commit();
                JOptionPane.showMessageDialog(this, "Book issued successfully!");
                refreshData();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error issuing book: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void returnBook() {
        int selectedRow = issueTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an issued book to return.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int issueId = (int) tableModel.getValueAt(selectedRow, 0);
        
        // Find Book ID to return
        int bookId = -1;
        try (Connection conn = DatabaseHelper.getConnection()) {
            String findSql = "SELECT book_id FROM Issues WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(findSql)) {
                pstmt.setInt(1, issueId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    bookId = rs.getInt("book_id");
                }
            }
            
            if (bookId == -1) return;

            conn.setAutoCommit(false);
            try {
                // Delete from Issues
                String deleteSql = "DELETE FROM Issues WHERE id = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {
                    pstmt.setInt(1, issueId);
                    pstmt.executeUpdate();
                }

                // Update Book Status
                String updateSql = "UPDATE Books SET is_issued = 0 WHERE id = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                    pstmt.setInt(1, bookId);
                    pstmt.executeUpdate();
                }

                conn.commit();
                JOptionPane.showMessageDialog(this, "Book returned successfully!");
                refreshData();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error returning book: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshData() {
        loadComboBoxes();
        loadIssues();
    }

    private void loadComboBoxes() {
        bookComboBox.removeAllItems();
        memberComboBox.removeAllItems();

        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement()) {

            // Load Available Books
            ResultSet rsBooks = stmt.executeQuery("SELECT * FROM Books WHERE is_issued = 0");
            while (rsBooks.next()) {
                bookComboBox.addItem(new Book(
                        rsBooks.getInt("id"),
                        rsBooks.getString("title"),
                        rsBooks.getString("author"),
                        false
                ));
            }

            // Load Members
            ResultSet rsMembers = stmt.executeQuery("SELECT * FROM Members");
            while (rsMembers.next()) {
                memberComboBox.addItem(new Member(
                        rsMembers.getInt("id"),
                        rsMembers.getString("name"),
                        rsMembers.getString("contact")
                ));
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void loadIssues() {
        tableModel.setRowCount(0);
        String sql = "SELECT Issues.id, Books.title, Members.name, Issues.issue_date " +
                     "FROM Issues " +
                     "JOIN Books ON Issues.book_id = Books.id " +
                     "JOIN Members ON Issues.member_id = Members.id";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4)
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}
