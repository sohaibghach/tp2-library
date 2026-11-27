package library.model;

import java.time.LocalDate;
import java.util.Objects;

public class Loan {
    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private final Member member;
    private final Copy copy;

    Loan(Member member, Copy copy, LocalDate loanDate) {
        this.member = Objects.requireNonNull(member);
        this.copy = Objects.requireNonNull(copy);
        this.loanDate = Objects.requireNonNull(loanDate);
        this.dueDate = loanDate.plusDays(14);
        this.returnDate = null;

        copy.setStatus(CopyStatus.BORROWED);
        member.addLoan(this);
        copy.addLoan(this);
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

    public Member getMember() {
        return member;
    }

    public Copy getCopy() {
        return copy;
    }

    public void close(LocalDate returnDate) {
        Objects.requireNonNull(returnDate, "Return date must not be null");
        if (this.returnDate != null) {
            throw new IllegalStateException("Loan is already closed");
        }
        this.returnDate = returnDate;
        this.copy.setStatus(CopyStatus.AVAILABLE);
    }

    public boolean isLate(LocalDate today) {
        Objects.requireNonNull(today, "Date must not be null");
        LocalDate referenceDate = (returnDate != null) ? returnDate : today;
        return referenceDate.isAfter(dueDate);
    }
}
