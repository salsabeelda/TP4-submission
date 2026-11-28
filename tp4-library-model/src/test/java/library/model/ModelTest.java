package library.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ModelTest {

    private static final LocalDate DAY = LocalDate.of(2026, 10, 1);

    private Author author;
    private Book book;
    private Copy copy;
    private Member student;

    @BeforeEach
    void setUp() {
        author = new Author("First author");
        book = new Book("978-0-00-000001-1", "Software Engineering", 2016, author);
        copy = new Copy("C-001", book);
        student = new StudentMember("M-01", "Student 1", "s1@example.org", "L3");
    }

    @Test
    void bookAndAuthorKnowEachOther() {
        assertTrue(book.getAuthors().contains(author));
        assertTrue(author.getBooks().contains(book));
    }

    @Test
    void newCopyIsAvailableAndKnownByItsBook() {
        assertTrue(copy.isAvailable());
        assertEquals(CopyStatus.AVAILABLE, copy.getStatus());
        assertNull(copy.getCurrentLoan());
        assertSame(book, copy.getBook());
        assertTrue(book.getCopies().contains(copy));
        assertEquals(1, book.availableCopies());
    }

    @Test
    void borrowingLinksLoanToMemberAndCopyAndUpdatesStatus() {
        Loan loan = student.borrow(copy, DAY);

        assertSame(student, loan.getMember());
        assertSame(copy, loan.getCopy());
        assertTrue(student.getLoans().contains(loan));
        assertSame(loan, copy.getCurrentLoan());
        assertTrue(copy.getLoans().contains(loan));
        assertEquals(CopyStatus.BORROWED, copy.getStatus());
        assertFalse(copy.isAvailable());
        assertTrue(loan.isOpen());
        assertEquals(0, book.availableCopies());
    }

    @Test
    void studentCannotBorrowSixthCopyWhileTeacherCanBorrowTen() {
        student.borrow(copy, DAY);
        for (int i = 2; i <= 5; i++) {
            Copy extra = new Copy("C-00" + i, book);
            student.borrow(extra, DAY);
        }
        assertFalse(student.canBorrow());

        Copy sixth = new Copy("C-006", book);
        assertThrows(IllegalStateException.class, () -> student.borrow(sixth, DAY));

        Member teacher = new TeacherMember("M-02", "Teacher 1", "t1@example.org", "CS");
        for (int i = 1; i <= 10; i++) {
            Copy teacherCopy = new Copy("T-" + i, book);
            teacher.borrow(teacherCopy, DAY);
        }
        assertEquals(10, teacher.getLoans().size());
        assertFalse(teacher.canBorrow());

        Copy eleventh = new Copy("T-11", book);
        assertThrows(IllegalStateException.class, () -> teacher.borrow(eleventh, DAY));
    }

    @Test
    void copyCannotBeBorrowedTwice() {
        student.borrow(copy, DAY);
        Member other = new TeacherMember("M-02", "Teacher 1", "t1@example.org", "CS");

        assertThrows(IllegalStateException.class, () -> other.borrow(copy, DAY));
    }

    @Test
    void closingLoanMakesCopyAvailableAndKeepsLoanInHistory() {
        Loan loan = student.borrow(copy, DAY);
        LocalDate returnDate = DAY.plusDays(3);

        loan.close(returnDate);

        assertFalse(loan.isOpen());
        assertEquals(returnDate, loan.getReturnDate());
        assertTrue(copy.isAvailable());
        assertEquals(CopyStatus.AVAILABLE, copy.getStatus());
        assertNull(copy.getCurrentLoan());
        assertTrue(student.getLoans().contains(loan));
    }

    @Test
    void loanIsLateFromDayAfterDueDate() {
        Loan loan = student.borrow(copy, DAY);
        LocalDate dueDate = loan.getDueDate();

        assertFalse(loan.isLate(dueDate.minusDays(1)));
        assertFalse(loan.isLate(dueDate));
        assertTrue(loan.isLate(dueDate.plusDays(1)));
    }

    @Test
    void collectionsReturnedByGettersCannotBeModified() {
        Loan loan = student.borrow(copy, DAY);
        Reservation reservation = student.reserve(book, DAY);

        assertThrows(UnsupportedOperationException.class, () -> author.getBooks().add(book));
        assertThrows(UnsupportedOperationException.class, () -> book.getAuthors().add(author));
        assertThrows(UnsupportedOperationException.class, () -> book.getCopies().add(copy));
        assertThrows(UnsupportedOperationException.class, () -> book.getReservations().add(reservation));
        assertThrows(UnsupportedOperationException.class, () -> copy.getLoans().add(loan));
        assertThrows(UnsupportedOperationException.class, () -> student.getLoans().add(loan));
        assertThrows(UnsupportedOperationException.class, () -> student.getReservations().add(reservation));
    }

    @Test
    void reservationsAreKeptInOrder() {
        Member teacher = new TeacherMember("M-02", "Teacher 1", "t1@example.org", "CS");

        Reservation first = student.reserve(book, DAY);
        Reservation second = teacher.reserve(book, DAY.plusDays(1));

        assertEquals(List.of(first, second), book.getReservations());
        assertSame(first, book.firstReservation());
        assertTrue(student.getReservations().contains(first));
        assertTrue(teacher.getReservations().contains(second));
    }

    @Test
    void onlyAvailableCopyCanBeMarkedLost() {
        Copy borrowedCopy = new Copy("C-002", book);
        student.borrow(borrowedCopy, DAY);

        assertThrows(IllegalStateException.class, borrowedCopy::markLost);
        assertEquals(CopyStatus.BORROWED, borrowedCopy.getStatus());

        copy.markLost();
        assertEquals(CopyStatus.LOST, copy.getStatus());
        assertFalse(copy.isAvailable());

        assertThrows(IllegalStateException.class, copy::markLost);
    }

    @Test
    void objectDiagramScenario() {
        LocalDate loanDay = LocalDate.of(2026, 10, 1);
        LocalDate reservationDay = LocalDate.of(2026, 10, 2);

        Author a1 = new Author("First author");
        Author a2 = new Author("Second author");
        Book b = new Book("978-0-00-000001-1", "Software Engineering", 2016, a1);
        b.addAuthor(a2);
        Copy c1 = new Copy("C-001", b);
        Copy c2 = new Copy("C-002", b);

        Member s = new StudentMember("M-01", "Student 1", "s1@example.org", "L3");
        Member t = new TeacherMember("M-02", "Teacher 1", "t1@example.org", "CS");

        Loan l1 = s.borrow(c1, loanDay);
        Loan l2 = s.borrow(c2, loanDay);
        Reservation r1 = t.reserve(b, reservationDay);

        // Both Authors know the Book, and the Book knows both Authors
        assertTrue(a1.getBooks().contains(b));
        assertTrue(a2.getBooks().contains(b));
        assertEquals(List.of(a1, a2), b.getAuthors());

        // The Book knows both Copies, and both Copies are linked to the Book
        assertEquals(List.of(c1, c2), b.getCopies());
        assertSame(b, c1.getBook());
        assertSame(b, c2.getBook());
        assertEquals(CopyStatus.BORROWED, c1.getStatus());
        assertEquals(CopyStatus.BORROWED, c2.getStatus());
        assertSame(l1, c1.getCurrentLoan());
        assertSame(l2, c2.getCurrentLoan());

        // Both Loans belong to the Student and refer to the correct Copy
        assertSame(s, l1.getMember());
        assertSame(s, l2.getMember());
        assertSame(c1, l1.getCopy());
        assertSame(c2, l2.getCopy());
        assertEquals(loanDay, l1.getLoanDate());
        assertEquals(loanDay.plusDays(14), l1.getDueDate());
        assertNull(l1.getReturnDate());
        assertEquals(loanDay, l2.getLoanDate());
        assertEquals(loanDay.plusDays(14), l2.getDueDate());
        assertNull(l2.getReturnDate());

        // Student's loan history contains both Loans
        assertEquals(List.of(l1, l2), s.getLoans());

        // Reservation belongs to the Teacher and refers to the Book
        assertSame(t, r1.getMember());
        assertSame(b, r1.getBook());
        assertEquals(reservationDay, r1.getDate());
        assertTrue(t.getReservations().contains(r1));

        // Book's reservation list contains the Reservation
        assertEquals(List.of(r1), b.getReservations());
        assertSame(r1, b.firstReservation());
    }

    @Test
    void reservationsAreSortedChronologicallyAndFirstReservationReturnsOldest() {
        assertNull(book.firstReservation());

        Member teacher = new TeacherMember("M-02", "Teacher 1", "t1@example.org", "CS");
        Member secondStudent = new StudentMember("M-03", "Student 2", "s2@example.org", "M1");

        Reservation latest = teacher.reserve(book, DAY.plusDays(5));
        Reservation oldest = student.reserve(book, DAY.plusDays(1));
        Reservation middle = secondStudent.reserve(book, DAY.plusDays(3));

        assertEquals(List.of(oldest, middle, latest), book.getReservations());
        assertSame(oldest, book.firstReservation());
    }

    @Test
    void copyRetainsAllPreviousLoansAfterReturns() {
        Member teacher = new TeacherMember("M-02", "Teacher 1", "t1@example.org", "CS");

        Loan firstLoan = student.borrow(copy, DAY);
        assertSame(firstLoan, copy.getCurrentLoan());
        assertEquals(List.of(firstLoan), copy.getLoans());

        firstLoan.close(DAY.plusDays(2));
        assertNull(copy.getCurrentLoan());
        assertEquals(List.of(firstLoan), copy.getLoans());

        Loan secondLoan = teacher.borrow(copy, DAY.plusDays(3));
        assertSame(secondLoan, copy.getCurrentLoan());
        assertEquals(List.of(firstLoan, secondLoan), copy.getLoans());

        secondLoan.close(DAY.plusDays(5));
        assertNull(copy.getCurrentLoan());
        assertEquals(List.of(firstLoan, secondLoan), copy.getLoans());
    }

    @Test
    void bookConstructorAcceptsOneInitialAuthorAndAllowsAddingMore() {
        Author firstAuthor = new Author("Author One");
        Author secondAuthor = new Author("Author Two");

        assertThrows(
            NullPointerException.class,
            () -> new Book("978-0-00-000002-8", "Clean Code", 2008, null)
        );

        Book singleAuthorBook = new Book("978-0-00-000002-8", "Clean Code", 2008, firstAuthor);
        assertEquals(List.of(firstAuthor), singleAuthorBook.getAuthors());
        assertTrue(firstAuthor.getBooks().contains(singleAuthorBook));

        singleAuthorBook.addAuthor(secondAuthor);
        assertEquals(List.of(firstAuthor, secondAuthor), singleAuthorBook.getAuthors());
        assertTrue(secondAuthor.getBooks().contains(singleAuthorBook));
    }

    @Test
    void availableCopiesReturnsCorrectCount() {
        Copy copy2 = new Copy("C-002", book);
        new Copy("C-003", book);
        assertEquals(3, book.availableCopies());

        Loan loan = student.borrow(copy, DAY);
        assertEquals(2, book.availableCopies());

        copy2.markLost();
        assertEquals(1, book.availableCopies());

        loan.close(DAY.plusDays(1));
        assertEquals(2, book.availableCopies());
    }
}
