package library.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public abstract class Member {

    private final String memberNumber;
    private final String name;
    private final String email;

    private final List<Loan> loans = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();

    public Member(String memberNumber, String name, String email) {
        this.memberNumber = Objects.requireNonNull(memberNumber);
        this.name = Objects.requireNonNull(name);
        this.email = Objects.requireNonNull(email);
    }

    public abstract int maxLoans();

    public boolean canBorrow() {
        int activeLoans = 0;

        for (Loan loan : loans) {
            if (loan.isOpen()) {
                activeLoans++;
            }
        }

        return activeLoans < maxLoans();
    }

    public Loan borrow(Copy copy, LocalDate loanDate) {
        Objects.requireNonNull(copy);
        Objects.requireNonNull(loanDate);

        if (!canBorrow()) {
            throw new IllegalStateException(
                "Member reached the maximum number of loans"
            );
        }

        if (!copy.isAvailable()) {
            throw new IllegalStateException("Copy is not available");
        }

        return new Loan(this, copy, loanDate);
    }

    public Reservation reserve(Book book, LocalDate date) {
        Objects.requireNonNull(book);
        Objects.requireNonNull(date);

        return new Reservation(this, book, date);
    }

    // Used by Loan and Reservation
    void addLoan(Loan loan) {
        loans.add(loan);
    }

    void addReservation(Reservation reservation) {
        reservations.add(reservation);
    }

    public List<Loan> getLoans() {
        return Collections.unmodifiableList(loans);
    }

    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    public String getMemberNumber() {
        return memberNumber;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}
