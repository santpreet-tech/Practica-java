package model;

/**
 * Represents the marks awarded for one criterion inside an evaluation assignment.
 */
public class Score {
    private int assignmentId;
    private int criterionId;
    private double marks;

    public Score() {
    }

    public Score(int assignmentId, int criterionId, double marks) {
        this.assignmentId = assignmentId;
        this.criterionId = criterionId;
        this.marks = marks;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(int assignmentId) {
        this.assignmentId = assignmentId;
    }

    public int getCriterionId() {
        return criterionId;
    }

    public void setCriterionId(int criterionId) {
        this.criterionId = criterionId;
    }

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {
        this.marks = marks;
    }
}
