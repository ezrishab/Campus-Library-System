import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class Library {
    static final int LOAN_DAYS = 14;
    static final int FINE_PER_DAY = 5;
    static final int MAX_BOOKS_PER_MEMBER = 3;

    private final Map<Integer, Book> books = new LinkedHashMap<>();
    private final Map<Integer, Member> members = new LinkedHashMap<>();
    private final Map<Integer, LocalDate> issueDates = new HashMap<>();
    private final Map<Integer, Queue<Integer>> reservations = new HashMap<>();
    private final Map<Integer, Integer> borrowers = new HashMap<>();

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
        if (!canBorrow(memberId)) return false;
        Queue<Integer> queue = reservations.get(bookId);
        if (queue != null && !queue.isEmpty()) {
            if (queue.peek() != memberId) return false;
            queue.poll();
        }
        book.setIssued(true);
        issueDates.put(bookId, date);
        borrowers.put(bookId, memberId);
        return true;
    }

    public int returnBook(int bookId, LocalDate returnDate) {
        Book book = books.get(bookId);
        if (book == null || !book.isIssued()) return -1;
        long days = ChronoUnit.DAYS.between(issueDates.get(bookId), returnDate);
        book.setIssued(false);
        issueDates.remove(bookId);
        borrowers.remove(bookId);
        return days <= LOAN_DAYS ? 0 : (int) (days - LOAN_DAYS) * FINE_PER_DAY;
    }

    public boolean reserveBook(int bookId, int memberId) {
        Book book = books.get(bookId);
        if (book == null || !members.containsKey(memberId) || !book.isIssued()) return false;
        Queue<Integer> queue = reservations.computeIfAbsent(bookId, k -> new ArrayDeque<>());
        if (queue.contains(memberId)) return false;
        queue.add(memberId);
        return true;
    }

    public List<Integer> reservationQueue(int bookId) {
        Queue<Integer> queue = reservations.get(bookId);
        return queue == null ? List.of() : List.copyOf(queue);
    }

    public int nextReservation(int bookId) {
        Queue<Integer> queue = reservations.get(bookId);
        return queue == null || queue.isEmpty() ? -1 : queue.peek();
    }

    public boolean cancelReservation(int bookId, int memberId) {
        Queue<Integer> queue = reservations.get(bookId);
        if (queue == null) return false;
        return queue.remove(memberId);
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

    public List<Book> booksIssuedTo(int memberId) {
        List<Book> result = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entry : borrowers.entrySet())
            if (entry.getValue() == memberId) result.add(books.get(entry.getKey()));
        return result;
    }

    public LocalDate dueDate(int bookId) {
        LocalDate issuedOn = issueDates.get(bookId);
        return issuedOn == null ? null : issuedOn.plusDays(LOAN_DAYS);
    }

    public LocalDate renewBook(int bookId, LocalDate today) {
        Book book = books.get(bookId);
        if (book == null || !book.isIssued()) return null;
        Queue<Integer> queue = reservations.get(bookId);
        if (queue != null && !queue.isEmpty()) return null;
        if (ChronoUnit.DAYS.between(issueDates.get(bookId), today) > LOAN_DAYS) return null;
        issueDates.put(bookId, today);
        return today.plusDays(LOAN_DAYS);
    }

    public int currentFine(int bookId, LocalDate today) {
        LocalDate issuedOn = issueDates.get(bookId);
        if (issuedOn == null) return -1;
        long days = ChronoUnit.DAYS.between(issuedOn, today);
        return days <= LOAN_DAYS ? 0 : (int) (days - LOAN_DAYS) * FINE_PER_DAY;
    }

    public int totalFineDue(int memberId, LocalDate today) {
        int total = 0;
        for (Book book : booksIssuedTo(memberId)) {
            int fine = currentFine(book.getId(), today);
            if (fine > 0) total += fine;
        }
        return total;
    }

    public boolean canBorrow(int memberId) {
        return members.containsKey(memberId)
            && booksIssuedTo(memberId).size() < MAX_BOOKS_PER_MEMBER;
    }

    public int remainingBorrowLimit(int memberId) {
        if (!members.containsKey(memberId)) return -1;
        return Math.max(0, MAX_BOOKS_PER_MEMBER - booksIssuedTo(memberId).size());
    }

    public long availableCount() {
        return books.values().stream().filter(b -> !b.isIssued()).count();
    }

    public Collection<Book> allBooks() { return books.values(); }
}
