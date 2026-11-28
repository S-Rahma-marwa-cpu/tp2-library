package library;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
class LibraryTest {
    private static final LocalDate DAY = LocalDate.of(2025, 1, 1);
    private static final String ISBN = "978-0134685991";

    private Library readyLibrary() {
        Library library = new Library();
        library.addBook(new Book(ISBN, "Software Engineering", 2016));
        library.addCopy(ISBN, "C-001");
        library.registerMember(new Member("M-01", "First member"));
        return library;
    }

    @Test
    void lendMakesCopyUnavailableAndSetsDueDate() {
        Library library = readyLibrary();
        Loan loan = library.lend("M-01", "C-001", DAY);
        assertFalse(library.findCopy("C-001").isAvailable());
        assertEquals(DAY.plusDays(14), loan.getDueDate());
        assertTrue(loan.isOpen());
    }

    @Test
    void returnCopyMakesItAvailableAgain() {
        Library library = readyLibrary();
        library.lend("M-01", "C-001", DAY);
        library.returnCopy("C-001", DAY.plusDays(3));
        assertTrue(library.findCopy("C-001").isAvailable());
    }

    @Test
    void lendUnknownMemberThrows() {
        Library library = readyLibrary();
        assertThrows(IllegalArgumentException.class,
            () -> library.lend("M-99", "C-001", DAY));
    }

    @Test
    void lendUnknownCopyThrows() {
        Library library = readyLibrary();
        assertThrows(IllegalArgumentException.class,
            () -> library.lend("M-01", "C-999", DAY));
    }

    @Test
    void lendUnavailableCopyThrows() {
        Library library = readyLibrary();
        library.lend("M-01", "C-001", DAY);
        assertThrows(IllegalStateException.class,
            () -> library.lend("M-01", "C-001", DAY));
    }

    @Test
    void memberCannotHaveMoreThan5Loans() {
        Library library = readyLibrary();
        for (int i = 2; i <= 6; i++) {
            library.addCopy(ISBN, "C-00" + i);
        }
        for (int i = 1; i <= 5; i++) {
            library.lend("M-01", "C-00" + i, DAY);
        }
        assertThrows(IllegalStateException.class,
            () -> library.lend("M-01", "C-006", DAY));
    }
        @Test
    void searchByTitleShouldFindBookIgnoringCase() {
        Library library = new Library();
        library.addBook(new Book("ISBN-1", "Software Engineering", 2016));
        library.addBook(new Book("ISBN-2", "Cooking Basics", 2020));

        List<Book> result = library.searchByTitle("software");

        assertEquals(1, result.size());
        assertEquals("Software Engineering", result.get(0).getTitle());
    }
}