import javax.swing.*;

public class MainFrame extends JFrame {
    private JTabbedPane tabbedPane;
    private BooksPanel booksPanel;
    private MembersPanel membersPanel;
    private IssueReturnPanel issueReturnPanel;

    public MainFrame() {
        setTitle("Library Book Issue Management System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Initialize Database
        DatabaseHelper.initializeDatabase();

        // Setup UI
        tabbedPane = new JTabbedPane();

        booksPanel = new BooksPanel();
        membersPanel = new MembersPanel();
        issueReturnPanel = new IssueReturnPanel();

        tabbedPane.addTab("Manage Books", booksPanel);
        tabbedPane.addTab("Manage Members", membersPanel);
        tabbedPane.addTab("Issue / Return Books", issueReturnPanel);

        // Add a ChangeListener to refresh data when tabs are switched
        tabbedPane.addChangeListener(e -> {
            int index = tabbedPane.getSelectedIndex();
            if (index == 0) booksPanel.loadBooks();
            else if (index == 1) membersPanel.loadMembers();
            else if (index == 2) issueReturnPanel.refreshData();
        });

        add(tabbedPane);
    }

    public static void main(String[] args) {
        // Use modern look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
