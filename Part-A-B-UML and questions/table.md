# Part B – Design Decisions

## 1. Navigability Table

| Association | Direction(s) | Needed by |
|---|---|---|
| Book – Author | Book → Author, Author → Book | Displaying the authors of a book and finding the books written by an author. |
| Book – Copy | Book → Copy, Copy → Book | Finding all copies of a book and identifying the book to which a copy belongs. |
| Member – Loan | Member → Loan, Loan → Member | Checking a member's active loans and identifying the member who borrowed a copy. |
| Copy – Loan | Copy → Loan, Loan → Copy | Registering a return by finding the current loan of a copy, and accessing the copy from its loan. |
| Book – Reservation | Book → Reservation, Reservation → Book | Checking reservations for a book and identifying the book being reserved. |
| Member – Reservation | Member → Reservation, Reservation → Member | Checking a member's reservations and identifying who made a reservation. |