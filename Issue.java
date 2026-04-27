
public class Issue {
    private int id;
    private int bookId;
    private int memberId;
    private String issueDate;

    public Issue(int id, int bookId, int memberId, String issueDate) {
        this.id = id;
        this.bookId = bookId;
        this.memberId = memberId;
        this.issueDate = issueDate;
    }

    public int getId() { return id; }
    public int getBookId() { return bookId; }
    public int getMemberId() { return memberId; }
    public String getIssueDate() { return issueDate; }
}
