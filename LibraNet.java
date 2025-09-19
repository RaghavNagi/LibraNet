import java.util.*;

interface Playable {
    void play();
}

class ItemNotAvailableException extends Exception {
    public ItemNotAvailableException(String message) {
        super(message);
    }
}

class InvalidBorrowDurationException extends Exception {
    public InvalidBorrowDurationException(String message) {
        super(message);
    }
}

abstract class LibraryItem {
    protected int id;
    protected String title;
    protected String author;
    protected boolean available;

    public LibraryItem(int id, String title, String author) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.available = true;
    }

    public void borrow() throws ItemNotAvailableException {
        if (!available) {
            throw new ItemNotAvailableException(title + " is currently not available.");
        }
        available = false;
    }

    public void returnItem() {
        available = true;
    }

    public boolean checkAvailability() {
        return available;
    }

    // calculates fine (10 rs per day)
    public double calculateFine(int daysLate) {
        return daysLate * 10.0;
    }

    public int parseDuration(String duration) throws InvalidBorrowDurationException {
        try {
            return Integer.parseInt(duration);
        } catch (NumberFormatException e) {
            throw new InvalidBorrowDurationException("Invalid duration format: " + duration);
        }
    }

    public abstract void displayInfo();
}

class Book extends LibraryItem {
    private int pageCount;

    public Book(int id, String title, String author, int pageCount) {
        super(id, title, author);
        this.pageCount = pageCount;
    }

    public int getPageCount() {
        return pageCount;
    }

    @Override
    public void displayInfo() {
        System.out.println("Book: " + title + " by " + author + ", Pages: " + pageCount);
    }
}

class AudioBook extends LibraryItem implements Playable {
    private int duration;

    public AudioBook(int id, String title, String author, int duration) {
        super(id, title, author);
        this.duration = duration;
    }

    public int getDuration() {
        return duration;
    }

    @Override
    public void play() {
        System.out.println("Playing audiobook: " + title + " (" + duration + " mins)");
    }

    @Override
    public void displayInfo() {
        System.out.println("AudioBook: " + title + " by " + author + ", Duration: " + duration + " mins");
    }
}

class EMagazine extends LibraryItem {
    private int issueNumber;

    public EMagazine(int id, String title, String author, int issueNumber) {
        super(id, title, author);
        this.issueNumber = issueNumber;
    }

    public void archiveIssue() {
        System.out.println("Archiving issue #" + issueNumber + " of " + title);
    }

    @Override
    public void displayInfo() {
        System.out.println("E-Magazine: " + title + " Issue: " + issueNumber);
    }
}

class LibraryManager {
    private Map<Integer, Double> fines = new HashMap<>();
    private List<LibraryItem> items = new ArrayList<>();

    public void addItem(LibraryItem item) {
        items.add(item);
    }

    public void borrowItem(int itemId, String duration)
            throws ItemNotAvailableException, InvalidBorrowDurationException {
        LibraryItem item = searchByItem(itemId);
        if (item == null) {
            System.out.println("Item with ID " + itemId + " not found.");
            return;
        }
        int borrowDays = item.parseDuration(duration);
        item.borrow();
        System.out.println(item.title + " borrowed for " + borrowDays + " days.");
    }

    public void returnItem(int itemId, int daysLate) {
        LibraryItem item = searchByItem(itemId);
        if (item == null) {
            System.out.println("Item with ID " + itemId + " not found.");
            return;
        }
        item.returnItem();
        double fine = item.calculateFine(daysLate);
        if (fine > 0) {
            recordFine(itemId, fine);
            System.out.println("Fine for " + item.title + ": Rs." + fine);
        } else {
            System.out.println(item.title + " returned with no fine.");
        }
    }

    public LibraryItem searchByItem(int itemId) {
        for (LibraryItem item : items) {
            if (item.id == itemId) {
                return item;
            }
        }
        return null;
    }

    public List<LibraryItem> searchByType(Class<?> type) {
        List<LibraryItem> result = new ArrayList<>();
        for (LibraryItem item : items) {
            if (type.isInstance(item)) {
                result.add(item);
            }
        }
        return result;
    }

    private void recordFine(int itemId, double fine) {
        fines.put(itemId, fines.getOrDefault(itemId, 0.0) + fine);
    }

    public double getFine(int itemId) {
        return fines.getOrDefault(itemId, 0.0);
    }
}

public class LibraNet {
    public static void main(String[] args) {
        LibraryManager manager = new LibraryManager();

        Book b1 = new Book(101, "Java Programming", "James Gosling", 500);
        AudioBook a1 = new AudioBook(102, "Clean Code", "Robert C. Martin", 720);
        EMagazine m1 = new EMagazine(103, "Tech Monthly", "TechPress", 45);

        manager.addItem(b1);
        manager.addItem(a1);
        manager.addItem(m1);

        try {
            manager.borrowItem(101, "7");
            manager.borrowItem(102, "5");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        manager.returnItem(101, 2);
        manager.returnItem(102, 0);

        // Search by type
        System.out.println("\nAll Books:");
        for (LibraryItem item : manager.searchByType(Book.class)) {
            item.displayInfo();
        }

        // Search by ID
        LibraryItem found = manager.searchByItem(103);
        if (found != null) {
            found.displayInfo();
        }

        System.out.println("\nTotal fine for Book ID 101: Rs." + manager.getFine(101));
    }
}