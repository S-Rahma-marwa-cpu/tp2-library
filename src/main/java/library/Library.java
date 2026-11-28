package library;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Library {
    private Map<String, Book> books = new HashMap<>();
    private Map<String, Copy> copies = new HashMap<>();
    private Map<String, Member> members = new HashMap<>();
    private List<Loan> loans = new ArrayList<>();

    public void addBook(Book book) {
        books.put(book.getIsbn(), book);
    }

    public void addCopy(String isbn, String inventoryNumber) {
        Book book = books.get(isbn);
        if (book == null) {
            throw new IllegalArgumentException("Unknown book: " + isbn);
        }
        copies.put(inventoryNumber, new Copy(inventoryNumber, book));
    }

    public void registerMember(Member member) {
        members.put(member.getNumber(), member);
    }

    public Copy findCopy(String inventoryNumber) {
        return copies.get(inventoryNumber);
    }

    public Loan lend(String memberNumber, String inventoryNumber, LocalDate today) {
        Member member = members.get(memberNumber);
        if (member == null) {
            throw new IllegalArgumentException("Unknown member: " + memberNumber);
        }
        Copy copy = copies.get(inventoryNumber);
        if (copy == null) {
            throw new IllegalArgumentException("Unknown copy: " + inventoryNumber);
        }
        if (!copy.isAvailable()) {
            throw new IllegalStateException("Copy not available: " + inventoryNumber);
        }

        int openLoans = 0;
        for (Loan l : loans) {
            if (l.getMember().getNumber().equals(memberNumber) && l.isOpen()) {
                openLoans++;
            }
        }
        if (openLoans >= 5) {
            throw new IllegalStateException("Member has already 5 loans in progress");
        }

        copy.setAvailable(false);
        Loan loan = new Loan(member, copy, today);
        loans.add(loan);
        return loan;
    }

    public void returnCopy(String inventoryNumber, LocalDate today) {
        Copy copy = copies.get(inventoryNumber);
        if (copy == null) {
            throw new IllegalArgumentException("Unknown copy: " + inventoryNumber);
        }
        for (Loan l : loans) {
            if (l.getCopy().getInventoryNumber().equals(inventoryNumber) && l.isOpen()) {
                l.setReturnDate(today);
                copy.setAvailable(true);
                return;
            }
        }
        throw new IllegalStateException("Copy is not on loan: " + inventoryNumber);
    }
        public List<Book> searchByTitle(String keyword) {
        List<Book> result = new ArrayList<>();
        for (Book b : books.values()) {
            if (b.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
                result.add(b);
            }
        }
        return result;
    }
}