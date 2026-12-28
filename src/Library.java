import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class Library {
    static final int LOAN_DAYS = 14;
    static final int FINE_PER_DAY = 5;

    private final Map<Integer, Book> books = new LinkedHashMap<>();
    private final Map<Integer, Member> members = new LinkedHashMap<>();
    private final Map<Integer, LocalDate> issueDates = new HashMap<>();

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

    public int returnBook(int bookId, LocalDate returnDate) {
        Book book = books.get(bookId);
        if (book == null || !book.isIssued()) return -1;
        long days = ChronoUnit.DAYS.between(issueDates.get(bookId), returnDate);
        book.setIssued(false);
        issueDates.remove(bookId);
        return days <= LOAN_DAYS ? 0 : (int) (days - LOAN_DAYS) * FINE_PER_DAY;
    }

    public List<Book> searchByAuthor(String author) {
        List<Book> result = new ArrayList<>();
        for (Book b : books.values())
            if (b.getAuthor().toLowerCase().contains(author.toLowerCase()))
                result.add(b);
        return result;
    }

    public List<Book> overdueBooks(LocalDate today) {
        List<Book> result = new ArrayList<>();
        for (Map.Entry<Integer, LocalDate> entry : issueDates.entrySet()) {
            long days = ChronoUnit.DAYS.between(entry.getValue(), today);
            if (days > LOAN_DAYS) result.add(books.get(entry.getKey()));
        }
        return result;
    }

    public long availableCount() {
        return books.values().stream().filter(b -> !b.isIssued()).count();
    }

    public Collection<Book> allBooks() { return books.values(); }
}
