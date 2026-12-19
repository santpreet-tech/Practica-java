package service;

import dao.PosterDAO;
import exception.DuplicateSubmissionException;
import model.Author;
import model.Poster;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Validates and coordinates research poster registration and lookups.
 */
public class PosterService {
    private static final int MAX_AUTHORS = 3;
    private final PosterDAO posterDAO;

    public PosterService() {
        this(new PosterDAO());
    }

    public PosterService(PosterDAO posterDAO) {
        this.posterDAO = posterDAO;
    }

    /**
     * Validates poster fields, rejects duplicate IDs, and saves poster with authors atomically.
     */
    public void registerPoster(Poster poster) throws DuplicateSubmissionException {
        if (poster == null) {
            throw new IllegalArgumentException("Poster details are required.");
        }
        String submissionId = trimToEmpty(poster.getSubmissionId());
        String title = trimToEmpty(poster.getTitle());
        String category = trimToEmpty(poster.getCategory());

        if (submissionId.isEmpty() || title.isEmpty() || category.isEmpty()) {
            throw new IllegalArgumentException("Submission ID, title, and category are required.");
        }

        List<Author> validAuthors = validateAuthors(poster.getAuthors());
        if (posterDAO.existsById(submissionId)) {
            throw new DuplicateSubmissionException(submissionId);
        }

        Poster cleanPoster = new Poster(submissionId, title, category, validAuthors);
        posterDAO.insertWithAuthors(cleanPoster);
    }

    /**
     * Returns all registered posters with their authors.
     */
    public ArrayList<Poster> getAllPosters() {
        return posterDAO.findAll();
    }

    /**
     * Builds a HashMap of posters indexed by submission ID for fast lookups.
     */
    public HashMap<String, Poster> getPosterMap() {
        return posterDAO.findAll().stream()
                .collect(Collectors.toMap(
                        Poster::getSubmissionId,
                        p -> p,
                        (first, second) -> first,
                        HashMap::new));
    }

    private List<Author> validateAuthors(List<Author> rawAuthors) {
        if (rawAuthors == null || rawAuthors.isEmpty()) {
            throw new IllegalArgumentException("At least one author is required.");
        }
        List<Author> clean = new ArrayList<>();
        for (Author author : rawAuthors) {
            String name = trimToEmpty(author.getName());
            String rollNo = trimToEmpty(author.getRollNo());
            if (name.isEmpty() && rollNo.isEmpty()) {
                continue;
            }
            if (name.isEmpty() || rollNo.isEmpty()) {
                throw new IllegalArgumentException("Each author entry must include both name and roll number.");
            }
            clean.add(new Author(name, rollNo));
        }
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("At least one author with name and roll number is required.");
        }
        if (clean.size() > MAX_AUTHORS) {
            throw new IllegalArgumentException("A poster can have at most " + MAX_AUTHORS + " authors.");
        }
        return clean;
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
