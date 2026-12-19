package model;

import java.util.Objects;

/**
 * Represents a faculty member or judge assigned to evaluate posters.
 */
public class Evaluator {
    private String evaluatorId;
    private String name;
    private String department;

    public Evaluator() {
    }

    public Evaluator(String evaluatorId, String name, String department) {
        this.evaluatorId = evaluatorId;
        this.name = name;
        this.department = department;
    }

    public String getEvaluatorId() {
        return evaluatorId;
    }

    public void setEvaluatorId(String evaluatorId) {
        this.evaluatorId = evaluatorId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Evaluator other)) {
            return false;
        }
        return Objects.equals(evaluatorId, other.evaluatorId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(evaluatorId);
    }

    @Override
    public String toString() {
        return evaluatorId + " - " + name + " (" + department + ")";
    }
}
