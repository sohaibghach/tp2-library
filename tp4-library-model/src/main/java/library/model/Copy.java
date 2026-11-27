package library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Copy {
    private final String inventoryNumber;
    private CopyStatus status;
    private final Book book;
    private final List<Loan> loans = new ArrayList<>();

    public Copy(String inventoryNumber, Book book) {
        this.inventoryNumber = Objects.requireNonNull(inventoryNumber, "Inventory number must not be null");
        this.book = Objects.requireNonNull(book, "Book must not be null");
        this.status = CopyStatus.AVAILABLE;
        this.book.addCopy(this);
    }

    public String getInventoryNumber() {
        return inventoryNumber;
    }

    public CopyStatus getStatus() {
        return status;
    }

    void setStatus(CopyStatus status) {
        this.status = Objects.requireNonNull(status);
    }

    public Book getBook() {
        return book;
    }

    public boolean isAvailable() {
        return status == CopyStatus.AVAILABLE;
    }

    void addLoan(Loan loan) {
        if (loan != null && !loans.contains(loan)) {
            loans.add(loan);
        }
    }

    public List<Loan> getLoans() {
        return Collections.unmodifiableList(loans);
    }

    public Loan getCurrentLoan() {
        for (int i = loans.size() - 1; i >= 0; i--) {
            Loan loan = loans.get(i);
            if (loan.getReturnDate() == null) {
                return loan;
            }
        }
        return null;
    }

    public void markLost() {
        if (!isAvailable()) {
            throw new IllegalStateException("Only an available copy can be marked lost");
        }
        this.status = CopyStatus.LOST;
    }
}
