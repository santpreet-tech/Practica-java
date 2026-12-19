package model;

/**
 * Represents a predefined rubric criterion with maximum marks and percentage weight.
 */
public class Criterion {
    private int criterionId;
    private String name;
    private int maxMarks;
    private double weight;

    public Criterion() {
    }

    public Criterion(int criterionId, String name, int maxMarks, double weight) {
        this.criterionId = criterionId;
        this.name = name;
        this.maxMarks = maxMarks;
        this.weight = weight;
    }

    public int getCriterionId() {
        return criterionId;
    }

    public void setCriterionId(int criterionId) {
        this.criterionId = criterionId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getMaxMarks() {
        return maxMarks;
    }

    public void setMaxMarks(int maxMarks) {
        this.maxMarks = maxMarks;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    @Override
    public String toString() {
        return name + " (max " + maxMarks + ", weight " + weight + "%)";
    }
}
