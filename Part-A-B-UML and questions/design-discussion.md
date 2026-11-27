# Part F – Design Discussion

### (a) Why is the constructor of Loan not public? What could happen if any class could create a loan?

The constructor of `Loan` is not public because a loan should only be created through the `borrow()` method of the `Member` class. This ensures that borrowing rules are respected, such as checking copy availability and the maximum number of active loans.

If any class could create a loan directly, it could bypass these rules and create invalid loans.

### (b) How does your code guarantee the multiplicity 1..* of the authors of a book? Which multiplicity of the association cannot be guaranteed by the constructors, and how could it be checked?

The `Book` constructor requires at least one author. It checks that the authors list is not empty, which guarantees the multiplicity `1..*` for the authors of a book.

However, the opposite multiplicity cannot be guaranteed by the constructors because an `Author` can be created before being associated with a book. This can be checked later using a validation method.

### (c) Why do the getters return unmodifiable views of the collections instead of the collections themselves?

The getters return unmodifiable views to prevent external classes from modifying internal collections directly. This protects encapsulation and ensures that relationships between objects remain consistent.

### (d) Figure 1 has isLate() : Boolean, your code isLate(LocalDate today). Why? Is the diagram wrong?

The method receives `today` as a parameter to avoid depending directly on the system date. This makes testing easier because we can provide different dates and obtain predictable results.

The diagram is not necessarily wrong, but it could be more precise by showing the parameter: `isLate(today: LocalDate): Boolean`.

### (e) Member is specialized into students and teachers. What happens in your program when a student becomes a teacher? Propose another design (Chapter 4, Table 4.4).

In the current inheritance design, a `StudentMember` object cannot directly become a `TeacherMember` because its class is fixed at creation.

We would need to create a new `TeacherMember` object and transfer the relevant information and relationships.

An alternative design is to use a role or member-type attribute instead of inheritance. The `Member` class would have a role that determines the maximum number of loans. This allows changing a member's role without replacing the object.

### (f) Which associations did you make bidirectional? What does a bidirectional association cost?

The code uses bidirectional associations for relationships such as:

- Book – Author
- Book – Copy
- Book – Reservation
- Member – Loan

A bidirectional association allows both objects to navigate to each other.

However, it increases implementation complexity because both sides must be updated consistently. Otherwise, the objects may contain inconsistent information.