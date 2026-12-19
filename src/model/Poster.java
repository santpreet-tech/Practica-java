package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Represents a student research poster submission and its authors.
 */
public class Poster {
    private String submissionId;
    private String title;
    private String category;
    private final List<Author> authors = new ArrayList<>();

    public Poster() {
    }

    public Poster(String submissionId, String title, String category) {
        this.submissionId = submissionId;
        this.title = title;
        this.category = category;
    }

    public Poster(String submissionId, String title, String category, List<Author> authors) {
        this.submissionId = submissionId;
        this.title = title;
        this.category = category;
        if (authors != null) {
            this.authors.addAll(authors);
        }
    }

    public String getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(String submissionId) {
        this.submissionId = submissionId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public List<Author> getAuthors() {
        return Collections.unmodifiableList(authors);
    }

    public void setAuthors(List<Author> authors) {
        this.authors.clear();
        if (authors != null) {
            this.authors.addAll(authors);
        }
    }

    public void addAuthor(Author author) {
        if (author != null) {
            this.authors.add(author);
        }
    }

    /**
     * Formats all authors into a single comma-separated string for UI tables.
     */
    public String getAuthorsDisplay() {
        return authors.stream()
                .map(Author::toString)
                .collect(Collectors.joining(", "));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Poster other)) {
            return false;
        }
        return Objects.equals(submissionId, other.submissionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(submissionId);
    }

    @Override
    public String toString() {
        return submissionId + " - " + title;
    }
}
