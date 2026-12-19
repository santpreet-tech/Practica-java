package model;

/**
 * Represents a student author linked to a research poster submission.
 */
public class Author {
    private int authorId;
    private String submissionId;
    private String name;
    private String rollNo;

    public Author() {
    }

    public Author(int authorId, String submissionId, String name, String rollNo) {
        this.authorId = authorId;
        this.submissionId = submissionId;
        this.name = name;
        this.rollNo = rollNo;
    }

    public Author(String name, String rollNo) {
        this(0, null, name, rollNo);
    }

    public int getAuthorId() {
        return authorId;
    }

    public void setAuthorId(int authorId) {
        this.authorId = authorId;
    }

    public String getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(String submissionId) {
        this.submissionId = submissionId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRollNo() {
        return rollNo;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    @Override
    public String toString() {
        if (rollNo == null || rollNo.isBlank()) {
            return name;
        }
        return name + " (" + rollNo + ")";
    }
}
