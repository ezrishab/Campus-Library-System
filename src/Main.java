import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        Library library = new Library();
        library.addBook(new Book(1, "Java: The Complete Reference", "Herbert Schildt"));
        library.addBook(new Book(2, "Database System Concepts", "Silberschatz"));
        library.addBook(new Book(3, "Operating System Concepts", "Silberschatz"));
        library.addMember(new Member(101, "Rishab Kumar"));

        System.out.println("Search 'java': " + library.searchBooks("java"));
        System.out.println("Books by Silberschatz: " + library.searchByAuthor("Silberschatz"));
        boolean issued = library.issueBook(1, 101, LocalDate.of(2026, 12, 1));
        System.out.println("Issued book 1: " + issued);
        int fine = library.returnBook(1, LocalDate.of(2026, 12, 20));
        System.out.println("Return fine: Rs." + fine);
        assert fine == 25;
        library.issueBook(2, 101, LocalDate.of(2026, 12, 1));
        System.out.println("Overdue on 2026-12-20: " + library.overdueBooks(LocalDate.of(2026, 12, 20)));
        System.out.println("Available books: " + library.availableCount());
        library.allBooks().forEach(System.out::println);
        System.out.println("Library demo completed.");
    }
}
