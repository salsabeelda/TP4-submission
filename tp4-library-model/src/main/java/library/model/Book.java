package library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Book {

    private final String isbn;
    private final String title;
    private final int year;

    private final List<Author> authors = new ArrayList<>();
    private final List<Copy> copies = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();

    public Book(String isbn, String title, int year, Author... authors) {
        this.isbn = Objects.requireNonNull(isbn);
        this.title = Objects.requireNonNull(title);
        this.year = year;

        if (authors == null || authors.length == 0) {
            throw new IllegalArgumentException(
                "A book must have at least one author"
            );
        }

        for (Author author : authors) {
            addAuthor(author);
        }
    }

    public void addAuthor(Author author) {
        Objects.requireNonNull(author);

        if (!authors.contains(author)) {
            authors.add(author);
            author.addBook(this);
        }
    }

    public List<Author> getAuthors() {
        return Collections.unmodifiableList(authors);
    }

    void addCopy(Copy copy) {
        copies.add(copy);
    }

    public List<Copy> getCopies() {
        return Collections.unmodifiableList(copies);
    }

    void addReservation(Reservation reservation) {
        reservations.add(reservation);
    }

    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    public Reservation firstReservation() {
        if (reservations.isEmpty()) {
            return null;
        }

        return reservations.get(0);
    }

    public int countAvailableCopies() {
        int count = 0;

        for (Copy copy : copies) {
            if (copy.isAvailable()) {
                count++;
            }
        }

        return count;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public int getYear() {
        return year;
    }
}