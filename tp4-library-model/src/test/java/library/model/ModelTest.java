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

        assertFalse(loan.isLate(LocalDate.of(2026, 10, 15)));
        assertTrue(loan.isLate(LocalDate.of(2026, 10, 16)));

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

        for (int i = 1; i <= 5; i++) {
            Copy c = new Copy("c-00" + i, b1);
            s1.borrow(c, LocalDate.of(2026, 10, 1));
        }
        assertFalse(s1.canBorrow());

        Copy extraCopy = new Copy("c-006", b1);
        assertThrows(IllegalStateException.class, () -> s1.borrow(extraCopy, LocalDate.of(2026, 10, 1)));

        Reservation rLater = t1.reserve(b1, LocalDate.of(2026, 10, 5));
        Reservation rEarlier = s1.reserve(b1, LocalDate.of(2026, 10, 2));

        assertEquals(rEarlier, b1.firstReservation());
        assertEquals(2, b1.getReservations().size());
        assertTrue(t1.getReservations().contains(rLater));
        assertTrue(s1.getReservations().contains(rEarlier));
    }

    @Test
    void testCopyCannotBeBorrowedTwice() {
        Author a1 = new Author("Author 1");
        Book b1 = new Book("978-0-00-000001-1", "Software Engineering", 2016, a1);
        Copy c1 = new Copy("c-001", b1);
        StudentMember s1 = new StudentMember("M-01", "Student 1", "s1@example.org", "L3");
        StudentMember s2 = new StudentMember("M-02", "Student 2", "s2@example.org", "L3");

        s1.borrow(c1, LocalDate.of(2026, 10, 1));

        assertFalse(c1.isAvailable());
        assertThrows(IllegalStateException.class, () -> s2.borrow(c1, LocalDate.of(2026, 10, 2)));
        assertThrows(IllegalStateException.class, () -> s1.borrow(c1, LocalDate.of(2026, 10, 2)));
    }

    @Test
    void testTeacherCanBorrowTenBooks() {
        Author a1 = new Author("Author 1");
        Book b1 = new Book("978-0-00-000001-1", "Software Engineering", 2016, a1);
        TeacherMember t1 = new TeacherMember("M-10", "Teacher 1", "t1@example.org", "CS");

        assertEquals(10, t1.maxLoans());

        for (int i = 1; i <= 10; i++) {
            Book book = new Book("978-0-00-00001" + i + "-1", "Book " + i, 2020 + i, a1);
            Copy copy = new Copy("c-t-" + i, book);
            t1.borrow(copy, LocalDate.of(2026, 10, 1));
        }

        assertEquals(10, t1.getLoans().size());
        assertFalse(t1.canBorrow());

        Copy eleventhCopy = new Copy("c-t-11", b1);
        assertThrows(IllegalStateException.class, () -> t1.borrow(eleventhCopy, LocalDate.of(2026, 10, 1)));
    }

    @Test
    void testMarkLostOnlyWhenAvailable() {
        Author a1 = new Author("Author 1");
        Book b1 = new Book("978-0-00-000001-1", "Software Engineering", 2016, a1);
        Copy availableCopy = new Copy("c-avail", b1);
        Copy borrowedCopy = new Copy("c-borr", b1);
        StudentMember s1 = new StudentMember("M-01", "Student 1", "s1@example.org", "L3");

        availableCopy.markLost();
        assertEquals(CopyStatus.LOST, availableCopy.getStatus());
        assertFalse(availableCopy.isAvailable());

        s1.borrow(borrowedCopy, LocalDate.of(2026, 10, 1));
        assertThrows(IllegalStateException.class, borrowedCopy::markLost);
        assertEquals(CopyStatus.BORROWED, borrowedCopy.getStatus());
    }

    @Test
    void testCompleteObjectDiagramScenario() {
        Author a1 = new Author("Ian Sommerville");
        Book b1 = new Book("978-0-13-394303-0", "Software Engineering", 2015, a1);
        Copy c1 = new Copy("copy-1", b1);
        Copy c2 = new Copy("copy-2", b1);

        StudentMember s1 = new StudentMember("S-100", "Amine", "amine@univ.dz", "M1");
        TeacherMember t1 = new TeacherMember("T-200", "Dr. Nadia", "nadia@univ.dz", "Informatique");

        assertEquals(2, b1.availableCopies());

        Loan loan1 = s1.borrow(c1, LocalDate.of(2026, 10, 1));
        assertEquals(1, b1.availableCopies());
        assertEquals(CopyStatus.BORROWED, c1.getStatus());

        Reservation rLater = t1.reserve(b1, LocalDate.of(2026, 10, 3));
        Reservation rEarlier = s1.reserve(b1, LocalDate.of(2026, 10, 2));
        assertEquals(rEarlier, b1.firstReservation());

        Loan loan2 = t1.borrow(c2, LocalDate.of(2026, 10, 4));
        assertEquals(0, b1.availableCopies());

        loan1.close(LocalDate.of(2026, 10, 10));
        assertEquals(CopyStatus.AVAILABLE, c1.getStatus());
        assertEquals(1, b1.availableCopies());
        assertFalse(loan1.isLate(LocalDate.of(2026, 10, 10)));
        assertTrue(loan2.isLate(LocalDate.of(2026, 10, 20)));
    }

    @Test
    void testUnmodifiableListsReturnedByGetters() {
        Author a1 = new Author("Author 1");
        Book b1 = new Book("978-0-00-000001-1", "Software Engineering", 2016, a1);
        Copy c1 = new Copy("c-001", b1);
        StudentMember s1 = new StudentMember("M-01", "Student 1", "s1@example.org", "L3");
        Loan loan = s1.borrow(c1, LocalDate.of(2026, 10, 1));
        Reservation res = s1.reserve(b1, LocalDate.of(2026, 10, 2));

        assertThrows(UnsupportedOperationException.class, () -> b1.getAuthors().add(a1));
        assertThrows(UnsupportedOperationException.class, () -> b1.getCopies().add(c1));
        assertThrows(UnsupportedOperationException.class, () -> b1.getReservations().add(res));
        assertThrows(UnsupportedOperationException.class, () -> a1.getBooks().add(b1));
        assertThrows(UnsupportedOperationException.class, () -> c1.getLoans().add(loan));
        assertThrows(UnsupportedOperationException.class, () -> s1.getLoans().add(loan));
        assertThrows(UnsupportedOperationException.class, () -> s1.getReservations().add(res));
    }
}
