package model;

/**
 * Represents an assignment linking one poster submission to one evaluator.
 */
public class Assignment {
    private int assignmentId;
    private String submissionId;
    private String evaluatorId;
    private Status status;

    public Assignment() {
        this.status = Status.PENDING;
    }

    public Assignment(int assignmentId, String submissionId, String evaluatorId, Status status) {
        this.assignmentId = assignmentId;
        this.submissionId = submissionId;
        this.evaluatorId = evaluatorId;
        this.status = status == null ? Status.PENDING : status;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(int assignmentId) {
        this.assignmentId = assignmentId;
    }

    public String getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(String submissionId) {
        this.submissionId = submissionId;
    }

    public String getEvaluatorId() {
        return evaluatorId;
    }

    public void setEvaluatorId(String evaluatorId) {
        this.evaluatorId = evaluatorId;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    /**
     * Builds the unique composite key used to prevent duplicate assignments.
     */
    public String getCompositeKey() {
        return submissionId + "-" + evaluatorId;
    }

    @Override
    public String toString() {
        return "#" + assignmentId + " | " + submissionId + " -> " + evaluatorId + " [" + status + "]";
    }
}
