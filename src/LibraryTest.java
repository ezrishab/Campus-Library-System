import java.time.LocalDate;
import java.util.List;

public class LibraryTest {
    private static Library sampleLibrary() {
        Library library = new Library();
        library.addBook(new Book(1, "Java: The Complete Reference", "Herbert Schildt"));
        library.addBook(new Book(2, "Database System Concepts", "Silberschatz"));
        library.addMember(new Member(101, "Rishab Kumar"));
        library.addMember(new Member(102, "Member Two"));
        library.addMember(new Member(103, "Member Three"));
        return library;
    }

    public static void main(String[] args) {
        Library library = sampleLibrary();
        LocalDate issuedOn = LocalDate.of(2026, 12, 1);

        assert library.searchBooks("JAVA").size() == 1 : "search should ignore case";
        assert library.searchByAuthor("silberschatz").size() == 1 : "author search should match";
        assert library.availableCount() == 2 : "both books start available";

        assert !library.reserveBook(1, 102) : "available book needs no reservation";
        assert !library.issueBook(99, 101, issuedOn) : "unknown book cannot be issued";
        assert !library.issueBook(1, 999, issuedOn) : "unknown member cannot borrow";
        assert library.issueBook(1, 101, issuedOn) : "available book should issue";
        assert !library.issueBook(1, 101, issuedOn) : "issued book cannot issue twice";
        assert library.availableCount() == 1 : "one book remains available";
        assert library.booksIssuedTo(101).size() == 1
            && library.booksIssuedTo(101).get(0).getId() == 1
            : "member loan list should show the issued book";
        assert library.booksIssuedTo(102).isEmpty() : "other member has no loans yet";
        assert issuedOn.plusDays(14).equals(library.dueDate(1))
            : "due date is 14 days after issue";
        assert library.dueDate(2) == null : "available book has no due date";

        assert library.reserveBook(1, 102) : "issued book can be reserved";
        assert library.reserveBook(1, 103) : "second member joins the queue";
        assert !library.reserveBook(1, 102) : "duplicate reservation is rejected";
        assert !library.reserveBook(99, 102) : "unknown book cannot be reserved";
        assert !library.reserveBook(1, 999) : "unknown member cannot reserve";
        assert library.reservationQueue(1).equals(List.of(102, 103))
            : "reservations keep first-in first-out order";
        assert library.nextReservation(1) == 102 : "first in queue is next";
        assert library.nextReservation(2) == -1 : "no queue means no next reservation";

        assert library.overdueBooks(issuedOn.plusDays(14)).isEmpty()
            : "day 14 is still within the loan period";
        assert library.overdueBooks(issuedOn.plusDays(15)).size() == 1
            : "day 15 is overdue";

        assert library.returnBook(1, issuedOn.plusDays(14)) == 0
            : "returning on day 14 has no fine";
        assert library.returnBook(1, issuedOn.plusDays(20)) == -1
            : "a returned book cannot be returned again";

        assert !library.issueBook(1, 103, issuedOn.plusDays(15))
            : "book is held for the first member in the queue";
        assert library.issueBook(1, 102, issuedOn.plusDays(15))
            : "first member in queue can borrow after return";
        assert library.reservationQueue(1).equals(List.of(103))
            : "borrowing removes the member from the queue";
        assert library.returnBook(1, issuedOn.plusDays(16)) == 0
            : "queued borrower returns on time with no fine";

        assert library.issueBook(1, 103, issuedOn.plusDays(17))
            : "last member in queue borrows next";
        assert library.returnBook(1, issuedOn.plusDays(18)) == 0
            : "last queued borrower returns on time";
        assert library.reservationQueue(1).isEmpty() : "queue is now empty";

        assert library.renewBook(1, issuedOn.plusDays(20)) == null
            : "available book cannot be renewed";
        assert library.issueBook(1, 101, issuedOn.plusDays(20))
            : "book can issue again for renewal checks";
        assert library.currentFine(1, issuedOn.plusDays(34)) == 0
            : "no fine on the due date";
        assert library.currentFine(1, issuedOn.plusDays(36)) == 10
            : "two late days show a Rs.10 fine before return";
        assert library.currentFine(2, issuedOn) == -1
            : "available book has no current fine";
        assert issuedOn.plusDays(44).equals(library.renewBook(1, issuedOn.plusDays(30)))
            : "renewal extends the due date by 14 days from today";
        assert issuedOn.plusDays(44).equals(library.dueDate(1))
            : "due date reflects the renewal";
        assert library.reserveBook(1, 102) : "renewed book can be reserved";
        assert library.renewBook(1, issuedOn.plusDays(31)) == null
            : "a reserved book cannot be renewed";
        assert library.returnBook(1, issuedOn.plusDays(44)) == 0
            : "renewed book returns on its new due date with no fine";
        assert library.issueBook(1, 102, issuedOn.plusDays(45))
            : "first in queue borrows after the renewed loan ends";
        assert library.returnBook(1, issuedOn.plusDays(46)) == 0
            : "queued borrower returns the renewed book on time";

        assert library.issueBook(1, 101, issuedOn) : "first book issues for total fine checks";
        assert library.issueBook(2, 101, issuedOn) : "second book should issue";
        assert library.totalFineDue(101, issuedOn.plusDays(14)) == 0
            : "no total fine on the due date";
        assert library.totalFineDue(101, issuedOn.plusDays(16)) == 20
            : "two books two days late total Rs.20";
        assert library.totalFineDue(102, issuedOn.plusDays(16)) == 0
            : "member with no loans owes no fine";
        assert library.returnBook(1, issuedOn.plusDays(16)) == 10
            : "first book returns with a Rs.10 fine";
        assert library.returnBook(2, issuedOn.plusDays(15)) == 5
            : "one late day costs Rs.5";
        assert library.availableCount() == 2 : "all books are back";
        assert library.booksIssuedTo(101).isEmpty() : "returned books leave the loan list";
        assert library.dueDate(2) == null : "due date clears after return";

        Library limitLibrary = new Library();
        for (int i = 1; i <= 4; i++)
            limitLibrary.addBook(new Book(i, "Book " + i, "Author " + i));
        limitLibrary.addMember(new Member(201, "Limit Member"));
        assert limitLibrary.canBorrow(201) : "new member can borrow";
        assert limitLibrary.remainingBorrowLimit(201) == 3
            : "new member can borrow three books";
        assert !limitLibrary.canBorrow(999) : "unknown member cannot borrow";
        assert limitLibrary.remainingBorrowLimit(999) == -1
            : "unknown member has no borrow limit";
        assert limitLibrary.issueBook(1, 201, issuedOn) : "first book issues";
        assert limitLibrary.issueBook(2, 201, issuedOn) : "second book issues";
        assert limitLibrary.remainingBorrowLimit(201) == 1
            : "one borrow slot remains";
        assert limitLibrary.issueBook(3, 201, issuedOn) : "third book issues";
        assert !limitLibrary.canBorrow(201) : "member at the limit cannot borrow more";
        assert limitLibrary.remainingBorrowLimit(201) == 0
            : "no borrow slots remain at the limit";
        assert !limitLibrary.issueBook(4, 201, issuedOn)
            : "fourth book is blocked by the borrow limit";
        assert limitLibrary.returnBook(1, issuedOn.plusDays(1)) == 0
            : "returning a book frees a borrow slot";
        assert limitLibrary.canBorrow(201) : "member can borrow again after return";
        assert limitLibrary.issueBook(4, 201, issuedOn.plusDays(1))
            : "fourth book issues after a return";

        Library cancelLibrary = sampleLibrary();
        assert cancelLibrary.issueBook(1, 101, issuedOn)
            : "book issues for reservation cancel checks";
        assert cancelLibrary.reserveBook(1, 102) : "first member reserves";
        assert cancelLibrary.reserveBook(1, 103) : "second member reserves";
        assert !cancelLibrary.cancelReservation(1, 101)
            : "member not in queue cannot cancel";
        assert !cancelLibrary.cancelReservation(99, 102)
            : "unknown book has no reservation to cancel";
        assert cancelLibrary.cancelReservation(1, 102)
            : "first member cancels their reservation";
        assert cancelLibrary.reservationQueue(1).equals(List.of(103))
            : "remaining queue keeps its order after cancel";
        assert cancelLibrary.nextReservation(1) == 103
            : "next member moves to the front after cancel";
        assert cancelLibrary.returnBook(1, issuedOn.plusDays(1)) == 0
            : "book returns after cancel checks";
        assert cancelLibrary.issueBook(1, 103, issuedOn.plusDays(2))
            : "new front of queue can borrow after return";

        System.out.println("All LibraryTest checks passed.");
    }
}
