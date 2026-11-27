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

    protected Member(String memberNumber, String name, String email) {
        this.memberNumber = Objects.requireNonNull(memberNumber, "Member number must not be null");
        this.name = Objects.requireNonNull(name, "Name must not be null");
        this.email = Objects.requireNonNull(email, "Email must not be null");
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

    public abstract int maxLoans();

    public boolean canBorrow() {
        int activeLoans = 0;
        for (Loan loan : loans) {
            if (loan.getReturnDate() == null) {
                activeLoans++;
            }
        }
        return activeLoans < maxLoans();
    }

    public Loan borrow(Copy copy, LocalDate loanDate) {
        Objects.requireNonNull(copy, "Copy must not be null");
        Objects.requireNonNull(loanDate, "Loan date must not be null");
        if (!canBorrow()) {
            throw new IllegalStateException("Member has reached maximum allowed loans");
        }
        if (!copy.isAvailable()) {
            throw new IllegalStateException("Copy is not available");
        }
        return new Loan(this, copy, loanDate);
    }

    public Reservation reserve(Book book, LocalDate date) {
        Objects.requireNonNull(book, "Book must not be null");
        Objects.requireNonNull(date, "Reservation date must not be null");
        return new Reservation(this, book, date);
    }

    void addLoan(Loan loan) {
        if (loan != null && !loans.contains(loan)) {
            loans.add(loan);
        }
    }

    public List<Loan> getLoans() {
        return Collections.unmodifiableList(loans);
    }

    void addReservation(Reservation reservation) {
        if (reservation != null && !reservations.contains(reservation)) {
            reservations.add(reservation);
        }
    }

    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }
}
