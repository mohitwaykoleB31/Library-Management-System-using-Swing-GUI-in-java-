
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

// ---------------- Main GUI Class ----------------
public class LibraryGUI {

    private final BookServiceImpl service = new BookServiceImpl();
    private final JFrame frame = new JFrame("📚 Library Management System");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Title", "Author", "Year", "Qty", "Type"}, 0);
    private final JTable table = new JTable(tableModel);

    public LibraryGUI() {
        frame.setSize(950, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(10, 10));

        // Top panel with buttons
        JPanel buttonPanel = new JPanel(new GridLayout(1, 8, 10, 10));
        String[] buttons = {"Add Book", "Show All", "Show Available", "Borrow", "Return", "Recommend", "History", "Exit"};
        for (String b : buttons) {
            JButton btn = new JButton(b);
            btn.setFont(FontStyle.buttonFont());
            btn.setBackground(b.equals("Recommend") ? new Color(255, 140, 0) : new Color(70, 130, 180));
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
            btn.addActionListener(e -> handleAction(b));
            buttonPanel.add(btn);
        }

        // Table setup
        table.getTableHeader().setForeground(Color.WHITE);
        table.setForeground(Color.WHITE);
        table.setRowHeight(25);
        table.setDefaultRenderer(Object.class, new QtyCellRenderer());
        JScrollPane scrollPane = new JScrollPane(table);

        frame.add(buttonPanel, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);

        // Preload table with all books
        showBooks(service.getAllBooks());

        frame.setVisible(true);
    }

    private void handleAction(String action) {
        switch (action) {
            case "Add Book" -> {
                service.addBookGUI();
                showBooks(service.getAllBooks());
            }
            case "Show All" ->
                showBooks(service.getAllBooks());
            case "Show Available" ->
                showBooks(service.getAvailableBooks());
            case "Borrow" -> {
                Book borrowed = service.borrowBookGUI();
                if (borrowed != null) {
                    History.addRecord("Borrowed", borrowed.getId(), borrowed.getTitle());
                }
                showBooks(service.getAllBooks());
            }
            case "Return" -> {
                Book returned = service.returnBookGUI();
                if (returned != null) {
                    History.addRecord("Returned", returned.getId(), returned.getTitle());
                }
                showBooks(service.getAllBooks());
            }
            case "Recommend" -> {
                String topic = JOptionPane.showInputDialog("Enter topic or keyword to get recommendations:");
                if (topic != null && !topic.isEmpty()) {
                    BookRecommendationService.recommend(service.getAllBooks(), topic);
                }
            }
            case "History" ->
                History.showHistory();
            case "Exit" ->
                System.exit(0);
        }
    }

    private void showBooks(List<Book> books) {
        tableModel.setRowCount(0);
        for (Book b : books) {
            tableModel.addRow(new Object[]{
                b.getId(), b.getTitle(), b.getAuthor(), b.getPublishYear(), b.getQuantity(), b.getGenre()
            });
        }
    }

    public static void main(String[] args) {
        // Optionally apply EnhancedUI before launching:
        EnhancedUI.apply();

        SwingUtilities.invokeLater(LibraryGUI::new);
    }
}

// ---------------- Book Class ----------------
class Book {

    private final String id, title, author, publishYear, description, genre;
    private int quantity;

    public Book(String id, String title, String author, String publishYear, int quantity, String description, String genre) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.publishYear = publishYear;
        this.quantity = quantity;
        this.description = description == null ? "" : description;
        this.genre = genre == null ? "" : genre;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getPublishYear() {
        return publishYear;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getDescription() {
        return description;
    }

    public String getGenre() {
        return genre;
    }
}

// ---------------- Validator ----------------
class Validator {

    private static final java.util.regex.Pattern ID_PATTERN = java.util.regex.Pattern.compile("^B\\d{3}$");
    private static final java.util.regex.Pattern TEXT_PATTERN = java.util.regex.Pattern.compile("^[a-zA-Z0-9 &'\\-]+$");
    private static final java.util.regex.Pattern YEAR_PATTERN = java.util.regex.Pattern.compile("^-?\\d{1,4}$");

    public String validateId(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Input cancelled or empty.");
        }
        input = input.trim();
        if (ID_PATTERN.matcher(input).matches()) {
            return input;
        }
        throw new IllegalArgumentException("Invalid Book ID! Format: B001");
    }

    public String validateText(String input, String type) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException(type + " cannot be empty.");
        }
        input = input.trim();
        if (TEXT_PATTERN.matcher(input).matches()) {
            return input;
        }
        throw new IllegalArgumentException("Invalid " + type + "!");
    }

    public String validateYear(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Year cannot be empty.");
        }
        input = input.trim();
        if (YEAR_PATTERN.matcher(input).matches()) {
            return input;
        }
        throw new IllegalArgumentException("Invalid Year!");
    }
}

// ---------------- PreloadBooks ----------------
class PreloadBooks {

    public static void load(List<Book> books) {
        // Add all 50 books here (keep your existing list)
        books.add(new Book("B001",
                "To Kill a Mockingbird",
                "Harper Lee",
                "1960",
                5,
                "",
                "Fiction"));

        books.add(new Book("B002",
                "1984",
                "George Orwell",
                "1949",
                5,
                "",
                "Dystopian"));

        books.add(new Book("B003",
                "Pride and Prejudice",
                "Jane Austen",
                "1813",
                5,
                "",
                "Classic"));

        books.add(new Book("B004",
                "The Great Gatsby",
                "F. Scott Fitzgerald",
                "1925",
                5,
                "",
                "Classic"));

        books.add(new Book("B005",
                "Moby-Dick",
                "Herman Melville",
                "1851",
                5,
                "",
                "Adventure"));

        books.add(new Book("B006",
                "War and Peace",
                "Leo Tolstoy",
                "1869",
                5,
                "",
                "Historical"));

        books.add(new Book("B007",
                "Crime and Punishment",
                "Fyodor Dostoevsky",
                "1866",
                5,
                "",
                "Crime"));

        books.add(new Book("B008",
                "Jane Eyre",
                "Charlotte Brontë",
                "1847",
                5,
                "",
                "Romance"));

        books.add(new Book("B009",
                "Wuthering Heights",
                "Emily Brontë",
                "1847",
                5,
                "",
                "Romance"));

        books.add(new Book("B010",
                "The Catcher in the Rye",
                "J.D. Salinger",
                "1951",
                5,
                "",
                "Fiction"));

        books.add(new Book("B011",
                "Brave New World",
                "Aldous Huxley",
                "1932",
                5,
                "",
                "Dystopian"));

        books.add(new Book("B012",
                "The Hobbit",
                "J.R.R. Tolkien",
                "1937",
                5,
                "",
                "Fantasy"));

        books.add(new Book("B013",
                "Fahrenheit 451",
                "Ray Bradbury",
                "1953",
                5,
                "",
                "Dystopian"));

        books.add(new Book("B014",
                "The Odyssey",
                "Homer",
                "-800",
                5,
                "",
                "Epic"));

        books.add(new Book("B015",
                "The Iliad",
                "Homer",
                "-750",
                5,
                "",
                "Epic"));

        books.add(new Book("B016",
                "Les Misérables",
                "Victor Hugo",
                "1862",
                5,
                "",
                "Historical"));

        books.add(new Book("B017",
                "The Brothers Karamazov",
                "Fyodor Dostoevsky",
                "1880",
                5,
                "",
                "Philosophical"));

        books.add(new Book("B018",
                "Anna Karenina",
                "Leo Tolstoy",
                "1877",
                5,
                "",
                "Romance"));

        books.add(new Book("B019",
                "Don Quixote",
                "Miguel de Cervantes",
                "1605",
                5,
                "",
                "Adventure"));

        books.add(new Book("B020",
                "The Divine Comedy",
                "Dante Alighieri",
                "1320",
                5,
                "",
                "Epic"));

        books.add(new Book("B021",
                "The Picture of Dorian Gray",
                "Oscar Wilde",
                "1890",
                5,
                "",
                "Philosophical"));

        books.add(new Book("B022",
                "Dracula",
                "Bram Stoker",
                "1897",
                5,
                "",
                "Horror"));

        books.add(new Book("B023",
                "Frankenstein",
                "Mary Shelley",
                "1818",
                5,
                "",
                "Horror"));

        books.add(new Book("B024",
                "The Lord of the Rings",
                "J.R.R. Tolkien",
                "1954",
                5,
                "",
                "Fantasy"));

        books.add(new Book("B025",
                "A Tale of Two Cities",
                "Charles Dickens",
                "1859",
                5,
                "",
                "Historical"));

        books.add(new Book("B026",
                "Great Expectations",
                "Charles Dickens",
                "1861",
                5,
                "",
                "Classic"));

        books.add(new Book("B027",
                "The Alchemist",
                "Paulo Coelho",
                "1988",
                5,
                "",
                "Fiction"));

        books.add(new Book("B028",
                "The Kite Runner",
                "Khaled Hosseini",
                "2003",
                5,
                "",
                "Fiction"));

        books.add(new Book("B029",
                "Life of Pi",
                "Yann Martel",
                "2001",
                5,
                "",
                "Adventure"));

        books.add(new Book("B030",
                "The Book Thief",
                "Markus Zusak",
                "2005",
                5,
                "",
                "Historical"));

        books.add(new Book("B031",
                "The Road",
                "Cormac McCarthy",
                "2006",
                5,
                "",
                "Dystopian"));

        books.add(new Book("B032",
                "The Fault in Our Stars",
                "John Green",
                "2012",
                5,
                "",
                "Romance"));

        books.add(new Book("B033",
                "The Hunger Games",
                "Suzanne Collins",
                "2008",
                5,
                "",
                "Dystopian"));

        books.add(new Book("B034",
                "Harry Potter and the Sorcerer's Stone",
                "J.K. Rowling",
                "1997",
                5,
                "",
                "Fantasy"));

        books.add(new Book("B035",
                "Harry Potter and the Chamber of Secrets",
                "J.K. Rowling",
                "1998",
                5,
                "",
                "Fantasy"));

        books.add(new Book("B036",
                "Harry Potter and the Prisoner of Azkaban",
                "J.K. Rowling",
                "1999",
                5,
                "",
                "Fantasy"));

        books.add(new Book("B037",
                "Harry Potter and the Goblet of Fire",
                "J.K. Rowling",
                "2000",
                5,
                "",
                "Fantasy"));

        books.add(new Book("B038",
                "Harry Potter and the Order of Phoenix",
                "J.K. Rowling",
                "2003",
                5,
                "",
                "Fantasy"));

        books.add(new Book("B039",
                "Harry Potter and the Half-Blood Prince",
                "J.K. Rowling",
                "2005",
                5,
                "",
                "Fantasy"));

        books.add(new Book("B040",
                "Harry Potter and the Deathly Hallows",
                "J.K. Rowling",
                "2007",
                5,
                "",
                "Fantasy"));

        books.add(new Book("B041",
                "The Girl with the Dragon Tattoo",
                "Stieg Larsson",
                "2005",
                5,
                "",
                "Crime"));

        books.add(new Book("B042",
                "Gone Girl",
                "Gillian Flynn",
                "2012",
                5,
                "",
                "Thriller"));

        books.add(new Book("B043",
                "The Da Vinci Code",
                "Dan Brown",
                "2003",
                5,
                "",
                "Thriller"));

        books.add(new Book("B044",
                "Angels & Demons",
                "Dan Brown",
                "2000",
                5,
                "",
                "Thriller"));

        books.add(new Book("B045",
                "Inferno",
                "Dan Brown",
                "2013",
                5,
                "",
                "Thriller"));

        books.add(new Book("B046",
                "The Shining",
                "Stephen King",
                "1977",
                5,
                "",
                "Horror"));

        books.add(new Book("B047",
                "It",
                "Stephen King",
                "1986",
                5,
                "",
                "Horror"));

        books.add(new Book("B048",
                "The Stand",
                "Stephen King",
                "1978",
                5,
                "",
                "Horror"));

        books.add(new Book("B049",
                "Misery",
                "Stephen King",
                "1987",
                5,
                "",
                "Horror"));

        books.add(new Book("B050",
                "The Institute",
                "Stephen King",
                "2019",
                5,
                "",
                "Horror"));
    }
}

// ---------------- BookServiceImpl ----------------
class BookServiceImpl {

    private final List<Book> books = new ArrayList<>();
    private final Validator validator = new Validator();

    public BookServiceImpl() {
        PreloadBooks.load(books);
    }

    public List<Book> getAllBooks() {
        return books;
    }

    public List<Book> getAvailableBooks() {
        List<Book> available = new ArrayList<>();
        for (Book b : books) {
            if (b.getQuantity() > 0) {
                available.add(b);
            }
        }
        return available;
    }

    public void addBookGUI() {
        try {
            String idInput = JOptionPane.showInputDialog("Enter Book ID:");
            if (idInput == null) {
                return;
            }
            String id = validator.validateId(idInput);

            String titleInput = JOptionPane.showInputDialog("Enter Title:");
            if (titleInput == null) {
                return;
            }
            String title = validator.validateText(titleInput, "Title");

            String authorInput = JOptionPane.showInputDialog("Enter Author:");
            if (authorInput == null) {
                return;
            }
            String author = validator.validateText(authorInput, "Author");

            String yearInput = JOptionPane.showInputDialog("Enter Publish Year:");
            if (yearInput == null) {
                return;
            }
            String year = validator.validateYear(yearInput);

            String qtyInput = JOptionPane.showInputDialog("Enter Quantity:");
            if (qtyInput == null) {
                return;
            }
            int qty = Integer.parseInt(qtyInput);

            String desc = JOptionPane.showInputDialog("Enter Description:");
            if (desc == null) {
                desc = "";
            }

            String genre = JOptionPane.showInputDialog("Enter Type/Genre of Book:");
            if (genre == null) {
                genre = "";
            }

            books.add(new Book(id, title, author, year, qty, desc, genre));
            JOptionPane.showMessageDialog(null, "Book added successfully!");
        } catch (NumberFormatException nf) {
            JOptionPane.showMessageDialog(null, "Quantity must be a number.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public Book borrowBookGUI() {
        try {
            String idInput = JOptionPane.showInputDialog("Enter Book ID to Borrow:");
            if (idInput == null) {
                return null;
            }
            String id = validator.validateId(idInput);
            for (Book b : books) {
                if (b.getId().equals(id) && b.getQuantity() > 0) {
                    b.setQuantity(b.getQuantity() - 1);
                    JOptionPane.showMessageDialog(null, "Book Borrowed!");
                    return b;
                }
            }
            JOptionPane.showMessageDialog(null, "Book not available!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public Book returnBookGUI() {
        try {
            String idInput = JOptionPane.showInputDialog("Enter Book ID to Return:");
            if (idInput == null) {
                return null;
            }
            String id = validator.validateId(idInput);
            for (Book b : books) {
                if (b.getId().equals(id)) {
                    b.setQuantity(b.getQuantity() + 1);
                    JOptionPane.showMessageDialog(null, "Book Returned!");
                    return b;
                }
            }
            JOptionPane.showMessageDialog(null, "Cannot return this book!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }
}

// ---------------- Book Recommendation Service ----------------
class BookRecommendationService {

    public static void recommend(List<Book> books, String topic) {
        StringBuilder sb = new StringBuilder();
        boolean found = false;

        for (Book b : books) {
            if (b.getTitle().toLowerCase().contains(topic.toLowerCase())
                    || b.getDescription().toLowerCase().contains(topic.toLowerCase())
                    || b.getGenre().toLowerCase().contains(topic.toLowerCase())) {
                found = true;
                sb.append("ID: ").append(b.getId()).append("\n")
                        .append("Title: ").append(b.getTitle()).append("\n")
                        .append("Author: ").append(b.getAuthor()).append("\n")
                        .append("Year: ").append(b.getPublishYear()).append("\n")
                        .append("Quantity: ").append(b.getQuantity()).append("\n")
                        .append("Type: ").append(b.getGenre()).append("\n")
                        .append("Description: ").append(b.getDescription()).append("\n")
                        .append("---------------------------------------------------\n");
            }
        }

        if (!found) {
            sb.append("No books found for topic: ").append(topic);
        }

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(900, 400));

        JOptionPane.showMessageDialog(null, scrollPane, "Book Recommendations",
                JOptionPane.INFORMATION_MESSAGE);
    }
}

// ---------------- Custom Cell Renderer ----------------
class QtyCellRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus,
            int row, int column) {
        Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

// Alternating row color
        if (!isSelected) {
            if (row % 2 == 0) {
                cell.setBackground(new Color(43, 43, 43)); // Dark gray
            } else {
                cell.setBackground(new Color(55, 55, 65)); // Slightly lighter gray
            }
        } else {
            cell.setBackground(new Color(0, 120, 255)); // Selection blue
        }

// Quantity column text color
        if (column == 4) {
            int qty = 0;
            try {
                qty = Integer.parseInt(value.toString());
            } catch (Exception ignored) {
            }
            cell.setForeground(qty == 0 ? Color.RED : Color.WHITE);
        } else {
            cell.setForeground(Color.WHITE);
        }

        return cell;

    }
}

// ---------------- History Class ----------------
class History {

    private static final List<String[]> records = new ArrayList<>(); // Store each record as array of columns
    private static final String[] COLUMN_NAMES = {"Day", "Date", "Time", "Action", "Book ID", "Title"};

    private static final DateTimeFormatter dayFormatter = DateTimeFormatter.ofPattern("EEEE"); // Day name
    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd"); // Date
    private static final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss"); // Time

    public static void addRecord(String action, String bookId, String bookTitle) {
        LocalDateTime now = LocalDateTime.now();
        String day = now.format(dayFormatter); // e.g., Wednesday
        String date = now.format(dateFormatter); // e.g., 2025-10-01
        String time = now.format(timeFormatter); // e.g., 22:45:30
        records.add(new String[]{day, date, time, action, bookId, bookTitle});
    }

    public static void showHistory() {
        if (records.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No history available.", "History", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Convert List<String[]> to Object[][]
        Object[][] data = new Object[records.size()][6];
        for (int i = 0; i < records.size(); i++) {
            data[i] = records.get(i);
        }

        JTable historyTable = new JTable(data, COLUMN_NAMES);
        historyTable.setEnabled(false); // Read-only
        historyTable.setFont(FontStyle.tableFont());
        historyTable.getTableHeader().setFont(FontStyle.tableHeaderFont());
        historyTable.getTableHeader().setBackground(FontStyle.tableHeaderColor());
        historyTable.setForeground(Color.WHITE);
        historyTable.getTableHeader().setForeground(Color.WHITE);
        historyTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setPreferredSize(new Dimension(900, 400));

        JOptionPane.showMessageDialog(null, scrollPane, "Library History", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void clearHistory() {
        records.clear();
    }
}

// ---------------- FontStyle Class ----------------
class FontStyle {

    // Table font
    public static Font tableFont() {
        return new Font("Segoe UI", Font.PLAIN, 14);
    }

    // Table header font
    public static Font tableHeaderFont() {
        return new Font("Segoe UI", Font.BOLD, 16);
    }

    // Button font
    public static Font buttonFont() {
        return new Font("Segoe UI", Font.BOLD, 14);
    }

    // Label font
    public static Font labelFont() {
        return new Font("Segoe UI", Font.PLAIN, 14);
    }

    // Title font (like window titles or headings)
    public static Font titleFont() {
        return new Font("Segoe UI", Font.BOLD, 20);
    }

    // TextArea font
    public static Font textAreaFont() {
        return new Font("Segoe UI", Font.PLAIN, 14);
    }

    // Optional: Color for table rows
    public static Color tableRowColor() {
        return new Color(43, 43, 43); // Darker base
    }

    // Optional: Color for headers
    public static Color tableHeaderColor() {
        return new Color(74, 144, 226); // Light Blue
    }
}

class EnhancedUI {

    public static void apply() {
        try {
            // Futuristic Dark Theme (best-effort)
            UIManager.put("control", new Color(25, 25, 30));
            UIManager.put("info", new Color(50, 50, 60));
            UIManager.put("nimbusBase", new Color(30, 100, 255));
            UIManager.put("nimbusBlueGrey", new Color(50, 50, 70));
            UIManager.put("nimbusLightBackground", new Color(30, 30, 40));
            UIManager.put("Table.alternateRowColor", new Color(35, 35, 45));
            UIManager.put("Table.foreground", Color.WHITE);
            UIManager.put("controlText", Color.WHITE);
            UIManager.put("text", Color.WHITE);
            UIManager.put("nimbusFocus", new Color(0, 120, 255));
            UIManager.put("nimbusSelectedText", Color.WHITE);
            UIManager.put("nimbusSelectionBackground", new Color(0, 120, 255));
            UIManager.put("OptionPane.background", new Color(25, 25, 30));
            UIManager.put("Panel.background", new Color(43, 43, 43)); // Dark gray
            UIManager.put("TableHeader.background", new Color(0, 80, 200));
            UIManager.put("TableHeader.foreground", Color.WHITE);
            UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));
            UIManager.put("OptionPane.messageForeground", Color.WHITE);
            UIManager.put("ScrollBar.thumb", new Color(0, 120, 255));

            // Set Nimbus L&F if available
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }

            // Apply to global components
            UIManager.getLookAndFeelDefaults().put("defaultFont", new Font("Segoe UI", Font.PLAIN, 14));

            // Enhance Default UI Components
            enhanceButtons();
            enhanceScrollBars();
            enhanceTables();

        } catch (Exception e) {
            System.out.println("Enhanced UI setup failed: " + e.getMessage());
        }
    }

    // ---------- Futuristic Button Styling ----------
    private static void enhanceButtons() {
        UIManager.put("Button.background", new Color(0, 80, 200));
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.focus", new Color(0, 80, 200));
        UIManager.put("Button.border", BorderFactory.createEmptyBorder(8, 16, 8, 16));
        UIManager.put("Button.font", new Font("Segoe UI Semibold", Font.BOLD, 14));
        UIManager.put("ButtonUI", "javax.swing.plaf.basic.BasicButtonUI");
    }

    // ---------- Custom ScrollBar Styling ----------
    private static void enhanceScrollBars() {
        UIManager.put("ScrollBarUI", "javax.swing.plaf.basic.BasicScrollBarUI");
        UIManager.put("ScrollBar.thumb", new Color(0, 120, 255));
        UIManager.put("ScrollBar.thumbHighlight", new Color(0, 150, 255));
        UIManager.put("ScrollBar.thumbDarkShadow", new Color(0, 60, 180));
        UIManager.put("ScrollBar.track", new Color(30, 30, 40));
    }

    // ---------- Custom Table Appearance ----------
    private static void enhanceTables() {
        UIManager.put("Table.background", new Color(43, 43, 43)); // Table row base
        UIManager.put("Table.foreground", new Color(240, 240, 240)); // Off-white text
        UIManager.put("Table.selectionBackground", new Color(34, 139, 230)); // Medium blue
        UIManager.put("Table.selectionForeground", new Color(240, 240, 240)); // Off-white
        UIManager.put("Table.gridColor", new Color(70, 70, 70)); // Subtle grid lines
        UIManager.put("TableHeader.font", new Font("Segoe UI Semibold", Font.BOLD, 15));
        UIManager.put("TableHeader.background", new Color(0, 80, 200)); // Neon blue
        UIManager.put("TableHeader.foreground", Color.WHITE);

    }

    // ---------- Utility: Apply Rounded Style to Any Component ----------
    public static JButton createRoundedButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Base colors
                Color base = getModel().isRollover() ? new Color(0, 150, 255) : new Color(0, 100, 220);
                if (getModel().isPressed()) {
                    base = new Color(0, 80, 200);
                }

                // Draw background with rounded corners
                g2.setColor(base);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20));

                // Draw text
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                int textWidth = fm.stringWidth(getText());
                int textHeight = fm.getAscent();
                g2.drawString(getText(), (getWidth() - textWidth) / 2, (getHeight() + textHeight) / 2 - 3);
                g2.dispose();
            }

            @Override
            protected void paintBorder(Graphics g) {
                /* No border */ }

            @Override
            public void setContentAreaFilled(boolean b) {
                /* ignore */ }
        };
        button.setOpaque(false);
        button.setBorder(new EmptyBorder(8, 20, 8, 20));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    // ---------- Utility: Apply Glass-like Panel ----------
    public static JPanel createGlassPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0,
                        new Color(0, 100, 255, 80),
                        0, getHeight(),
                        new Color(0, 0, 0, 180));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    // ---------- Utility: Neon Label ----------
    public static JLabel createNeonLabel(String text, int size) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(new Color(0, 200, 255));
        label.setFont(new Font("Orbitron", Font.BOLD, size));
        label.setBorder(new EmptyBorder(10, 10, 10, 10));
        return label;
    }
}
