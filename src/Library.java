import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class Library {
    static final int LOAN_DAYS = 14;
    static final int FINE_PER_DAY = 5; // rupees

    private final Map<Integer, Book> books = new LinkedHashMap<>();
    private final Map<Integer, Member> members = new LinkedHashMap<>();
    private final Map<Integer, LocalDate> issueDates = new HashMap<>(); // bookId -> issue date

    public void addBook(Book book) { books.put(book.getId(), book); }
    public void addMember(Member member) { members.put(member.getId(), member); }

    public List<Book> searchBooks(String keyword) {
        List<Book> result = new ArrayList<>();
        for (Book b : books.values())
            if (b.getTitle().toLowerCase().contains(keyword.toLowerCase())
                || b.getAuthor().toLowerCase().contains(keyword.toLowerCase()))
                result.add(b);
        return result;
    }

    public boolean issueBook(int bookId, int memberId, LocalDate date) {
        Book book = books.get(bookId);
        if (book == null || !members.containsKey(memberId) || book.isIssued()) return false;
        book.setIssued(true);
        issueDates.put(bookId, date);
        return true;
    }

    /** Returns the late fine in rupees, or -1 if the book was not issued. */
    public int returnBook(int bookId, LocalDate returnDate) {
        Book book = books.get(bookId);
        if (book == null || !book.isIssued()) return -1;
        long days = ChronoUnit.DAYS.between(issueDates.get(bookId), returnDate);
        book.setIssued(false);
        issueDates.remove(bookId);
        return days <= LOAN_DAYS ? 0 : (int) (days - LOAN_DAYS) * FINE_PER_DAY;
    }

    public Collection<Book> allBooks() { return books.values(); }
}
