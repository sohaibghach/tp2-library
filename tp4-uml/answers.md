# TP 4 – Design Decisions and Answers

## Part B.1 – Navigability Table

| Association | Direction(s) | Needed by |
|---|---|---|
| `Member` – `Loan` | Bidirectional (`Member <--> Loan`) | `Member.canBorrow()` counts active loans; `Member.getLoans()` retrieves loan history; `Loan` keeps reference to its `Member`. |
| `Copy` – `Loan` | Bidirectional (`Copy <--> Loan`) | `Copy.getCurrentLoan()` finds the active loan during `Register a return`; `Loan.close()` updates the `Copy` status back to `AVAILABLE`. |
| `Member` – `Reservation` | Bidirectional (`Member <--> Reservation`) | `Member.getReservations()` lists a member's reservations; `Reservation` knows which `Member` made it. |
| `Book` – `Reservation` | Bidirectional (`Book <--> Reservation`) | `Book.firstReservation()` retrieves the oldest reservation when a copy is returned; `Reservation` references the reserved `Book`. |
| `Book` – `Copy` | Bidirectional (`Book <--> Copy`) | `Book.availableCopies()` counts available copies of a book; `Copy.getBook()` identifies which book a copy belongs to. |
| `Book` – `Author` | Bidirectional (`Book <--> Author`) | `Book.getAuthors()` displays a book's authors; `Author.getBooks()` lists all books written by an author. |

## Part B.2 – Operations by Scenario

- **Borrowing a copy:** `Member.canBorrow()`, `Member.maxLoans()`, `Copy.isAvailable()`, `Member.borrow(Copy, LocalDate)`.
- **Returning a copy:** `Copy.getCurrentLoan()`, `Loan.close(LocalDate)`, `Loan.isLate(LocalDate)`.
- **Reserving a book:** `Member.reserve(Book, LocalDate)`.
- **Finding the first reservation of a book:** `Book.firstReservation()`.
- **Counting available copies:** `Book.availableCopies()`, `Copy.isAvailable()`.

---

## Questions (a) to (f)

### (a) Why is the constructor of `Loan` not `public`? What could happen if any class could create a loan?
The constructor of `Loan` has package-private visibility so that loans can only be instantiated through `Member.borrow(Copy, LocalDate)`. If any class could call `new Loan(...)` directly, business invariants could be bypassed: a member could exceed `maxLoans()`, an unavailable or already borrowed/lost copy could be loaned out, or the loan might not be registered in both `Member` and `Copy` (breaking bidirectional consistency).

### (b) How does your code guarantee the multiplicity `1..*` of the authors of a book? Which multiplicity of the association cannot be guaranteed by the constructors, and how could it be checked?
- **`1..*` on `Author` (a book has at least one author):** Guaranteed by `Book`'s constructor, which requires at least one non-null `Author` parameter (e.g., `Book(String isbn, String title, int year, Author firstAuthor)`), immediately adding it to `authors` and registering the book in that author.
- **`1..*` on `Book` (an author has at least one book):** Cannot be guaranteed at `Author` construction time because `Author` is created before `Book` (due to circular dependency). It can be checked afterwards via a validation method (e.g., `author.hasBooks()` / `!author.getBooks().isEmpty()`) or by creating the `Book` immediately after constructing the `Author`.

### (c) Why do the getters return unmodifiable views of the collections instead of the collections themselves?
Returning `Collections.unmodifiableList(...)` protects encapsulation and association invariants. External callers cannot bypass domain methods (such as `Book.addAuthor`, `Member.borrow`, or `Member.reserve`) by calling `.add()` or `.remove()` directly on the returned list, which would leave the other side of a bidirectional association out of sync.

### (d) Figure 1 has `isLate(): Boolean`, your code has `isLate(LocalDate today)`. Why? Is the diagram wrong?
Figure 1 is a **domain (conceptual) model** showing the domain concept that a loan can be checked for lateness without specifying implementation details. In the **design/implementation** phase, passing `LocalDate today` makes the method deterministic, pure, and easily unit-testable without relying on the system clock (`LocalDate.now()`). The diagram is not wrong; it simply abstracts away the date parameter.

### (e) `Member` is specialized into students and teachers. What happens in your program when a student becomes a teacher? Propose another design (Chapter 4, Table 4.4).
In Java, an object's class cannot change after instantiation: a `StudentMember` instance cannot become a `TeacherMember` instance while keeping its identity, loan history, and reservations.
**Alternative design (Composition / State or Role pattern — Table 4.4):** Replace inheritance (`StudentMember` / `TeacherMember`) with a `MemberCategory` (or `MemberRole`) interface/enum held as an attribute inside `Member` (e.g., `private MemberCategory category;` with `STUDENT` returning `5` and `TEACHER` returning `10`). When a student becomes a teacher, we simply update `member.setCategory(MemberCategory.TEACHER)` without losing their `Member` object or history.

### (f) Which associations did you make bidirectional? What does a bidirectional association cost?
- **Bidirectional associations:** `Member`–`Loan`, `Copy`–`Loan`, `Member`–`Reservation`, `Book`–`Reservation`, `Book`–`Copy`, and `Book`–`Author`.
- **Cost:** Higher coupling between the two classes, extra memory for storing references/collections on both ends, and extra maintenance complexity to keep both directions synchronized whenever links are added or removed (risk of infinite recursion or inconsistent state if one side is updated without the other).