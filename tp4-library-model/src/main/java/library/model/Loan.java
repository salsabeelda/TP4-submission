package library.model;

import java.time.LocalDate;
import java.util.Objects;

public class Loan {

    private final Member member;
    private final Copy copy;
    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    // Package visibility: Member فقط ينشئ Loan من خلال borrow()
    Loan(Member member, Copy copy, LocalDate loanDate) {
        this.member = Objects.requireNonNull(member);
        this.copy = Objects.requireNonNull(copy);
        this.loanDate = Objects.requireNonNull(loanDate);

        this.dueDate = loanDate.plusDays(14);

        member.addLoan(this);
        copy.registerLoan(this);
    }

    public void close(LocalDate returnDate) {
        Objects.requireNonNull(returnDate);

        if (!isOpen()) {
            throw new IllegalStateException("Loan is already closed");
        }

        this.returnDate = returnDate;
        copy.makeAvailable();
    }

    public boolean isLate(LocalDate today) {
        Objects.requireNonNull(today);

        LocalDate endDate =
            (returnDate != null) ? returnDate : today;

        return endDate.isAfter(dueDate);
    }

    public boolean isOpen() {
        return returnDate == null;
    }

    public Member getMember() {
        return member;
    }

    public Copy getCopy() {
        return copy;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }
}