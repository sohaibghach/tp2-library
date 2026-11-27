package library.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {

    @Test
    void testBookAuthorAndCopyAssociations() {
        Author a1 = new Author("Author 1");
        Author a2 = new Author("Author 2");
        Book b1 = new Book("978-0-00-000001-1", "Software Engineering", 2016, a1);
        b1.addAuthor(a2);

        assertEquals(2, b1.getAuthors().size());
        assertTrue(b1.getAuthors().contains(a1));
        assertTrue(b1.getAuthors().contains(a2));
        assertTrue(a1.getBooks().contains(b1));
        assertTrue(a2.getBooks().contains(b1));

        Copy c1 = new Copy("c-001", b1);
        Copy c2 = new Copy("c-002", b1);

        assertEquals(2, b1.getCopies().size());
        assertEquals(2, b1.availableCopies());
        assertEquals(b1, c1.getBook());
        assertTrue(c1.isAvailable());
    }

    @Test
    void testBorrowReturnAndLateCheck() {
        Author a1 = new Author("Author 1");
        Book b1 = new Book("978-0-00-000001-1", "Software Engineering", 2016, a1);
        Copy c1 = new Copy("c-001", b1);
        StudentMember s1 = new StudentMember("M-01", "Student 1", "s1@example.org", "L3");

        assertEquals(5, s1.maxLoans());
        assertTrue(s1.canBorrow());

        LocalDate loanDate = LocalDate.of(2026, 10, 1);
        Loan loan = s1.borrow(c1, loanDate);

        assertEquals(loanDate.plusDays(14), loan.getDueDate());
        assertEquals(CopyStatus.BORROWED, c1.getStatus());
        assertFalse(c1.isAvailable());
        assertEquals(loan, c1.getCurrentLoan());
        assertEquals(1, s1.getLoans().size());
        assertEquals(1, b1.availableCopies() + 1);

        // Not late on due date
        assertFalse(loan.isLate(LocalDate.of(2026, 10, 15)));
        // Late after due date
        assertTrue(loan.isLate(LocalDate.of(2026, 10, 16)));

        // Return copy on time
        loan.close(LocalDate.of(2026, 10, 15));
        assertEquals(CopyStatus.AVAILABLE, c1.getStatus());
        assertTrue(c1.isAvailable());
        assertNull(c1.getCurrentLoan());
        assertFalse(loan.isLate(LocalDate.of(2026, 10, 20)));
    }

    @Test
    void testMaxLoansLimitAndReservations() {
        Author a1 = new Author("Author 1");
        Book b1 = new Book("978-0-00-000001-1", "Software Engineering", 2016, a1);
        StudentMember s1 = new StudentMember("M-01", "Student 1", "s1@example.org", "L3");
        TeacherMember t1 = new TeacherMember("M-02", "Teacher 1", "t1@example.org", "CS");

        assertEquals(10, t1.maxLoans());

        // Student cannot borrow more than 5 copies
        for (int i = 1; i <= 5; i++) {
            Copy c = new Copy("c-00" + i, b1);
            s1.borrow(c, LocalDate.of(2026, 10, 1));
        }
        assertFalse(s1.canBorrow());

        Copy extraCopy = new Copy("c-006", b1);
        assertThrows(IllegalStateException.class, () -> s1.borrow(extraCopy, LocalDate.of(2026, 10, 1)));

        // Reservation order (firstReservation)
        Reservation r1 = t1.reserve(b1, LocalDate.of(2026, 10, 2));
        Reservation r2 = s1.reserve(b1, LocalDate.of(2026, 10, 3));

        assertEquals(r1, b1.firstReservation());
        assertEquals(2, b1.getReservations().size());
        assertTrue(t1.getReservations().contains(r1));
        assertTrue(s1.getReservations().contains(r2));
    }

    @Test
    void testUnmodifiableCollections() {
        Author a1 = new Author("Author 1");
        Book b1 = new Book("978-0-00-000001-1", "Software Engineering", 2016, a1);

        assertThrows(UnsupportedOperationException.class, () -> b1.getAuthors().add(new Author("Other")));
        assertThrows(UnsupportedOperationException.class, () -> a1.getBooks().clear());
    }
}
