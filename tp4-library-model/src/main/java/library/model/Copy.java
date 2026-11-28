package library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Copy {

    private final String inventoryNumber;
    private final Book book;
    private CopyStatus status;
    private Loan currentLoan;
    private final List<Loan> loans = new ArrayList<>();

    public Copy(String inventoryNumber, Book book) {
        this.inventoryNumber = Objects.requireNonNull(inventoryNumber);
        this.book = Objects.requireNonNull(book);
        this.status = CopyStatus.AVAILABLE;

        book.addCopy(this);
    }

    public boolean isAvailable() {
        return status == CopyStatus.AVAILABLE;
    }

    public Loan getCurrentLoan() {
        return currentLoan;
    }

    public List<Loan> getLoans() {
        return Collections.unmodifiableList(loans);
    }

    void registerLoan(Loan loan) {
        Objects.requireNonNull(loan);
        this.currentLoan = loan;
        this.loans.add(loan);
        this.status = CopyStatus.BORROWED;
    }

    void makeAvailable() {
        this.currentLoan = null;
        this.status = CopyStatus.AVAILABLE;
    }

    public void markLost() {
        if (!isAvailable()) {
            throw new IllegalStateException("Only an available copy can be marked lost");
        }
        this.status = CopyStatus.LOST;
    }

    public String getInventoryNumber() {
        return inventoryNumber;
    }

    public Book getBook() {
        return book;
    }

    public CopyStatus getStatus() {
        return status;
    }
}