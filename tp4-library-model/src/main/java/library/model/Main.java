package library.model;

import java.time.LocalDate;

public class Main {

    public static void main(String[] args) {

        Author author = new Author("Ahmed");

        Book book = new Book(
            "123",
            "Java Basics",
            2025,
            author
        );

        Copy copy = new Copy("C01", book);

        StudentMember student = new StudentMember(
            "S01",
            "Ali",
            "ali@email.com",
            "3rd year"
        );

        // Borrow
        Loan loan = student.borrow(copy, LocalDate.now());

        System.out.println(copy.isAvailable()); // false
        System.out.println(loan.getDueDate());

        // Return
        loan.close(LocalDate.now());

        System.out.println(copy.isAvailable()); // true

        // Reserve
        student.reserve(book, LocalDate.now());

        System.out.println(book.firstReservation());
    }
}
