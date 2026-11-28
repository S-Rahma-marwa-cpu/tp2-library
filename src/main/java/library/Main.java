package library;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        Library library = new Library();

        // 1. نزيدو كتاب و نسخة و عضو
        library.addBook(new Book("978-0134685991", "Software Engineering", 2016));
        library.addCopy("978-0134685991", "C-001");
        library.registerMember(new Member("M-01", "First member"));

        LocalDate today = LocalDate.of(2025, 1, 1);

        // 2. نديرو إعارة
        System.out.println("Before lend, available? " + library.findCopy("C-001").isAvailable());
        Loan loan = library.lend("M-01", "C-001", today);
        System.out.println("Lent to M-01, due date: " + loan.getDueDate());
        System.out.println("After lend, available? " + library.findCopy("C-001").isAvailable());

        // 3. نحاولو نعاودو نسلفو نفس النسخة - لازم يرفض
        try {
            library.lend("M-01", "C-001", today);
        } catch (IllegalStateException e) {
            System.out.println("Second lend refused: " + e.getMessage());
        }

        // 4. نرجعو النسخة
        library.returnCopy("C-001", today.plusDays(3));
        System.out.println("After return, available? " + library.findCopy("C-001").isAvailable());
        System.out.println("Loan still open? " + loan.isOpen());
    }
}