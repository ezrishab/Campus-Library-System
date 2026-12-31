import java.time.LocalDate;

public class LibraryTest {
    private static Library sampleLibrary() {
        Library library = new Library();
        library.addBook(new Book(1, "Java: The Complete Reference", "Herbert Schildt"));
        library.addBook(new Book(2, "Database System Concepts", "Silberschatz"));
        library.addMember(new Member(101, "Rishab Kumar"));
        return library;
    }

    public static void main(String[] args) {
        Library library = sampleLibrary();
        LocalDate issuedOn = LocalDate.of(2026, 12, 1);

        assert library.searchBooks("JAVA").size() == 1 : "search should ignore case";
        assert library.searchByAuthor("silberschatz").size() == 1 : "author search should match";
        assert library.availableCount() == 2 : "both books start available";

        assert !library.issueBook(99, 101, issuedOn) : "unknown book cannot be issued";
        assert !library.issueBook(1, 999, issuedOn) : "unknown member cannot borrow";
        assert library.issueBook(1, 101, issuedOn) : "available book should issue";
        assert !library.issueBook(1, 101, issuedOn) : "issued book cannot issue twice";
        assert library.availableCount() == 1 : "one book remains available";

        assert library.overdueBooks(issuedOn.plusDays(14)).isEmpty()
            : "day 14 is still within the loan period";
        assert library.overdueBooks(issuedOn.plusDays(15)).size() == 1
            : "day 15 is overdue";

        assert library.returnBook(1, issuedOn.plusDays(14)) == 0
            : "returning on day 14 has no fine";
        assert library.returnBook(1, issuedOn.plusDays(20)) == -1
            : "a returned book cannot be returned again";

        assert library.issueBook(2, 101, issuedOn) : "second book should issue";
        assert library.returnBook(2, issuedOn.plusDays(15)) == 5
            : "one late day costs Rs.5";
        assert library.availableCount() == 2 : "all books are back";

        System.out.println("All LibraryTest checks passed.");
    }
}
