import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Rectangle2D;
import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import java.util.Timer;
import java.util.stream.Collectors;

// ==================== DARK THEME COLORS ====================
class DarkTheme {
    public static final Color BACKGROUND = new Color(18, 18, 18);
    public static final Color SURFACE = new Color(30, 30, 30);
    public static final Color SURFACE_LIGHT = new Color(40, 40, 40);
    public static final Color PRIMARY = new Color(0, 150, 255);
    public static final Color SECONDARY = new Color(0, 200, 150);
    public static final Color TEXT_PRIMARY = new Color(240, 240, 240);
    public static final Color TEXT_SECONDARY = new Color(180, 180, 180);
    public static final Color TEXT_DISABLED = new Color(100, 100, 100);
    public static final Color BORDER = new Color(60, 60, 60);
    public static final Color ERROR = new Color(255, 100, 100);
    public static final Color WARNING = new Color(255, 200, 50);
    public static final Color SUCCESS = new Color(50, 200, 100);
    public static final Color INFO = new Color(100, 150, 255);
    public static final Color SEARCH_HIGHLIGHT = new Color(255, 255, 100, 100);
}

// ==================== MODELS (REMAIN UNCHANGED) ====================

class Book implements Serializable {
    private String id;
    private String title;
    private String author;
    private String isbn;
    private String category;
    private int quantity;
    private int available;
    private LocalDate addedDate;

    public Book(String id, String title, String author, String isbn, String category, int quantity) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.category = category;
        this.quantity = quantity;
        this.available = quantity;
        this.addedDate = LocalDate.now();
    }

    // Getters and Setters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public int getAvailable() { return available; }
    public void setAvailable(int available) { this.available = available; }
    public LocalDate getAddedDate() { return addedDate; }

    public boolean isAvailable() {
        return available > 0;
    }

    public void borrowBook() {
        if (available > 0) available--;
    }

    public void returnBook() {
        if (available < quantity) available++;
    }
}

class User implements Serializable {
    private String id;
    private String name;
    private String email;
    private String password;
    private String role; // "admin" or "member"
    private String phone;
    private String address;

    public User(String id, String name, String email, String password, String role, String phone, String address) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.phone = phone;
        this.address = address;
    }

    // Getters and Setters
    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public boolean isAdmin() {
        return "admin".equals(role);
    }
}

class Transaction implements Serializable {
    private String id;
    private String bookId;
    private String userId;
    private LocalDate borrowDate;
    private LocalDate returnDate;
    private LocalDate dueDate;
    private String status; // "borrowed", "returned", "overdue"

    public Transaction(String id, String bookId, String userId, LocalDate dueDate) {
        this.id = id;
        this.bookId = bookId;
        this.userId = userId;
        this.borrowDate = LocalDate.now();
        this.dueDate = dueDate;
        this.status = "borrowed";
    }

    // Getters and Setters
    public String getId() { return id; }
    public String getBookId() { return bookId; }
    public String getUserId() { return userId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public LocalDate getDueDate() { return dueDate; }
    public String getStatus() { return status; }

    public void returnBook() {
        this.returnDate = LocalDate.now();
        this.status = "returned";
    }

    public boolean isOverdue() {
        return LocalDate.now().isAfter(dueDate) && !"returned".equals(status);
    }

    public void updateStatus() {
        if (isOverdue()) {
            this.status = "overdue";
        }
    }
}

// ==================== FILE HANDLER ====================

class FileHandler {
    private static final String DATA_DIR = "library_data/";

    static {
        new File(DATA_DIR).mkdirs();
    }

    public static <T> void saveToFile(List<T> list, String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(DATA_DIR + filename))) {
            oos.writeObject(list);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> List<T> loadFromFile(String filename) {
        File file = new File(DATA_DIR + filename);
        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(file))) {
            return (List<T>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return new ArrayList<>();
        }
    }
}

// ==================== DAO CLASSES ====================

class BookDAO {
    private static final String FILE_NAME = "books.dat";
    private List<Book> books;

    public BookDAO() {
        books = FileHandler.loadFromFile(FILE_NAME);
    }

    public void saveBooks() {
        FileHandler.saveToFile(books, FILE_NAME);
    }

    public boolean addBook(Book book) {
        if (getBookById(book.getId()) != null) {
            return false;
        }
        books.add(book);
        saveBooks();
        return true;
    }

    public boolean updateBook(Book updatedBook) {
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId().equals(updatedBook.getId())) {
                books.set(i, updatedBook);
                saveBooks();
                return true;
            }
        }
        return false;
    }

    public boolean deleteBook(String id) {
        Book book = getBookById(id);
        if (book != null) {
            books.remove(book);
            saveBooks();
            return true;
        }
        return false;
    }

    public Book getBookById(String id) {
        return books.stream()
                .filter(b -> b.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public Book getBookByISBN(String isbn) {
        return books.stream()
                .filter(b -> b.getIsbn().equals(isbn))
                .findFirst()
                .orElse(null);
    }

    public List<Book> getAllBooks() {
        return new ArrayList<>(books);
    }

    public List<Book> searchBooks(String query) {
        String lowerQuery = query.toLowerCase();
        return books.stream()
                .filter(b -> b.getTitle().toLowerCase().contains(lowerQuery) ||
                        b.getAuthor().toLowerCase().contains(lowerQuery) ||
                        b.getCategory().toLowerCase().contains(lowerQuery) ||
                        b.getIsbn().contains(query))
                .collect(Collectors.toList());
    }

    public List<Book> getAvailableBooks() {
        return books.stream()
                .filter(Book::isAvailable)
                .collect(Collectors.toList());
    }

    // New search method with advanced filters
    public List<Book> searchBooksAdvanced(String title, String author, String category, String isbn, Boolean availableOnly) {
        return books.stream()
                .filter(b -> title.isEmpty() || b.getTitle().toLowerCase().contains(title.toLowerCase()))
                .filter(b -> author.isEmpty() || b.getAuthor().toLowerCase().contains(author.toLowerCase()))
                .filter(b -> category.isEmpty() || b.getCategory().toLowerCase().contains(category.toLowerCase()))
                .filter(b -> isbn.isEmpty() || b.getIsbn().contains(isbn))
                .filter(b -> !availableOnly || b.isAvailable())
                .collect(Collectors.toList());
    }
}

class UserDAO {
    private static final String FILE_NAME = "users.dat";
    private List<User> users;

    public UserDAO() {
        users = FileHandler.loadFromFile(FILE_NAME);
        // Add default admin if no users exist
        if (users.isEmpty()) {
            users.add(new User("ADM001", "Admin", "admin@library.com",
                    "admin123", "admin", "01234567890", "Library Office"));
            saveUsers();
        }
    }

    public void saveUsers() {
        FileHandler.saveToFile(users, FILE_NAME);
    }

    public User authenticate(String email, String password) {
        return users.stream()
                .filter(u -> u.getEmail().equals(email) && u.getPassword().equals(password))
                .findFirst()
                .orElse(null);
    }

    public boolean addUser(User user) {
        if (getUserByEmail(user.getEmail()) != null) {
            return false;
        }
        users.add(user);
        saveUsers();
        return true;
    }

    public boolean updateUser(User updatedUser) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equals(updatedUser.getId())) {
                users.set(i, updatedUser);
                saveUsers();
                return true;
            }
        }
        return false;
    }

    public boolean deleteUser(String id) {
        User user = getUserById(id);
        if (user != null) {
            // Prevent deletion of default admin
            if (user.getId().equals("ADM001")) {
                return false;
            }
            users.remove(user);
            saveUsers();
            return true;
        }
        return false;
    }

    public User getUserById(String id) {
        return users.stream()
                .filter(u -> u.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public User getUserByEmail(String email) {
        return users.stream()
                .filter(u -> u.getEmail().equals(email))
                .findFirst()
                .orElse(null);
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users);
    }

    public List<User> getMembers() {
        return users.stream()
                .filter(u -> !u.isAdmin())
                .collect(Collectors.toList());
    }

    // New search method for members
    public List<User> searchMembers(String name, String email, String phone, String memberId) {
        return users.stream()
                .filter(u -> !u.isAdmin())
                .filter(u -> name.isEmpty() || u.getName().toLowerCase().contains(name.toLowerCase()))
                .filter(u -> email.isEmpty() || u.getEmail().toLowerCase().contains(email.toLowerCase()))
                .filter(u -> phone.isEmpty() || u.getPhone().contains(phone))
                .filter(u -> memberId.isEmpty() || u.getId().toLowerCase().contains(memberId.toLowerCase()))
                .collect(Collectors.toList());
    }
}

class TransactionDAO {
    private static final String FILE_NAME = "transactions.dat";
    private List<Transaction> transactions;

    public TransactionDAO() {
        transactions = FileHandler.loadFromFile(FILE_NAME);
        updateAllStatuses();
    }

    public void saveTransactions() {
        FileHandler.saveToFile(transactions, FILE_NAME);
    }

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
        saveTransactions();
    }

    public Transaction getTransactionById(String id) {
        return transactions.stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public List<Transaction> getUserTransactions(String userId) {
        return transactions.stream()
                .filter(t -> t.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    public List<Transaction> getBookTransactions(String bookId) {
        return transactions.stream()
                .filter(t -> t.getBookId().equals(bookId))
                .collect(Collectors.toList());
    }

    public List<Transaction> getBorrowedTransactions() {
        return transactions.stream()
                .filter(t -> "borrowed".equals(t.getStatus()))
                .collect(Collectors.toList());
    }

    public List<Transaction> getOverdueTransactions() {
        return transactions.stream()
                .filter(Transaction::isOverdue)
                .collect(Collectors.toList());
    }

    public boolean returnBook(String transactionId) {
        Transaction transaction = getTransactionById(transactionId);
        if (transaction != null && "borrowed".equals(transaction.getStatus())) {
            transaction.returnBook();
            saveTransactions();
            return true;
        }
        return false;
    }

    private void updateAllStatuses() {
        transactions.forEach(Transaction::updateStatus);
        saveTransactions();
    }

    public List<Transaction> getAllTransactions() {
        return new ArrayList<>(transactions);
    }
}

// ==================== MODERN UI COMPONENTS ====================

class ModernButton extends JButton {
    private Color defaultColor;
    private Color hoverColor;
    private Color pressedColor;
    private int borderRadius = 10;

    public ModernButton(String text, Color color) {
        super(text);
        this.defaultColor = color;
        this.hoverColor = color.brighter();
        this.pressedColor = color.darker();

        setFont(new Font("Segoe UI", Font.BOLD, 14));
        setForeground(DarkTheme.TEXT_PRIMARY);
        setBackground(defaultColor);
        setBorderPainted(false);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setOpaque(true);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(12, 24, 12, 24));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(hoverColor);
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(defaultColor);
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                setBackground(pressedColor);
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                setBackground(hoverColor);
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), borderRadius, borderRadius);

        // Draw text
        g2.setColor(getForeground());
        FontMetrics fm = g2.getFontMetrics();
        Rectangle2D r = fm.getStringBounds(getText(), g2);
        int x = (getWidth() - (int) r.getWidth()) / 2;
        int y = (getHeight() - (int) r.getHeight()) / 2 + fm.getAscent();
        g2.drawString(getText(), x, y);

        g2.dispose();
    }
}

class ModernTextField extends JTextField {
    private Color borderColor = DarkTheme.BORDER;
    private Color focusColor = DarkTheme.PRIMARY;
    private int borderRadius = 8;

    public ModernTextField(int columns) {
        super(columns);
        setFont(new Font("Segoe UI", Font.PLAIN, 14));
        setBorder(new EmptyBorder(12, 15, 12, 15));
        setForeground(DarkTheme.TEXT_PRIMARY);
        setCaretColor(DarkTheme.PRIMARY);
        setOpaque(false);
        setBackground(DarkTheme.SURFACE_LIGHT);

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                borderColor = focusColor;
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                borderColor = DarkTheme.BORDER;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw background
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), borderRadius, borderRadius);

        super.paintComponent(g2);

        // Draw border
        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, borderRadius, borderRadius);

        g2.dispose();
    }
}

class ModernPasswordField extends JPasswordField {
    private Color borderColor = DarkTheme.BORDER;
    private Color focusColor = DarkTheme.PRIMARY;
    private int borderRadius = 8;

    public ModernPasswordField(int columns) {
        super(columns);
        setFont(new Font("Segoe UI", Font.PLAIN, 14));
        setBorder(new EmptyBorder(12, 15, 12, 15));
        setForeground(DarkTheme.TEXT_PRIMARY);
        setCaretColor(DarkTheme.PRIMARY);
        setOpaque(false);
        setBackground(DarkTheme.SURFACE_LIGHT);

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                borderColor = focusColor;
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                borderColor = DarkTheme.BORDER;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw background
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), borderRadius, borderRadius);

        super.paintComponent(g2);

        // Draw border
        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, borderRadius, borderRadius);

        g2.dispose();
    }
}

// Enhanced ModernTable with search highlighting capability
class ModernTable extends JTable {
    private String searchText = "";
    private int searchColumn = -1;

    public ModernTable(DefaultTableModel model) {
        super(model);
        setFont(new Font("Segoe UI", Font.PLAIN, 13));
        setRowHeight(40);
        setForeground(DarkTheme.TEXT_PRIMARY);
        setBackground(DarkTheme.SURFACE);
        setSelectionBackground(DarkTheme.PRIMARY);
        setSelectionForeground(DarkTheme.TEXT_PRIMARY);
        setShowHorizontalLines(true);
        setShowVerticalLines(false);
        setGridColor(DarkTheme.BORDER);

        JTableHeader header = getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(DarkTheme.SURFACE_LIGHT);
        header.setForeground(DarkTheme.TEXT_PRIMARY);
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBackground(DarkTheme.SURFACE_LIGHT);
                setForeground(DarkTheme.TEXT_PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                return this;
            }
        };
        header.setDefaultRenderer(headerRenderer);

        // Center align numeric columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                setBackground(row % 2 == 0 ? DarkTheme.SURFACE : DarkTheme.SURFACE_LIGHT);
                setForeground(DarkTheme.TEXT_PRIMARY);

                // Highlight search results
                if (searchText != null && !searchText.isEmpty() && value != null) {
                    String cellText = value.toString().toLowerCase();
                    if (cellText.contains(searchText.toLowerCase())) {
                        setBackground(DarkTheme.SEARCH_HIGHLIGHT);
                    }
                }
                return this;
            }
        };

        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.LEFT);
                setBackground(row % 2 == 0 ? DarkTheme.SURFACE : DarkTheme.SURFACE_LIGHT);
                setForeground(DarkTheme.TEXT_PRIMARY);

                // Highlight search results
                if (searchText != null && !searchText.isEmpty() && value != null) {
                    String cellText = value.toString().toLowerCase();
                    if (cellText.contains(searchText.toLowerCase())) {
                        setBackground(DarkTheme.SEARCH_HIGHLIGHT);
                    }
                }
                return this;
            }
        };

        for (int i = 0; i < getColumnCount(); i++) {
            if (i < 4) { // First 4 columns left aligned
                getColumnModel().getColumn(i).setCellRenderer(leftRenderer);
            } else {
                getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }
    }

    public void setSearchText(String searchText) {
        this.searchText = searchText.toLowerCase();
        repaint();
    }

    public void clearSearchHighlight() {
        this.searchText = "";
        repaint();
    }
}

class DashboardCard extends JPanel {
    private Color cardColor;
    private String title;
    private String value;
    private String icon;

    public DashboardCard(String title, String value, String icon, Color color) {
        this.title = title;
        this.value = value;
        this.icon = icon;
        this.cardColor = color;
        initComponents();
    }

    public void updateValue(String newValue) {
        this.value = newValue;
        removeAll();
        initComponents();
        revalidate();
        repaint();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(DarkTheme.SURFACE);
        setBorder(new CompoundBorder(
                new LineBorder(DarkTheme.BORDER, 1, true),
                new EmptyBorder(20, 20, 20, 20)
        ));

        // Icon and title panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        topPanel.setOpaque(false);

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        iconLabel.setForeground(cardColor);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        topPanel.add(iconLabel);
        topPanel.add(titleLabel);

        // Value label
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);

        // Add subtle gradient background
        setOpaque(false);

        // Add hover effect
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBorder(new CompoundBorder(
                        new LineBorder(cardColor, 2, true),
                        new EmptyBorder(19, 19, 19, 19)
                ));
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBorder(new CompoundBorder(
                        new LineBorder(DarkTheme.BORDER, 1, true),
                        new EmptyBorder(20, 20, 20, 20)
                ));
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw subtle gradient
        GradientPaint gp = new GradientPaint(0, 0, new Color(cardColor.getRed(), cardColor.getGreen(), cardColor.getBlue(), 10),
                0, getHeight(), new Color(cardColor.getRed(), cardColor.getGreen(), cardColor.getBlue(), 5));
        g2d.setPaint(gp);
        g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

        // Draw border
        g2d.setColor(cardColor);
        g2d.setStroke(new BasicStroke(1));
        g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
    }
}

class ActionCard extends JPanel {
    private String title;
    private String description;
    private String icon;
    private Color color;
    private ActionListener action;

    public ActionCard(String title, String description, String icon, Color color, ActionListener action) {
        this.title = title;
        this.description = description;
        this.icon = icon;
        this.color = color;
        this.action = action;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(15, 15));
        setBackground(DarkTheme.SURFACE);
        setBorder(new CompoundBorder(
                new LineBorder(DarkTheme.BORDER, 1, true),
                new EmptyBorder(25, 25, 25, 25)
        ));
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Icon panel with improved styling
        JPanel iconPanel = new JPanel();
        iconPanel.setPreferredSize(new Dimension(60, 60));
        iconPanel.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
        iconPanel.setLayout(new GridBagLayout());
        iconPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(color.getRed(), color.getGreen(), color.getBlue(), 50), 1, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        iconLabel.setForeground(color);
        iconPanel.add(iconLabel);

        // Text panel
        JPanel textPanel = new JPanel(new BorderLayout(5, 5));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        JLabel descLabel = new JLabel("<html><div style='text-align: left; color: #999; font-size: 12px;'>" + description + "</div></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        textPanel.add(titleLabel, BorderLayout.NORTH);
        textPanel.add(descLabel, BorderLayout.CENTER);

        add(iconPanel, BorderLayout.WEST);
        add(textPanel, BorderLayout.CENTER);

        // Add click listener
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (action != null) {
                    action.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, null));
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(DarkTheme.SURFACE_LIGHT);
                iconPanel.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 40));
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(DarkTheme.SURFACE);
                iconPanel.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw rounded corners
        g2d.setColor(getBackground());
        g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

        // Draw border
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(1));
        g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
    }
}

// ==================== NEW: SEARCH DIALOG CLASSES ====================

class ModernBookSearchDialog extends JDialog {
    private BookDAO bookDAO;
    private ModernTable booksTable;
    private DefaultTableModel tableModel;
    private JTextField titleField, authorField, categoryField, isbnField;
    private JCheckBox availableOnlyCheck;
    private JComboBox<String> sortCombo;
    private JLabel resultsLabel; // Added reference to results label

    public ModernBookSearchDialog(JFrame parent) {
        super(parent, "Advanced Book Search", true);
        this.bookDAO = new BookDAO();
        initializeUI();
        loadAllBooks();
    }

    private void initializeUI() {
        setSize(1200, 700);
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(DarkTheme.BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(DarkTheme.BACKGROUND);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DarkTheme.SURFACE_LIGHT);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Advanced Book Search");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        JLabel subTitleLabel = new JLabel("Search books using multiple filters");
        subTitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subTitleLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(subTitleLabel, BorderLayout.EAST);

        // Search Filters Panel
        JPanel filterPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        filterPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        filterPanel.setBackground(DarkTheme.BACKGROUND);

        // First row of filters
        JPanel row1 = new JPanel(new GridLayout(1, 5, 10, 10));
        row1.setOpaque(false);

        // Title filter
        JPanel titlePanel = new JPanel(new BorderLayout(5, 5));
        titlePanel.setOpaque(false);
        JLabel titleLabel2 = new JLabel("Title:");
        titleLabel2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLabel2.setForeground(DarkTheme.TEXT_SECONDARY);
        titleField = new ModernTextField(15);
        titleField.setToolTipText("Search by book title");
        titlePanel.add(titleLabel2, BorderLayout.NORTH);
        titlePanel.add(titleField, BorderLayout.CENTER);

        // Author filter
        JPanel authorPanel = new JPanel(new BorderLayout(5, 5));
        authorPanel.setOpaque(false);
        JLabel authorLabel = new JLabel("Author:");
        authorLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        authorLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        authorField = new ModernTextField(15);
        authorField.setToolTipText("Search by author name");
        authorPanel.add(authorLabel, BorderLayout.NORTH);
        authorPanel.add(authorField, BorderLayout.CENTER);

        // Category filter
        JPanel categoryPanel = new JPanel(new BorderLayout(5, 5));
        categoryPanel.setOpaque(false);
        JLabel categoryLabel = new JLabel("Category:");
        categoryLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        categoryLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        categoryField = new ModernTextField(15);
        categoryField.setToolTipText("Search by category");
        categoryPanel.add(categoryLabel, BorderLayout.NORTH);
        categoryPanel.add(categoryField, BorderLayout.CENTER);

        // ISBN filter
        JPanel isbnPanel = new JPanel(new BorderLayout(5, 5));
        isbnPanel.setOpaque(false);
        JLabel isbnLabel = new JLabel("ISBN:");
        isbnLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        isbnLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        isbnField = new ModernTextField(15);
        isbnField.setToolTipText("Search by ISBN");
        isbnPanel.add(isbnLabel, BorderLayout.NORTH);
        isbnPanel.add(isbnField, BorderLayout.CENTER);

        // Available only checkbox
        JPanel availablePanel = new JPanel(new BorderLayout(5, 5));
        availablePanel.setOpaque(false);
        availableOnlyCheck = new JCheckBox("Available Only");
        availableOnlyCheck.setFont(new Font("Segoe UI", Font.BOLD, 12));
        availableOnlyCheck.setForeground(DarkTheme.TEXT_SECONDARY);
        availableOnlyCheck.setBackground(DarkTheme.BACKGROUND);
        availableOnlyCheck.setFocusPainted(false);
        availablePanel.add(availableOnlyCheck, BorderLayout.CENTER);

        row1.add(titlePanel);
        row1.add(authorPanel);
        row1.add(categoryPanel);
        row1.add(isbnPanel);
        row1.add(availablePanel);

        // Second row with search button and sort
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        row2.setOpaque(false);

        ModernButton searchButton = new ModernButton("🔍 Search Books", DarkTheme.PRIMARY);
        searchButton.setPreferredSize(new Dimension(180, 45));
        searchButton.addActionListener(e -> performSearch());

        ModernButton clearButton = new ModernButton("Clear Filters", DarkTheme.ERROR);
        clearButton.setPreferredSize(new Dimension(150, 45));
        clearButton.addActionListener(e -> clearFilters());

        JPanel sortPanel = new JPanel(new BorderLayout(5, 0));
        sortPanel.setOpaque(false);
        JLabel sortLabel = new JLabel("Sort by:");
        sortLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        sortLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        sortCombo = new JComboBox<>(new String[]{"Title A-Z", "Title Z-A", "Author A-Z", "Author Z-A", "Newest First", "Oldest First"});
        sortCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sortCombo.setBackground(DarkTheme.SURFACE_LIGHT);
        sortCombo.setForeground(DarkTheme.TEXT_PRIMARY);
        sortCombo.addActionListener(e -> sortResults());
        sortPanel.add(sortLabel, BorderLayout.WEST);
        sortPanel.add(sortCombo, BorderLayout.CENTER);

        row2.add(searchButton);
        row2.add(clearButton);
        row2.add(sortPanel);

        filterPanel.add(row1);
        filterPanel.add(row2);

        // Table with Scroll
        String[] columns = {"ID", "Title", "Author", "ISBN", "Category", "Available", "Total", "Added Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        booksTable = new ModernTable(tableModel);

        // Custom renderer for availability
        booksTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value instanceof Integer) {
                    int available = (int) value;
                    setHorizontalAlignment(SwingConstants.CENTER);
                    if (available == 0) {
                        setForeground(DarkTheme.ERROR);
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else if (available < 5) {
                        setForeground(DarkTheme.WARNING);
                    } else {
                        setForeground(DarkTheme.SUCCESS);
                    }
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(booksTable);
        scrollPane.setBorder(new EmptyBorder(0, 30, 30, 30));
        scrollPane.getViewport().setBackground(DarkTheme.BACKGROUND);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        // Results summary - Store reference
        resultsLabel = new JLabel("0 books found");
        resultsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        resultsLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        resultsLabel.setBorder(new EmptyBorder(0, 30, 10, 30));

        // Quick Search Panel (added at the top of results)
        JPanel quickSearchPanel = new JPanel(new BorderLayout(10, 0));
        quickSearchPanel.setBorder(new EmptyBorder(0, 30, 10, 30));
        quickSearchPanel.setBackground(DarkTheme.BACKGROUND);

        JPanel quickSearchInner = new JPanel(new BorderLayout(10, 0));
        quickSearchInner.setOpaque(false);

        ModernTextField quickSearchField = new ModernTextField(20);
        quickSearchField.setToolTipText("Quick search in current results");
        quickSearchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filterTable(quickSearchField.getText());
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filterTable(quickSearchField.getText());
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filterTable(quickSearchField.getText());
            }
        });

        JLabel quickSearchLabel = new JLabel("Quick Filter:");
        quickSearchLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        quickSearchLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        quickSearchInner.add(quickSearchLabel, BorderLayout.WEST);
        quickSearchInner.add(quickSearchField, BorderLayout.CENTER);

        ModernButton clearQuickSearch = new ModernButton("Clear", DarkTheme.ERROR);
        clearQuickSearch.setPreferredSize(new Dimension(80, 35));
        clearQuickSearch.addActionListener(e -> {
            quickSearchField.setText("");
            booksTable.clearSearchHighlight();
        });
        quickSearchInner.add(clearQuickSearch, BorderLayout.EAST);

        quickSearchPanel.add(quickSearchInner, BorderLayout.CENTER);
        quickSearchPanel.add(resultsLabel, BorderLayout.EAST);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        buttonPanel.setBackground(DarkTheme.BACKGROUND);

        ModernButton exportButton = new ModernButton("📄 Export Results", new Color(52, 152, 219));
        exportButton.setPreferredSize(new Dimension(180, 40));
        exportButton.addActionListener(e -> exportResults());

        ModernButton closeButton = new ModernButton("Close", new Color(149, 165, 166));
        closeButton.setPreferredSize(new Dimension(150, 40));
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(exportButton);
        buttonPanel.add(closeButton);

        // Main layout
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(DarkTheme.BACKGROUND);
        contentPanel.add(filterPanel, BorderLayout.NORTH);
        contentPanel.add(quickSearchPanel, BorderLayout.CENTER);
        contentPanel.add(scrollPane, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadAllBooks() {
        tableModel.setRowCount(0);
        List<Book> allBooks = bookDAO.getAllBooks();

        // Sort by default (Title A-Z)
        allBooks.sort(Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER));

        for (Book book : allBooks) {
            addBookToTable(book);
        }
        updateResultsLabel(allBooks.size());
    }

    private void addBookToTable(Book book) {
        Object[] row = {
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getCategory(),
                book.getAvailable(),
                book.getQuantity(),
                book.getAddedDate()
        };
        tableModel.addRow(row);
    }

    private void performSearch() {
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String category = categoryField.getText().trim();
        String isbn = isbnField.getText().trim();
        boolean availableOnly = availableOnlyCheck.isSelected();

        List<Book> results = bookDAO.searchBooksAdvanced(title, author, category, isbn, availableOnly);

        tableModel.setRowCount(0);
        for (Book book : results) {
            addBookToTable(book);
        }

        // Apply sorting after search
        sortResults();
        updateResultsLabel(results.size());
    }

    private void sortResults() {
        String sortBy = (String) sortCombo.getSelectedItem();
        List<Book> currentBooks = new ArrayList<>();

        // Get current books from table
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String id = (String) tableModel.getValueAt(i, 0);
            Book book = bookDAO.getBookById(id);
            if (book != null) {
                currentBooks.add(book);
            }
        }

        // Sort based on selection
        switch (sortBy) {
            case "Title A-Z":
                currentBooks.sort(Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER));
                break;
            case "Title Z-A":
                currentBooks.sort(Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER).reversed());
                break;
            case "Author A-Z":
                currentBooks.sort(Comparator.comparing(Book::getAuthor, String.CASE_INSENSITIVE_ORDER));
                break;
            case "Author Z-A":
                currentBooks.sort(Comparator.comparing(Book::getAuthor, String.CASE_INSENSITIVE_ORDER).reversed());
                break;
            case "Newest First":
                currentBooks.sort(Comparator.comparing(Book::getAddedDate).reversed());
                break;
            case "Oldest First":
                currentBooks.sort(Comparator.comparing(Book::getAddedDate));
                break;
        }

        // Refresh table with sorted results
        tableModel.setRowCount(0);
        for (Book book : currentBooks) {
            addBookToTable(book);
        }
    }

    private void filterTable(String searchText) {
        if (searchText.isEmpty()) {
            booksTable.clearSearchHighlight();
            return;
        }

        booksTable.setSearchText(searchText);

        // Highlight rows that match
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            boolean found = false;
            for (int j = 0; j < tableModel.getColumnCount(); j++) {
                Object value = tableModel.getValueAt(i, j);
                if (value != null && value.toString().toLowerCase().contains(searchText.toLowerCase())) {
                    found = true;
                    break;
                }
            }

            // Scroll to first match
            if (found && i == 0) {
                booksTable.scrollRectToVisible(booksTable.getCellRect(i, 0, true));
            }
        }
    }

    private void clearFilters() {
        titleField.setText("");
        authorField.setText("");
        categoryField.setText("");
        isbnField.setText("");
        availableOnlyCheck.setSelected(false);
        sortCombo.setSelectedIndex(0);
        loadAllBooks();
        booksTable.clearSearchHighlight();
    }

    private void updateResultsLabel(int count) {
        if (resultsLabel != null) {
            resultsLabel.setText(count + " books found");
        }
    }

    private void exportResults() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Search Results");
        fileChooser.setSelectedFile(new File("book_search_results_" + LocalDate.now() + ".csv"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try (PrintWriter writer = new PrintWriter(file)) {
                // Write header
                for (int i = 0; i < tableModel.getColumnCount(); i++) {
                    writer.print("\"" + tableModel.getColumnName(i) + "\"");
                    if (i < tableModel.getColumnCount() - 1) writer.print(",");
                }
                writer.println();

                // Write data
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    for (int j = 0; j < tableModel.getColumnCount(); j++) {
                        Object value = tableModel.getValueAt(i, j);
                        writer.print("\"" + (value != null ? value.toString() : "") + "\"");
                        if (j < tableModel.getColumnCount() - 1) writer.print(",");
                    }
                    writer.println();
                }

                JOptionPane.showMessageDialog(this,
                        "Results exported successfully to:\n" + file.getAbsolutePath(),
                        "Export Complete",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this,
                        "Error exporting results: " + e.getMessage(),
                        "Export Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

class ModernMemberSearchDialog extends JDialog {
    private UserDAO userDAO;
    private ModernTable membersTable;
    private DefaultTableModel tableModel;
    private JTextField nameField, emailField, phoneField, idField;
    private JComboBox<String> sortCombo;
    private JLabel resultsLabel; // Added reference to results label

    public ModernMemberSearchDialog(JFrame parent) {
        super(parent, "Member Search", true);
        this.userDAO = new UserDAO();
        initializeUI();
        loadAllMembers();
    }

    private void initializeUI() {
        setSize(1100, 650);
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(DarkTheme.BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(DarkTheme.BACKGROUND);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DarkTheme.SURFACE_LIGHT);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Member Search");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        JLabel subTitleLabel = new JLabel("Search and filter library members");
        subTitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subTitleLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(subTitleLabel, BorderLayout.EAST);

        // Search Filters Panel
        JPanel filterPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        filterPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        filterPanel.setBackground(DarkTheme.BACKGROUND);

        // First row of filters
        JPanel row1 = new JPanel(new GridLayout(1, 4, 10, 10));
        row1.setOpaque(false);

        // Name filter
        JPanel namePanel = new JPanel(new BorderLayout(5, 5));
        namePanel.setOpaque(false);
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nameLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        nameField = new ModernTextField(15);
        nameField.setToolTipText("Search by member name");
        namePanel.add(nameLabel, BorderLayout.NORTH);
        namePanel.add(nameField, BorderLayout.CENTER);

        // Email filter
        JPanel emailPanel = new JPanel(new BorderLayout(5, 5));
        emailPanel.setOpaque(false);
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        emailLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        emailField = new ModernTextField(15);
        emailField.setToolTipText("Search by email address");
        emailPanel.add(emailLabel, BorderLayout.NORTH);
        emailPanel.add(emailField, BorderLayout.CENTER);

        // Phone filter
        JPanel phonePanel = new JPanel(new BorderLayout(5, 5));
        phonePanel.setOpaque(false);
        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        phoneLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        phoneField = new ModernTextField(15);
        phoneField.setToolTipText("Search by phone number");
        phonePanel.add(phoneLabel, BorderLayout.NORTH);
        phonePanel.add(phoneField, BorderLayout.CENTER);

        // ID filter
        JPanel idPanel = new JPanel(new BorderLayout(5, 5));
        idPanel.setOpaque(false);
        JLabel idLabel = new JLabel("Member ID:");
        idLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        idLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        idField = new ModernTextField(15);
        idField.setToolTipText("Search by member ID");
        idPanel.add(idLabel, BorderLayout.NORTH);
        idPanel.add(idField, BorderLayout.CENTER);

        row1.add(namePanel);
        row1.add(emailPanel);
        row1.add(phonePanel);
        row1.add(idPanel);

        // Second row with search button and sort
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        row2.setOpaque(false);

        ModernButton searchButton = new ModernButton("🔍 Search Members", DarkTheme.INFO);
        searchButton.setPreferredSize(new Dimension(180, 45));
        searchButton.addActionListener(e -> performSearch());

        ModernButton clearButton = new ModernButton("Clear Filters", DarkTheme.ERROR);
        clearButton.setPreferredSize(new Dimension(150, 45));
        clearButton.addActionListener(e -> clearFilters());

        JPanel sortPanel = new JPanel(new BorderLayout(5, 0));
        sortPanel.setOpaque(false);
        JLabel sortLabel = new JLabel("Sort by:");
        sortLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        sortLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        sortCombo = new JComboBox<>(new String[]{"Name A-Z", "Name Z-A", "Member ID", "Newest First"});
        sortCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sortCombo.setBackground(DarkTheme.SURFACE_LIGHT);
        sortCombo.setForeground(DarkTheme.TEXT_PRIMARY);
        sortCombo.addActionListener(e -> sortResults());
        sortPanel.add(sortLabel, BorderLayout.WEST);
        sortPanel.add(sortCombo, BorderLayout.CENTER);

        row2.add(searchButton);
        row2.add(clearButton);
        row2.add(sortPanel);

        filterPanel.add(row1);
        filterPanel.add(row2);

        // Table with Scroll
        String[] columns = {"Member ID", "Name", "Email", "Phone", "Address", "Books Borrowed"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        membersTable = new ModernTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(membersTable);
        scrollPane.setBorder(new EmptyBorder(0, 30, 30, 30));
        scrollPane.getViewport().setBackground(DarkTheme.BACKGROUND);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        // Results summary - Store reference
        resultsLabel = new JLabel("0 members found");
        resultsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        resultsLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        resultsLabel.setBorder(new EmptyBorder(0, 30, 10, 30));

        // Quick Search Panel
        JPanel quickSearchPanel = new JPanel(new BorderLayout(10, 0));
        quickSearchPanel.setBorder(new EmptyBorder(0, 30, 10, 30));
        quickSearchPanel.setBackground(DarkTheme.BACKGROUND);

        JPanel quickSearchInner = new JPanel(new BorderLayout(10, 0));
        quickSearchInner.setOpaque(false);

        ModernTextField quickSearchField = new ModernTextField(20);
        quickSearchField.setToolTipText("Quick search in current results");
        quickSearchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filterTable(quickSearchField.getText());
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filterTable(quickSearchField.getText());
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filterTable(quickSearchField.getText());
            }
        });

        JLabel quickSearchLabel = new JLabel("Quick Filter:");
        quickSearchLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        quickSearchLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        quickSearchInner.add(quickSearchLabel, BorderLayout.WEST);
        quickSearchInner.add(quickSearchField, BorderLayout.CENTER);

        ModernButton clearQuickSearch = new ModernButton("Clear", DarkTheme.ERROR);
        clearQuickSearch.setPreferredSize(new Dimension(80, 35));
        clearQuickSearch.addActionListener(e -> {
            quickSearchField.setText("");
            membersTable.clearSearchHighlight();
        });
        quickSearchInner.add(clearQuickSearch, BorderLayout.EAST);

        quickSearchPanel.add(quickSearchInner, BorderLayout.CENTER);
        quickSearchPanel.add(resultsLabel, BorderLayout.EAST);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        buttonPanel.setBackground(DarkTheme.BACKGROUND);

        ModernButton viewDetailsButton = new ModernButton("View Details", new Color(155, 89, 182));
        viewDetailsButton.setPreferredSize(new Dimension(150, 40));
        viewDetailsButton.addActionListener(e -> viewMemberDetails());

        ModernButton closeButton = new ModernButton("Close", new Color(149, 165, 166));
        closeButton.setPreferredSize(new Dimension(150, 40));
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(viewDetailsButton);
        buttonPanel.add(closeButton);

        // Main layout
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(DarkTheme.BACKGROUND);
        contentPanel.add(filterPanel, BorderLayout.NORTH);
        contentPanel.add(quickSearchPanel, BorderLayout.CENTER);
        contentPanel.add(scrollPane, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadAllMembers() {
        tableModel.setRowCount(0);
        List<User> allMembers = userDAO.getMembers();

        // Sort by default (Name A-Z)
        allMembers.sort(Comparator.comparing(User::getName, String.CASE_INSENSITIVE_ORDER));

        for (User member : allMembers) {
            addMemberToTable(member);
        }
        updateResultsLabel(allMembers.size());
    }

    private void addMemberToTable(User member) {
        // Get borrowed books count (this would need a TransactionDAO)
        int borrowedCount = 0; // You can implement this if needed

        Object[] row = {
                member.getId(),
                member.getName(),
                member.getEmail(),
                member.getPhone(),
                member.getAddress(),
                borrowedCount
        };
        tableModel.addRow(row);
    }

    private void performSearch() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String memberId = idField.getText().trim();

        List<User> results = userDAO.searchMembers(name, email, phone, memberId);

        tableModel.setRowCount(0);
        for (User member : results) {
            addMemberToTable(member);
        }

        // Apply sorting after search
        sortResults();
        updateResultsLabel(results.size());
    }

    private void sortResults() {
        String sortBy = (String) sortCombo.getSelectedItem();
        List<User> currentMembers = new ArrayList<>();

        // Get current members from table
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String id = (String) tableModel.getValueAt(i, 0);
            User member = userDAO.getUserById(id);
            if (member != null) {
                currentMembers.add(member);
            }
        }

        // Sort based on selection
        switch (sortBy) {
            case "Name A-Z":
                currentMembers.sort(Comparator.comparing(User::getName, String.CASE_INSENSITIVE_ORDER));
                break;
            case "Name Z-A":
                currentMembers.sort(Comparator.comparing(User::getName, String.CASE_INSENSITIVE_ORDER).reversed());
                break;
            case "Member ID":
                currentMembers.sort(Comparator.comparing(User::getId));
                break;
            case "Newest First":
                // Note: This requires adding registration date to User model
                currentMembers.sort((u1, u2) -> u1.getName().compareTo(u2.getName())); // Placeholder
                break;
        }

        // Refresh table with sorted results
        tableModel.setRowCount(0);
        for (User member : currentMembers) {
            addMemberToTable(member);
        }
    }

    private void filterTable(String searchText) {
        if (searchText.isEmpty()) {
            membersTable.clearSearchHighlight();
            return;
        }

        membersTable.setSearchText(searchText);

        // Highlight rows that match
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            boolean found = false;
            for (int j = 0; j < tableModel.getColumnCount(); j++) {
                Object value = tableModel.getValueAt(i, j);
                if (value != null && value.toString().toLowerCase().contains(searchText.toLowerCase())) {
                    found = true;
                    break;
                }
            }

            // Scroll to first match
            if (found && i == 0) {
                membersTable.scrollRectToVisible(membersTable.getCellRect(i, 0, true));
            }
        }
    }

    private void clearFilters() {
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        idField.setText("");
        sortCombo.setSelectedIndex(0);
        loadAllMembers();
        membersTable.clearSearchHighlight();
    }

    private void updateResultsLabel(int count) {
        if (resultsLabel != null) {
            resultsLabel.setText(count + " members found");
        }
    }

    private void viewMemberDetails() {
        int selectedRow = membersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a member to view details",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String memberId = (String) tableModel.getValueAt(selectedRow, 0);
        User member = userDAO.getUserById(memberId);

        if (member != null) {
            String details = "<html><div style='padding: 10px;'>" +
                    "<h3>Member Details</h3>" +
                    "<table style='border-collapse: collapse; width: 100%;'>" +
                    "<tr><td style='padding: 5px; font-weight: bold;'>Member ID:</td><td style='padding: 5px;'>" + member.getId() + "</td></tr>" +
                    "<tr><td style='padding: 5px; font-weight: bold;'>Name:</td><td style='padding: 5px;'>" + member.getName() + "</td></tr>" +
                    "<tr><td style='padding: 5px; font-weight: bold;'>Email:</td><td style='padding: 5px;'>" + member.getEmail() + "</td></tr>" +
                    "<tr><td style='padding: 5px; font-weight: bold;'>Phone:</td><td style='padding: 5px;'>" + member.getPhone() + "</td></tr>" +
                    "<tr><td style='padding: 5px; font-weight: bold;'>Address:</td><td style='padding: 5px;'>" + member.getAddress() + "</td></tr>" +
                    "</table></div></html>";

            JOptionPane.showMessageDialog(this,
                    details,
                    "Member Information",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
}

// ==================== MODERN LOGIN FRAME ====================

class ModernLoginFrame extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;
    private UserDAO userDAO;

    public ModernLoginFrame() {
        userDAO = new UserDAO();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Intelligent Knowledge Hub ");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(DarkTheme.BACKGROUND);

        // Main panel with split layout
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Left Panel - Graphics/Illustration
        JPanel leftPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;

                // Dark gradient background
                GradientPaint gp = new GradientPaint(0, 0, new Color(25, 25, 35), 0, getHeight(), new Color(15, 15, 25));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                // LibraCore logo illustration
                g2d.setColor(new Color(100, 200, 255, 80));
                g2d.setStroke(new BasicStroke(3));

                // Draw abstract book shapes
                for (int i = 0; i < 5; i++) {
                    int x = 100 + i * 60;
                    int y = 200 - i * 10;
                    int width = 40;
                    int height = 120;

                    // Book spine
                    g2d.fillRect(x, y, 8, height);

                    // Book cover with gradient
                    GradientPaint bookGradient = new GradientPaint(x, y, new Color(52, 152, 219, 100),
                            x + width, y + height, new Color(41, 128, 185, 100));
                    g2d.setPaint(bookGradient);
                    g2d.fillRect(x + 8, y, width - 8, height);

                    // Book details
                    g2d.setColor(new Color(255, 255, 255, 50));
                    g2d.drawLine(x + 12, y + 20, x + 35, y + 20);
                    g2d.drawLine(x + 12, y + 40, x + 30, y + 40);
                    g2d.drawLine(x + 12, y + 60, x + 35, y + 60);
                }

                // Core symbol (concentric circles)
                g2d.setColor(new Color(52, 152, 219, 60));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawOval(200, 350, 100, 100);
                g2d.drawOval(220, 370, 60, 60);
                g2d.drawOval(240, 390, 20, 20);

                // Connection lines
                g2d.drawLine(250, 400, 150, 320);
                g2d.drawLine(250, 400, 350, 320);

                // Text with enhanced typography
                g2d.setColor(new Color(220, 220, 255));
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 36));

                // "LibraCore" text with shadow effect
                g2d.setColor(new Color(255, 255, 255, 30));
                g2d.drawString("Knowledge Hub", 152, 502);

                g2d.setColor(DarkTheme.PRIMARY.brighter());
                g2d.drawString("Knowledge Hub", 150, 500);

                g2d.setFont(new Font("Segoe UI", Font.PLAIN, 15));
                g2d.setColor(DarkTheme.TEXT_SECONDARY);
                g2d.drawString("Intelligent Library Management System", 150, 530);

                // Decorative dots
                g2d.setColor(new Color(52, 152, 219, 40));
                for (int i = 0; i < 20; i++) {
                    int dotX = 50 + (i * 20);
                    int dotY = 100 + (int)(Math.sin(i * 0.5) * 20);
                    g2d.fillOval(dotX, dotY, 3, 3);
                }
            }
        };
        leftPanel.setPreferredSize(new Dimension(500, 700));

        // Right Panel - Login Form
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(DarkTheme.BACKGROUND);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 30, 15, 30);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Logo/Title
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);

        JLabel logoLabel = new JLabel("");
        logoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 40));
        logoLabel.setForeground(DarkTheme.PRIMARY);

        JLabel loginTitle = new JLabel("BookBridge Platform");
        loginTitle.setFont(new Font("Segoe UI", Font.BOLD, 32));
        loginTitle.setForeground(DarkTheme.TEXT_PRIMARY);

        titlePanel.add(logoLabel);
        titlePanel.add(loginTitle);
        rightPanel.add(titlePanel, gbc);

        gbc.gridy = 1;
        JLabel loginSubtitle = new JLabel("Intelligent Library Management", SwingConstants.CENTER);
        loginSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        loginSubtitle.setForeground(DarkTheme.TEXT_SECONDARY);
        rightPanel.add(loginSubtitle, gbc);

        // Email Field
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        JLabel emailLabel = new JLabel("Email Address");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        emailLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        rightPanel.add(emailLabel, gbc);

        gbc.gridy = 3;
        emailField = new ModernTextField(20);
        emailField.setPreferredSize(new Dimension(300, 45));
        rightPanel.add(emailField, gbc);

        // Password Field
        gbc.gridy = 4;
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        passwordLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        rightPanel.add(passwordLabel, gbc);

        gbc.gridy = 5;
        passwordField = new ModernPasswordField(20);
        passwordField.setPreferredSize(new Dimension(300, 45));
        rightPanel.add(passwordField, gbc);

        // Remember me and Forgot password
        gbc.gridy = 6;
        gbc.gridwidth = 1;
        JPanel optionsPanel = new JPanel(new BorderLayout());
        optionsPanel.setOpaque(false);

        JCheckBox rememberCheck = new JCheckBox("Remember me");
        rememberCheck.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        rememberCheck.setOpaque(false);
        rememberCheck.setBackground(DarkTheme.BACKGROUND);
        rememberCheck.setForeground(DarkTheme.TEXT_SECONDARY);
        rememberCheck.setFocusPainted(false);

        JButton forgotButton = new JButton("Forgot password?");
        forgotButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        forgotButton.setForeground(DarkTheme.PRIMARY);
        forgotButton.setBorderPainted(false);
        forgotButton.setContentAreaFilled(false);
        forgotButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotButton.setBackground(DarkTheme.BACKGROUND);
        forgotButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(ModernLoginFrame.this, "Please contact administrator to reset your password.",
                    "Password Reset", JOptionPane.INFORMATION_MESSAGE);
        });

        optionsPanel.add(rememberCheck, BorderLayout.WEST);
        optionsPanel.add(forgotButton, BorderLayout.EAST);
        rightPanel.add(optionsPanel, gbc);

        // Login Button
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        ModernButton loginButton = new ModernButton("Sign In", DarkTheme.PRIMARY);
        loginButton.setPreferredSize(new Dimension(300, 50));
        loginButton.addActionListener(e -> login());
        rightPanel.add(loginButton, gbc);

        // Divider
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        JPanel dividerPanel = new JPanel(new BorderLayout());
        dividerPanel.setOpaque(false);

        JSeparator sep1 = new JSeparator(SwingConstants.HORIZONTAL);
        sep1.setForeground(DarkTheme.BORDER);
        JSeparator sep2 = new JSeparator(SwingConstants.HORIZONTAL);
        sep2.setForeground(DarkTheme.BORDER);
        JLabel orLabel = new JLabel("  or  ");
        orLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        orLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        dividerPanel.add(sep1, BorderLayout.WEST);
        dividerPanel.add(orLabel, BorderLayout.CENTER);
        dividerPanel.add(sep2, BorderLayout.EAST);
        rightPanel.add(dividerPanel, gbc);

        // Register Section
        gbc.gridy = 9;
        JPanel registerPanel = new JPanel();
        registerPanel.setOpaque(false);

        JLabel registerLabel = new JLabel("New to Knowledge Hub?");
        registerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        registerLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        JButton registerButton = new JButton("Register as Member");
        registerButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        registerButton.setForeground(DarkTheme.SUCCESS);
        registerButton.setBorderPainted(false);
        registerButton.setContentAreaFilled(false);
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerButton.setBackground(DarkTheme.BACKGROUND);
        registerButton.addActionListener(e -> openRegisterDialog());

        registerPanel.add(registerLabel);
        registerPanel.add(registerButton);
        rightPanel.add(registerPanel, gbc);

        // Footer
        gbc.gridy = 10;
        JLabel footerLabel = new JLabel("© 2025 knowledge Hub System Developed by Kabbo", SwingConstants.CENTER);
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        footerLabel.setForeground(DarkTheme.TEXT_DISABLED);
        rightPanel.add(footerLabel, gbc);

        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(rightPanel, BorderLayout.CENTER);

        // Add Enter key support for login
        getRootPane().setDefaultButton(loginButton);

        add(mainPanel);
    }

    private void login() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both email and password",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        User user = userDAO.authenticate(email, password);
        if (user != null) {
            JOptionPane.showMessageDialog(this,
                    "Login successful! Welcome, " + user.getName(),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();

            // Add a slight delay for better UX
            javax.swing.Timer timer = new javax.swing.Timer(500, e -> {
                if (user.isAdmin()) {
                    new ModernAdminDashboard(user).setVisible(true);
                } else {
                    new ModernMemberDashboard(user).setVisible(true);
                }
            });
            timer.setRepeats(false);
            timer.start();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Invalid email or password",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openRegisterDialog() {
        new ModernRegisterDialog(this).setVisible(true);
    }
}

// ==================== MODERN ADMIN DASHBOARD (UPDATED WITH SEARCH FEATURES) ====================

class ModernAdminDashboard extends JFrame {
    private User currentUser;
    private BookDAO bookDAO;
    private UserDAO userDAO;
    private TransactionDAO transactionDAO;
    private DashboardCard totalBooksCard, availableBooksCard, totalMembersCard,
            borrowedBooksCard, overdueBooksCard, dateCard;
    private JPanel sidebarStats;
    private javax.swing.Timer refreshTimer;

    public ModernAdminDashboard(User user) {
        this.currentUser = user;
        this.bookDAO = new BookDAO();
        this.userDAO = new UserDAO();
        this.transactionDAO = new TransactionDAO();
        initializeUI();
        startAutoRefresh();
    }

    private void initializeUI() {
        setTitle("Admin Dashboard - Knowledge Hub System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(DarkTheme.BACKGROUND);

        // Create modern menu bar
        JPanel menuBar = new JPanel(new BorderLayout());
        menuBar.setBackground(DarkTheme.SURFACE_LIGHT);
        menuBar.setBorder(new EmptyBorder(0, 20, 0, 20));
        menuBar.setPreferredSize(new Dimension(getWidth(), 70));

        // Logo/Title
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        logoPanel.setBackground(DarkTheme.SURFACE_LIGHT);

        JLabel logoLabel = new JLabel("");
        logoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        logoLabel.setForeground(DarkTheme.PRIMARY);

        JLabel titleLabel = new JLabel("Knowledge Hub System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        JLabel adminLabel = new JLabel("Admin Panel");
        adminLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        adminLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        adminLabel.setBorder(new EmptyBorder(0, 10, 0, 0));

        logoPanel.add(logoLabel);
        logoPanel.add(titleLabel);
        logoPanel.add(adminLabel);

        // User info and controls
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        userPanel.setBackground(DarkTheme.SURFACE_LIGHT);

        JLabel userLabel = new JLabel("" + currentUser.getName());
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        ModernButton refreshButton = new ModernButton("🔄 Refresh", DarkTheme.PRIMARY);
        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refreshButton.setPreferredSize(new Dimension(100, 40));
        refreshButton.addActionListener(e -> refreshDashboard());

        ModernButton logoutButton = new ModernButton("Logout", DarkTheme.ERROR);
        logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoutButton.setPreferredSize(new Dimension(100, 40));
        logoutButton.addActionListener(e -> logout());

        userPanel.add(refreshButton);
        userPanel.add(userLabel);
        userPanel.add(logoutButton);

        menuBar.add(logoPanel, BorderLayout.WEST);
        menuBar.add(userPanel, BorderLayout.EAST);

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(DarkTheme.SURFACE);
        sidebar.setPreferredSize(new Dimension(250, getHeight()));
        sidebar.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 0, 1, DarkTheme.BORDER),
                new EmptyBorder(20, 0, 20, 0)
        ));

        // Sidebar title
        JLabel sidebarTitle = new JLabel("MAIN NAVIGATION");
        sidebarTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        sidebarTitle.setForeground(DarkTheme.TEXT_DISABLED);
        sidebarTitle.setBorder(new EmptyBorder(10, 25, 10, 25));
        sidebarTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(sidebarTitle);

        // Navigation items - UPDATED WITH SEARCH OPTIONS
        String[] navItems = {"Dashboard", "Books", "Search Books", "Members", "Search Members",
                "Issue Book", "Return Book", "Transactions", "Reports", "Add Member", "Settings"};
        String[] navIcons = {"📊", "📚", "🔍", "👥", "🔎", "📖", "↩️", "📋", "📈", "➕", "⚙️"};
        Color[] navColors = {DarkTheme.PRIMARY, new Color(66, 133, 244), new Color(41, 128, 185),
                new Color(52, 168, 83), new Color(39, 174, 96),
                new Color(249, 167, 62), new Color(219, 68, 55), new Color(156, 39, 176),
                new Color(0, 172, 193), new Color(121, 85, 72), new Color(158, 158, 158)};

        for (int i = 0; i < navItems.length; i++) {
            JPanel navItem = createEnhancedNavItem(navItems[i], navIcons[i], navColors[i], i == 0);
            navItem.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(navItem);
        }

        sidebar.add(Box.createVerticalGlue());

        // Quick stats in sidebar
        sidebarStats = new JPanel();
        sidebarStats.setLayout(new BoxLayout(sidebarStats, BoxLayout.Y_AXIS));
        sidebarStats.setBorder(new EmptyBorder(20, 25, 20, 25));
        sidebarStats.setBackground(DarkTheme.SURFACE_LIGHT);
        sidebarStats.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel statsTitle = new JLabel("QUICK STATS");
        statsTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statsTitle.setForeground(DarkTheme.TEXT_DISABLED);
        statsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarStats.add(statsTitle);

        // Add quick stats (will be updated by refreshDashboard())
        updateSidebarStats();

        sidebar.add(sidebarStats);

        // Main content area
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(DarkTheme.BACKGROUND);

        // Welcome header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(new EmptyBorder(30, 30, 20, 30));
        headerPanel.setBackground(DarkTheme.BACKGROUND);

        JLabel welcomeLabel = new JLabel("Welcome back, " + currentUser.getName() + "!");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        welcomeLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        JLabel dateLabel = new JLabel("📅 " + LocalDate.now().toString());
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        headerPanel.add(welcomeLabel, BorderLayout.WEST);
        headerPanel.add(dateLabel, BorderLayout.EAST);

        contentPanel.add(headerPanel, BorderLayout.NORTH);

        // Dashboard cards
        JPanel cardsPanel = new JPanel(new GridLayout(2, 3, 20, 20));
        cardsPanel.setBorder(new EmptyBorder(0, 30, 30, 30));
        cardsPanel.setBackground(DarkTheme.BACKGROUND);

        // Create cards with initial values
        int totalBooks = bookDAO.getAllBooks().size();
        int availableBooks = bookDAO.getAvailableBooks().size();
        int totalMembers = userDAO.getMembers().size();
        int borrowedBooks = transactionDAO.getBorrowedTransactions().size();
        int overdueBooks = transactionDAO.getOverdueTransactions().size();

        totalBooksCard = new DashboardCard("Total Books", String.valueOf(totalBooks), "📚", DarkTheme.PRIMARY);
        availableBooksCard = new DashboardCard("Available Books", String.valueOf(availableBooks), "✅", DarkTheme.SUCCESS);
        totalMembersCard = new DashboardCard("Total Members", String.valueOf(totalMembers), "👥", DarkTheme.INFO);
        borrowedBooksCard = new DashboardCard("Borrowed Books", String.valueOf(borrowedBooks), "📖", DarkTheme.WARNING);
        overdueBooksCard = new DashboardCard("Overdue Books", String.valueOf(overdueBooks), "⏰", DarkTheme.ERROR);
        dateCard = new DashboardCard("Today's Date", LocalDate.now().toString(), "📅", new Color(230, 126, 34));

        cardsPanel.add(totalBooksCard);
        cardsPanel.add(availableBooksCard);
        cardsPanel.add(totalMembersCard);
        cardsPanel.add(borrowedBooksCard);
        cardsPanel.add(overdueBooksCard);
        cardsPanel.add(dateCard);

        contentPanel.add(cardsPanel, BorderLayout.CENTER);

        // Quick actions
        JPanel actionsPanel = new JPanel(new GridLayout(2, 3, 20, 20));
        actionsPanel.setBorder(new EmptyBorder(0, 30, 30, 30));
        actionsPanel.setBackground(DarkTheme.BACKGROUND);

        actionsPanel.add(new ActionCard("Add New Book", "Add a new book to the library", "📕", DarkTheme.PRIMARY,
                e -> openAddBookDialog()));
        actionsPanel.add(new ActionCard("Advanced Book Search", "Search books with filters", "🔍", new Color(41, 128, 185),
                e -> openBookSearchDialog()));
        actionsPanel.add(new ActionCard("Manage Members", "View and manage library members", "👥", DarkTheme.INFO,
                e -> openMembersView()));
        actionsPanel.add(new ActionCard("Search Members", "Find members quickly", "🔎", new Color(39, 174, 96),
                e -> openMemberSearchDialog()));
        actionsPanel.add(new ActionCard("Issue Book", "Issue books to members", "📘", DarkTheme.SUCCESS,
                e -> openIssueBookDialog()));
        actionsPanel.add(new ActionCard("Return Book", "Return borrowed books", "📗", new Color(155, 89, 182),
                e -> openReturnBookDialog()));

        // Split the content panel to show both cards and actions
        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.add(cardsPanel, BorderLayout.CENTER);
        mainContent.add(actionsPanel, BorderLayout.SOUTH);
        contentPanel.add(mainContent, BorderLayout.CENTER);

        // Main layout
        setLayout(new BorderLayout());
        add(menuBar, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel createEnhancedNavItem(String text, String icon, Color color, boolean active) {
        JPanel navItem = new JPanel(new BorderLayout(15, 0));
        navItem.setPreferredSize(new Dimension(250, 50));
        navItem.setMaximumSize(new Dimension(250, 50));
        navItem.setBackground(active ? new Color(color.getRed(), color.getGreen(), color.getBlue(), 50) : DarkTheme.SURFACE);
        navItem.setBorder(new EmptyBorder(0, 20, 0, 20));
        navItem.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Icon panel with enhanced styling
        JPanel iconPanel = new JPanel();
        iconPanel.setPreferredSize(new Dimension(36, 36));
        iconPanel.setBackground(active ? color : DarkTheme.SURFACE_LIGHT);
        iconPanel.setLayout(new GridBagLayout());
        iconPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(active ? color : DarkTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        iconLabel.setForeground(active ? DarkTheme.TEXT_PRIMARY : color);
        iconPanel.add(iconLabel);

        // Text label
        JLabel textLabel = new JLabel(text);
        textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textLabel.setForeground(active ? color : DarkTheme.TEXT_PRIMARY);

        navItem.add(iconPanel, BorderLayout.WEST);
        navItem.add(textLabel, BorderLayout.CENTER);

        // Add hover effect
        navItem.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!active) {
                    navItem.setBackground(DarkTheme.SURFACE_LIGHT);
                    iconPanel.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
                    iconLabel.setForeground(color);
                    textLabel.setForeground(color);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!active) {
                    navItem.setBackground(DarkTheme.SURFACE);
                    iconPanel.setBackground(DarkTheme.SURFACE_LIGHT);
                    iconLabel.setForeground(color);
                    textLabel.setForeground(DarkTheme.TEXT_PRIMARY);
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                // Handle navigation
                switch (text) {
                    case "Dashboard":
                        // Already on dashboard
                        break;
                    case "Books":
                        openBooksView();
                        break;
                    case "Search Books":
                        openBookSearchDialog();
                        break;
                    case "Members":
                        openMembersView();
                        break;
                    case "Search Members":
                        openMemberSearchDialog();
                        break;
                    case "Issue Book":
                        openIssueBookDialog();
                        break;
                    case "Return Book":
                        openReturnBookDialog();
                        break;
                    case "Transactions":
                        openTransactionsView();
                        break;
                    case "Reports":
                        openOverdueReport();
                        break;
                    case "Add Member":
                        openAddMemberDialog();
                        break;
                    case "Settings":
                        openProfileDialog();
                        break;
                }
            }
        });

        return navItem;
    }

    private void updateSidebarStats() {
        sidebarStats.removeAll();

        JLabel statsTitle = new JLabel("QUICK STATS");
        statsTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statsTitle.setForeground(DarkTheme.TEXT_DISABLED);
        statsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarStats.add(statsTitle);

        sidebarStats.add(Box.createVerticalStrut(10));

        // Get latest data
        int totalBooks = bookDAO.getAllBooks().size();
        int totalMembers = userDAO.getMembers().size();
        int borrowedBooks = transactionDAO.getBorrowedTransactions().size();
        int overdueBooks = transactionDAO.getOverdueTransactions().size();

        sidebarStats.add(createStatItem("Total Books", String.valueOf(totalBooks), DarkTheme.PRIMARY));
        sidebarStats.add(Box.createVerticalStrut(10));
        sidebarStats.add(createStatItem("Total Members", String.valueOf(totalMembers), DarkTheme.INFO));
        sidebarStats.add(Box.createVerticalStrut(10));
        sidebarStats.add(createStatItem("Borrowed", String.valueOf(borrowedBooks), DarkTheme.WARNING));
        sidebarStats.add(Box.createVerticalStrut(10));
        sidebarStats.add(createStatItem("Overdue", String.valueOf(overdueBooks), DarkTheme.ERROR));

        sidebarStats.revalidate();
        sidebarStats.repaint();
    }

    private JPanel createStatItem(String label, String value, Color color) {
        JPanel statItem = new JPanel(new BorderLayout());
        statItem.setOpaque(false);

        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        labelLbl.setForeground(DarkTheme.TEXT_SECONDARY);

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        valueLbl.setForeground(color);

        statItem.add(labelLbl, BorderLayout.WEST);
        statItem.add(valueLbl, BorderLayout.EAST);

        return statItem;
    }

    private void refreshDashboard() {
        // Reload DAOs to get fresh data
        bookDAO = new BookDAO();
        userDAO = new UserDAO();
        transactionDAO = new TransactionDAO();

        // Get latest data
        int totalBooks = bookDAO.getAllBooks().size();
        int availableBooks = bookDAO.getAvailableBooks().size();
        int totalMembers = userDAO.getMembers().size();
        int borrowedBooks = transactionDAO.getBorrowedTransactions().size();
        int overdueBooks = transactionDAO.getOverdueTransactions().size();

        // Update dashboard cards
        totalBooksCard.updateValue(String.valueOf(totalBooks));
        availableBooksCard.updateValue(String.valueOf(availableBooks));
        totalMembersCard.updateValue(String.valueOf(totalMembers));
        borrowedBooksCard.updateValue(String.valueOf(borrowedBooks));
        overdueBooksCard.updateValue(String.valueOf(overdueBooks));
        dateCard.updateValue(LocalDate.now().toString());

        // Update sidebar stats
        updateSidebarStats();
    }

    private void startAutoRefresh() {
        refreshTimer = new javax.swing.Timer(5000, e -> refreshDashboard()); // Refresh every 5 seconds
        refreshTimer.start();
    }

    private void openAddBookDialog() {
        new ModernAddBookDialog(this).setVisible(true);
        // Refresh dashboard when dialog closes
        SwingUtilities.invokeLater(() -> refreshDashboard());
    }

    private void openBooksView() {
        new ModernBooksViewDialog(this, true).setVisible(true);
        // Refresh dashboard when dialog closes
        SwingUtilities.invokeLater(() -> refreshDashboard());
    }

    private void openBookSearchDialog() {
        new ModernBookSearchDialog(this).setVisible(true);
    }

    private void openMembersView() {
        new ModernMembersViewDialog(this).setVisible(true);
        // Refresh dashboard when dialog closes
        SwingUtilities.invokeLater(() -> refreshDashboard());
    }

    private void openMemberSearchDialog() {
        new ModernMemberSearchDialog(this).setVisible(true);
    }

    private void openIssueBookDialog() {
        new ModernIssueBookDialog(this).setVisible(true);
        // Refresh dashboard when dialog closes
        SwingUtilities.invokeLater(() -> refreshDashboard());
    }

    private void openReturnBookDialog() {
        new ModernReturnBookDialog(this).setVisible(true);
        // Refresh dashboard when dialog closes
        SwingUtilities.invokeLater(() -> refreshDashboard());
    }

    private void openAddMemberDialog() {
        new ModernAddMemberDialog(this).setVisible(true);
        // Refresh dashboard when dialog closes
        SwingUtilities.invokeLater(() -> refreshDashboard());
    }

    private void openTransactionsView() {
        new ModernTransactionsViewDialog(this).setVisible(true);
    }

    private void openOverdueReport() {
        new ModernOverdueReportDialog(this).setVisible(true);
    }

    private void openProfileDialog() {
        new ModernProfileDialog(this, currentUser).setVisible(true);
    }

    private void logout() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new ModernLoginFrame().setVisible(true);
        }
    }
}

// ==================== MODERN MEMBER DASHBOARD (UPDATED WITH SEARCH) ====================

class ModernMemberDashboard extends JFrame {
    private User currentUser;
    private BookDAO bookDAO;
    private TransactionDAO transactionDAO;

    public ModernMemberDashboard(User user) {
        this.currentUser = user;
        this.bookDAO = new BookDAO();
        this.transactionDAO = new TransactionDAO();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Member Dashboard - Infinity Knowledge HUB ");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        getContentPane().setBackground(DarkTheme.BACKGROUND);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(DarkTheme.SURFACE_LIGHT);
        header.setBorder(new EmptyBorder(20, 30, 20, 30));

        JPanel headerLeft = new JPanel(new BorderLayout(10, 0));
        headerLeft.setOpaque(false);

        JLabel welcomeLabel = new JLabel(" Welcome to Knowledge Hub");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        welcomeLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        JLabel memberLabel = new JLabel("Member: " + currentUser.getName() + " | ID: " + currentUser.getId());
        memberLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        memberLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        headerLeft.add(welcomeLabel, BorderLayout.NORTH);
        headerLeft.add(memberLabel, BorderLayout.SOUTH);

        ModernButton logoutButton = new ModernButton("Logout", DarkTheme.ERROR);
        logoutButton.setPreferredSize(new Dimension(100, 40));
        logoutButton.addActionListener(e -> logout());

        header.add(headerLeft, BorderLayout.WEST);
        header.add(logoutButton, BorderLayout.EAST);

        // Main content
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(DarkTheme.BACKGROUND);

        // Stats cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        statsPanel.setBackground(DarkTheme.BACKGROUND);

        int totalBooks = bookDAO.getAllBooks().size();
        int availableBooks = bookDAO.getAvailableBooks().size();
        int myBorrowedBooks = transactionDAO.getUserTransactions(currentUser.getId()).stream()
                .filter(t -> "borrowed".equals(t.getStatus()))
                .collect(Collectors.toList())
                .size();

        statsPanel.add(new DashboardCard("Total Books", String.valueOf(totalBooks), "📚", DarkTheme.PRIMARY));
        statsPanel.add(new DashboardCard("Available Books", String.valueOf(availableBooks), "✅", DarkTheme.SUCCESS));
        statsPanel.add(new DashboardCard("My Borrowed Books", String.valueOf(myBorrowedBooks), "📖", DarkTheme.INFO));

        // Action cards with enhanced styling - ADDED SEARCH OPTION
        JPanel actionsPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        actionsPanel.setBorder(new EmptyBorder(0, 30, 30, 30));
        actionsPanel.setBackground(DarkTheme.BACKGROUND);

        actionsPanel.add(new ActionCard("Browse Books", "Search and browse available books", "🔍", DarkTheme.PRIMARY,
                e -> openBrowseBooks()));
        actionsPanel.add(new ActionCard("Search Books", "Advanced book search", "🔎", new Color(41, 128, 185),
                e -> openBookSearchDialog()));
        actionsPanel.add(new ActionCard("My Books", "View your borrowed books", "📚", DarkTheme.SUCCESS,
                e -> openMyBooks()));
        actionsPanel.add(new ActionCard("Return Book", "Return your borrowed books", "↩️", new Color(230, 126, 34),
                e -> openReturnBook()));
        actionsPanel.add(new ActionCard("Book History", "View your borrowing history", "📋", new Color(155, 89, 182),
                e -> openBookHistory()));
        actionsPanel.add(new ActionCard("My Profile", "Update your profile information", "👤", DarkTheme.INFO,
                e -> openProfileDialog()));

        mainPanel.add(statsPanel, BorderLayout.NORTH);
        mainPanel.add(actionsPanel, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel();
        footer.setBackground(DarkTheme.SURFACE);
        footer.setBorder(new EmptyBorder(10, 30, 10, 30));

        JLabel footerLabel = new JLabel("© 2025 Knowledge Hub System | Member Panel | Intelligent Library Management");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footerLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        footer.add(footerLabel);

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private void openBrowseBooks() {
        new ModernBrowseBooksDialog(this, currentUser).setVisible(true);
    }

    private void openBookSearchDialog() {
        new ModernBookSearchDialog(this).setVisible(true);
    }

    private void openMyBooks() {
        new ModernMyBooksDialog(this, currentUser).setVisible(true);
    }

    private void openReturnBook() {
        new ModernMemberReturnBookDialog(this, currentUser).setVisible(true);
    }

    private void openBookHistory() {
        new ModernBookHistoryDialog(this, currentUser).setVisible(true);
    }

    private void openProfileDialog() {
        new ModernProfileDialog(this, currentUser).setVisible(true);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new ModernLoginFrame().setVisible(true);
        }
    }
}

// ==================== MODERN REGISTER DIALOG ====================

class ModernRegisterDialog extends JDialog {
    private JTextField nameField, emailField, phoneField, addressField;
    private JPasswordField passwordField, confirmPasswordField;
    private UserDAO userDAO;

    public ModernRegisterDialog(JFrame parent) {
        super(parent, "Register New Member", true);
        userDAO = new UserDAO();
        initializeUI();
    }

    private void initializeUI() {
        setSize(500, 650);
        setLocationRelativeTo(getParent());
        setResizable(false);
        getContentPane().setBackground(DarkTheme.BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DarkTheme.SURFACE_LIGHT);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JPanel headerContent = new JPanel(new BorderLayout());
        headerContent.setOpaque(false);

        JLabel logoLabel = new JLabel("📚");
        logoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        logoLabel.setForeground(DarkTheme.PRIMARY);

        JLabel titleLabel = new JLabel("Join Knowledge Hub");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        JLabel subTitleLabel = new JLabel("Become a member of our intelligent library");
        subTitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subTitleLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        headerContent.add(logoLabel, BorderLayout.WEST);
        headerContent.add(titleLabel, BorderLayout.CENTER);

        headerPanel.add(headerContent, BorderLayout.NORTH);
        headerPanel.add(subTitleLabel, BorderLayout.SOUTH);

        // Form Panel with Scroll Pane
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(DarkTheme.BACKGROUND);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 5, 10, 5);

        // Name
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel nameLabel = new JLabel("Full Name *");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nameLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(nameLabel, gbc);

        gbc.gridy = 1;
        nameField = new ModernTextField(20);
        nameField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(nameField, gbc);

        // Email
        gbc.gridy = 2;
        JLabel emailLabel = new JLabel("Email Address *");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        emailLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(emailLabel, gbc);

        gbc.gridy = 3;
        emailField = new ModernTextField(20);
        emailField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(emailField, gbc);

        // Phone
        gbc.gridy = 4;
        JLabel phoneLabel = new JLabel("Phone Number *");
        phoneLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        phoneLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(phoneLabel, gbc);

        gbc.gridy = 5;
        phoneField = new ModernTextField(20);
        phoneField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(phoneField, gbc);

        // Address
        gbc.gridy = 6;
        JLabel addressLabel = new JLabel("Address *");
        addressLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        addressLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(addressLabel, gbc);

        gbc.gridy = 7;
        addressField = new ModernTextField(20);
        addressField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(addressField, gbc);

        // Password
        gbc.gridy = 8;
        JLabel passwordLabel = new JLabel("Password *");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        passwordLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(passwordLabel, gbc);

        gbc.gridy = 9;
        passwordField = new ModernPasswordField(20);
        passwordField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(passwordField, gbc);

        // Confirm Password
        gbc.gridy = 10;
        JLabel confirmLabel = new JLabel("Confirm Password *");
        confirmLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        confirmLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(confirmLabel, gbc);

        gbc.gridy = 11;
        confirmPasswordField = new ModernPasswordField(20);
        confirmPasswordField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(confirmPasswordField, gbc);

        // Create scroll pane for form
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(new EmptyBorder(30, 40, 30, 40));
        scrollPane.getViewport().setBackground(DarkTheme.BACKGROUND);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBorder(new EmptyBorder(20, 0, 20, 0));
        buttonPanel.setBackground(DarkTheme.BACKGROUND);

        ModernButton registerButton = new ModernButton("Register", DarkTheme.SUCCESS);
        registerButton.setPreferredSize(new Dimension(150, 45));
        registerButton.addActionListener(e -> register());

        ModernButton cancelButton = new ModernButton("Cancel", DarkTheme.ERROR);
        cancelButton.setPreferredSize(new Dimension(150, 45));
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void register() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        // Validate required fields
        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() ||
                address.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill all required fields (*)",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this,
                    "Passwords do not match",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (userDAO.getUserByEmail(email) != null) {
            JOptionPane.showMessageDialog(this,
                    "Email already exists",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Generate member ID
        String memberId = "MEM" + String.format("%03d", userDAO.getMembers().size() + 1);

        User newMember = new User(memberId, name, email, password, "member", phone, address);

        if (userDAO.addUser(newMember)) {
            JOptionPane.showMessageDialog(this,
                    "<html><div style='text-align: center;'>"
                            + "<h3>Welcome to LibraCore!</h3>"
                            + "<p>Registration successful!</p>"
                            + "<p><b>Your Member ID:</b> " + memberId + "</p>"
                            + "</div></html>",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Registration failed",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}

// ==================== MODERN RETURN BOOK DIALOG ====================

class ModernReturnBookDialog extends JDialog {
    private TransactionDAO transactionDAO;
    private BookDAO bookDAO;
    private JTable transactionsTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;

    public ModernReturnBookDialog(JFrame parent) {
        super(parent, "Return Book", true);
        this.transactionDAO = new TransactionDAO();
        this.bookDAO = new BookDAO();
        initializeUI();
        loadBorrowedTransactions();
    }

    private void initializeUI() {
        setSize(1000, 500);
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(DarkTheme.BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DarkTheme.SURFACE_LIGHT);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Return Books");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        JLabel countLabel = new JLabel(transactionDAO.getBorrowedTransactions().size() + " borrowed books");
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        countLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(countLabel, BorderLayout.EAST);

        // Filter Panel
        JPanel filterPanel = new JPanel(new BorderLayout(10, 0));
        filterPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        filterPanel.setBackground(DarkTheme.BACKGROUND);

        JPanel filterControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterControls.setOpaque(false);

        JLabel filterLabel = new JLabel("Filter by Status:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        statusFilter = new JComboBox<>(new String[]{"All", "Borrowed", "Overdue"});
        statusFilter.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusFilter.setBackground(DarkTheme.SURFACE_LIGHT);
        statusFilter.setForeground(DarkTheme.TEXT_PRIMARY);
        statusFilter.addActionListener(e -> filterTransactions());

        filterControls.add(filterLabel);
        filterControls.add(statusFilter);

        filterPanel.add(filterControls, BorderLayout.WEST);

        // Table with Scroll
        String[] columns = {"Transaction ID", "Book ID", "Book Title", "User ID", "Borrow Date", "Due Date", "Status", "Days Overdue"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        transactionsTable = new ModernTable(tableModel);

        // Custom renderer for status column
        transactionsTable.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);

                if (value != null) {
                    String status = value.toString();
                    if ("overdue".equals(status)) {
                        setForeground(DarkTheme.ERROR);
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else if ("borrowed".equals(status)) {
                        setForeground(DarkTheme.WARNING);
                    } else {
                        setForeground(DarkTheme.SUCCESS);
                    }
                }
                return c;
            }
        });

        // Custom renderer for days overdue
        transactionsTable.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);

                if (value != null && value instanceof Integer) {
                    int days = (int) value;
                    if (days > 0) {
                        setForeground(DarkTheme.ERROR);
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else {
                        setForeground(DarkTheme.TEXT_SECONDARY);
                    }
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(transactionsTable);
        scrollPane.setBorder(new EmptyBorder(0, 30, 30, 30));
        scrollPane.getViewport().setBackground(DarkTheme.BACKGROUND);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        buttonPanel.setBackground(DarkTheme.BACKGROUND);

        ModernButton returnButton = new ModernButton("Return Selected", DarkTheme.SUCCESS);
        returnButton.setPreferredSize(new Dimension(150, 40));
        returnButton.addActionListener(e -> returnSelectedBook());

        ModernButton refreshButton = new ModernButton("Refresh", DarkTheme.PRIMARY);
        refreshButton.setPreferredSize(new Dimension(150, 40));
        refreshButton.addActionListener(e -> loadBorrowedTransactions());

        ModernButton closeButton = new ModernButton("Close", new Color(149, 165, 166));
        closeButton.setPreferredSize(new Dimension(150, 40));
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(returnButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(filterPanel, BorderLayout.CENTER);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadBorrowedTransactions() {
        tableModel.setRowCount(0);
        List<Transaction> transactions = transactionDAO.getBorrowedTransactions();
        addTransactionsToTable(transactions);
    }

    private void addTransactionsToTable(List<Transaction> transactions) {
        for (Transaction transaction : transactions) {
            Book book = bookDAO.getBookById(transaction.getBookId());
            String bookTitle = book != null ? book.getTitle() : "Unknown Book";

            long daysOverdue = 0;
            if (transaction.isOverdue()) {
                daysOverdue = java.time.temporal.ChronoUnit.DAYS.between(
                        transaction.getDueDate(), LocalDate.now());
            }

            Object[] row = {
                    transaction.getId(),
                    transaction.getBookId(),
                    bookTitle,
                    transaction.getUserId(),
                    transaction.getBorrowDate(),
                    transaction.getDueDate(),
                    transaction.isOverdue() ? "overdue" : "borrowed",
                    daysOverdue
            };
            tableModel.addRow(row);
        }
    }

    private void filterTransactions() {
        String filter = (String) statusFilter.getSelectedItem();
        List<Transaction> filteredTransactions = new ArrayList<>();

        if ("All".equals(filter)) {
            filteredTransactions = transactionDAO.getBorrowedTransactions();
        } else if ("Borrowed".equals(filter)) {
            filteredTransactions = transactionDAO.getBorrowedTransactions().stream()
                    .filter(t -> !t.isOverdue())
                    .collect(Collectors.toList());
        } else if ("Overdue".equals(filter)) {
            filteredTransactions = transactionDAO.getOverdueTransactions();
        }

        tableModel.setRowCount(0);
        addTransactionsToTable(filteredTransactions);
    }

    private void returnSelectedBook() {
        int selectedRow = transactionsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a transaction to return",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String transactionId = (String) tableModel.getValueAt(selectedRow, 0);
        String bookId = (String) tableModel.getValueAt(selectedRow, 1);
        String bookTitle = (String) tableModel.getValueAt(selectedRow, 2);
        String userId = (String) tableModel.getValueAt(selectedRow, 3);

        int confirm = JOptionPane.showConfirmDialog(this,
                "<html><div style='text-align: center;'>"
                        + "<h3>Confirm Return</h3>"
                        + "<p>Are you sure you want to return:</p>"
                        + "<p><b>" + bookTitle + "</b></p>"
                        + "<p>Borrowed by User ID: <b>" + userId + "</b></p>"
                        + "</div></html>",
                "Confirm Return",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (transactionDAO.returnBook(transactionId)) {
                // Update book availability
                Book book = bookDAO.getBookById(bookId);
                if (book != null) {
                    book.returnBook();
                    bookDAO.updateBook(book);
                }

                JOptionPane.showMessageDialog(this,
                        "<html><div style='text-align: center;'>"
                                + "<h3>Success!</h3>"
                                + "<p>Book returned successfully!</p>"
                                + "<p><b>Book:</b> " + bookTitle + "</p>"
                                + "<p><b>Return Date:</b> " + LocalDate.now() + "</p>"
                                + "</div></html>",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                loadBorrowedTransactions();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to return book",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

// ==================== MODERN MEMBER RETURN BOOK DIALOG ====================

class ModernMemberReturnBookDialog extends JDialog {
    private User currentUser;
    private TransactionDAO transactionDAO;
    private BookDAO bookDAO;
    private JTable myBooksTable;
    private DefaultTableModel tableModel;

    public ModernMemberReturnBookDialog(JFrame parent, User user) {
        super(parent, "Return My Books", true);
        this.currentUser = user;
        this.transactionDAO = new TransactionDAO();
        this.bookDAO = new BookDAO();
        initializeUI();
        loadMyBorrowedBooks();
    }

    private void initializeUI() {
        setSize(900, 500);
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(DarkTheme.BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DarkTheme.SURFACE_LIGHT);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Return My Books");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        long borrowedCount = transactionDAO.getUserTransactions(currentUser.getId()).stream()
                .filter(t -> "borrowed".equals(t.getStatus()))
                .count();
        JLabel countLabel = new JLabel(borrowedCount + " books borrowed");
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        countLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(countLabel, BorderLayout.EAST);

        // Table with Scroll
        String[] columns = {"Transaction ID", "Book ID", "Title", "Author", "Borrow Date", "Due Date", "Status", "Days Overdue"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        myBooksTable = new ModernTable(tableModel);

        // Custom renderer for status column
        myBooksTable.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);

                if (value != null) {
                    String status = value.toString();
                    if ("overdue".equals(status)) {
                        setForeground(DarkTheme.ERROR);
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else if ("borrowed".equals(status)) {
                        setForeground(DarkTheme.WARNING);
                    }
                }
                return c;
            }
        });

        // Custom renderer for days overdue
        myBooksTable.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);

                if (value != null && value instanceof Integer) {
                    int days = (int) value;
                    if (days > 0) {
                        setForeground(DarkTheme.ERROR);
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else {
                        setForeground(DarkTheme.TEXT_SECONDARY);
                    }
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(myBooksTable);
        scrollPane.setBorder(new EmptyBorder(0, 30, 30, 30));
        scrollPane.getViewport().setBackground(DarkTheme.BACKGROUND);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        buttonPanel.setBackground(DarkTheme.BACKGROUND);

        ModernButton returnButton = new ModernButton("Return Selected", DarkTheme.SUCCESS);
        returnButton.setPreferredSize(new Dimension(150, 40));
        returnButton.addActionListener(e -> returnSelectedBook());

        ModernButton refreshButton = new ModernButton("Refresh", DarkTheme.PRIMARY);
        refreshButton.setPreferredSize(new Dimension(150, 40));
        refreshButton.addActionListener(e -> loadMyBorrowedBooks());

        ModernButton closeButton = new ModernButton("Close", new Color(149, 165, 166));
        closeButton.setPreferredSize(new Dimension(150, 40));
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(returnButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadMyBorrowedBooks() {
        tableModel.setRowCount(0);
        List<Transaction> userTransactions = transactionDAO.getUserTransactions(currentUser.getId());

        for (Transaction transaction : userTransactions) {
            if ("borrowed".equals(transaction.getStatus()) || "overdue".equals(transaction.getStatus())) {
                Book book = bookDAO.getBookById(transaction.getBookId());
                if (book != null) {
                    long daysOverdue = 0;
                    if (transaction.isOverdue()) {
                        daysOverdue = java.time.temporal.ChronoUnit.DAYS.between(
                                transaction.getDueDate(), LocalDate.now());
                    }

                    Object[] row = {
                            transaction.getId(),
                            book.getId(),
                            book.getTitle(),
                            book.getAuthor(),
                            transaction.getBorrowDate(),
                            transaction.getDueDate(),
                            transaction.isOverdue() ? "overdue" : "borrowed",
                            daysOverdue
                    };
                    tableModel.addRow(row);
                }
            }
        }
    }

    private void returnSelectedBook() {
        int selectedRow = myBooksTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a book to return",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String transactionId = (String) tableModel.getValueAt(selectedRow, 0);
        String bookId = (String) tableModel.getValueAt(selectedRow, 1);
        String bookTitle = (String) tableModel.getValueAt(selectedRow, 2);

        int confirm = JOptionPane.showConfirmDialog(this,
                "<html><div style='text-align: center;'>"
                        + "<h3>Confirm Return</h3>"
                        + "<p>Are you sure you want to return:</p>"
                        + "<p><b>" + bookTitle + "</b>?</p>"
                        + "</div></html>",
                "Confirm Return",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (transactionDAO.returnBook(transactionId)) {
                // Update book availability
                Book book = bookDAO.getBookById(bookId);
                if (book != null) {
                    book.returnBook();
                    bookDAO.updateBook(book);
                }

                JOptionPane.showMessageDialog(this,
                        "<html><div style='text-align: center;'>"
                                + "<h3>Success!</h3>"
                                + "<p>Book returned successfully!</p>"
                                + "<p><b>Book:</b> " + bookTitle + "</p>"
                                + "<p><b>Return Date:</b> " + LocalDate.now() + "</p>"
                                + "</div></html>",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                loadMyBorrowedBooks();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to return book",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

// ==================== MODERN DIALOGS IMPLEMENTATION ====================

class ModernAddBookDialog extends JDialog {
    private JTextField idField, titleField, authorField, isbnField, categoryField, quantityField;
    private BookDAO bookDAO;
    private JButton browseButton;

    public ModernAddBookDialog(JFrame parent) {
        super(parent, "Add New Book", true);
        bookDAO = new BookDAO();
        initializeUI();
    }

    private void initializeUI() {
        setSize(550, 650);
        setLocationRelativeTo(getParent());
        setResizable(false);
        getContentPane().setBackground(DarkTheme.BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DarkTheme.SURFACE_LIGHT);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Add New Book");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        JLabel subTitleLabel = new JLabel("Fill in the book details");
        subTitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subTitleLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subTitleLabel, BorderLayout.SOUTH);

        // Form Panel with Scroll Pane
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(DarkTheme.BACKGROUND);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 5, 10, 5);

        // Book ID
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel idLabel = new JLabel("Book ID");
        idLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        idLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(idLabel, gbc);

        gbc.gridy = 1;
        JPanel idPanel = new JPanel(new BorderLayout(10, 0));
        idPanel.setOpaque(false);

        idField = new ModernTextField(15);
        idField.setText("B" + String.format("%03d", bookDAO.getAllBooks().size() + 1));
        idField.setEditable(false);

        browseButton = new ModernButton("Browse Books", DarkTheme.INFO);
        browseButton.setPreferredSize(new Dimension(120, 35));
        browseButton.addActionListener(e -> browseBooks());

        idPanel.add(idField, BorderLayout.CENTER);
        idPanel.add(browseButton, BorderLayout.EAST);
        formPanel.add(idPanel, gbc);

        // Title
        gbc.gridy = 2;
        JLabel titleLabel2 = new JLabel("Title *");
        titleLabel2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLabel2.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(titleLabel2, gbc);

        gbc.gridy = 3;
        titleField = new ModernTextField(25);
        titleField.setPreferredSize(new Dimension(400, 45));
        formPanel.add(titleField, gbc);

        // Author
        gbc.gridy = 4;
        JLabel authorLabel = new JLabel("Author *");
        authorLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        authorLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(authorLabel, gbc);

        gbc.gridy = 5;
        authorField = new ModernTextField(25);
        authorField.setPreferredSize(new Dimension(400, 45));
        formPanel.add(authorField, gbc);

        // ISBN
        gbc.gridy = 6;
        JLabel isbnLabel = new JLabel("ISBN *");
        isbnLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        isbnLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(isbnLabel, gbc);

        gbc.gridy = 7;
        isbnField = new ModernTextField(25);
        isbnField.setPreferredSize(new Dimension(400, 45));
        formPanel.add(isbnField, gbc);

        // Category
        gbc.gridy = 8;
        JLabel categoryLabel = new JLabel("Category *");
        categoryLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        categoryLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(categoryLabel, gbc);

        gbc.gridy = 9;
        categoryField = new ModernTextField(25);
        categoryField.setPreferredSize(new Dimension(400, 45));
        formPanel.add(categoryField, gbc);

        // Quantity
        gbc.gridy = 10;
        JLabel quantityLabel = new JLabel("Quantity *");
        quantityLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        quantityLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(quantityLabel, gbc);

        gbc.gridy = 11;
        quantityField = new ModernTextField(25);
        quantityField.setPreferredSize(new Dimension(400, 45));
        formPanel.add(quantityField, gbc);

        // Create scroll pane for form
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(new EmptyBorder(30, 40, 30, 40));
        scrollPane.getViewport().setBackground(DarkTheme.BACKGROUND);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBorder(new EmptyBorder(20, 0, 20, 0));
        buttonPanel.setBackground(DarkTheme.BACKGROUND);

        ModernButton addButton = new ModernButton("Add Book", DarkTheme.SUCCESS);
        addButton.setPreferredSize(new Dimension(150, 45));
        addButton.addActionListener(e -> addBook());

        ModernButton cancelButton = new ModernButton("Cancel", DarkTheme.ERROR);
        cancelButton.setPreferredSize(new Dimension(150, 45));
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(addButton);
        buttonPanel.add(cancelButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void browseBooks() {
        JDialog browseDialog = new JDialog(this, "Browse Books", true);
        browseDialog.setSize(800, 500);
        browseDialog.setLocationRelativeTo(this);
        browseDialog.getContentPane().setBackground(DarkTheme.BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DarkTheme.SURFACE_LIGHT);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Browse Existing Books");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        headerPanel.add(titleLabel, BorderLayout.NORTH);

        // Search Panel
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        searchPanel.setBackground(DarkTheme.BACKGROUND);

        ModernTextField searchField = new ModernTextField(20);
        searchField.setPreferredSize(new Dimension(300, 40));

        ModernButton searchButton = new ModernButton("Search", DarkTheme.PRIMARY);
        searchButton.setPreferredSize(new Dimension(100, 40));

        searchPanel.add(new JLabel("Search by Title, Author or ISBN:"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        // Table
        String[] columns = {"ID", "Title", "Author", "ISBN", "Category", "Available", "Total"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable booksTable = new ModernTable(tableModel);

        // Load books
        for (Book book : bookDAO.getAllBooks()) {
            Object[] row = {
                    book.getId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getIsbn(),
                    book.getCategory(),
                    book.getAvailable(),
                    book.getQuantity()
            };
            tableModel.addRow(row);
        }

        JScrollPane tableScroll = new JScrollPane(booksTable);
        tableScroll.setBorder(new EmptyBorder(0, 30, 30, 30));
        tableScroll.getViewport().setBackground(DarkTheme.BACKGROUND);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        buttonPanel.setBackground(DarkTheme.BACKGROUND);

        ModernButton selectButton = new ModernButton("Select Book", DarkTheme.SUCCESS);
        selectButton.setPreferredSize(new Dimension(150, 40));
        selectButton.addActionListener(e -> {
            int selectedRow = booksTable.getSelectedRow();
            if (selectedRow != -1) {
                String selectedId = (String) tableModel.getValueAt(selectedRow, 0);
                Book selectedBook = bookDAO.getBookById(selectedId);
                if (selectedBook != null) {
                    titleField.setText(selectedBook.getTitle());
                    authorField.setText(selectedBook.getAuthor());
                    isbnField.setText(selectedBook.getIsbn());
                    categoryField.setText(selectedBook.getCategory());
                    quantityField.setText("1"); // Default quantity
                    browseDialog.dispose();
                }
            } else {
                JOptionPane.showMessageDialog(browseDialog,
                        "Please select a book first",
                        "No Selection",
                        JOptionPane.WARNING_MESSAGE);
            }
        });

        ModernButton closeButton = new ModernButton("Close", DarkTheme.ERROR);
        closeButton.setPreferredSize(new Dimension(150, 40));
        closeButton.addActionListener(e -> browseDialog.dispose());

        buttonPanel.add(selectButton);
        buttonPanel.add(closeButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(searchPanel, BorderLayout.CENTER);
        mainPanel.add(tableScroll, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        browseDialog.add(mainPanel);
        browseDialog.setVisible(true);
    }

    private void addBook() {
        String id = idField.getText().trim();
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String isbn = isbnField.getText().trim();
        String category = categoryField.getText().trim();
        String quantityStr = quantityField.getText().trim();

        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter book title",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            titleField.requestFocus();
            return;
        }

        if (author.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter author name",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            authorField.requestFocus();
            return;
        }

        if (isbn.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter ISBN",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            isbnField.requestFocus();
            return;
        }

        if (category.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter category",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            categoryField.requestFocus();
            return;
        }

        if (quantityStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter quantity",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            quantityField.requestFocus();
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityStr);
            if (quantity <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Quantity must be greater than 0",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            Book book = new Book(id, title, author, isbn, category, quantity);

            if (bookDAO.addBook(book)) {
                JOptionPane.showMessageDialog(this,
                        "<html><div style='text-align: center;'>"
                                + "<h3>Success!</h3>"
                                + "<p>Book added successfully</p>"
                                + "<p><b>ID:</b> " + id + "</p>"
                                + "</div></html>",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Book ID already exists",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid number for quantity",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}

class ModernBooksViewDialog extends JDialog {
    private JTable booksTable;
    private DefaultTableModel tableModel;
    private BookDAO bookDAO;
    private boolean isAdmin;

    public ModernBooksViewDialog(JFrame parent, boolean isAdmin) {
        super(parent, "Books Management", true);
        this.isAdmin = isAdmin;
        this.bookDAO = new BookDAO();
        initializeUI();
        loadBooks();
    }

    private void initializeUI() {
        setSize(1100, 600);
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(DarkTheme.BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DarkTheme.SURFACE_LIGHT);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Books Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        JLabel countLabel = new JLabel(bookDAO.getAllBooks().size() + " books total");
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        countLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(countLabel, BorderLayout.EAST);

        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBorder(new EmptyBorder(20, 30, 20, 30));
        toolbar.setBackground(DarkTheme.BACKGROUND);

        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setPreferredSize(new Dimension(300, 40));

        ModernTextField searchField = new ModernTextField(20);
        searchField.setPreferredSize(new Dimension(200, 40));

        ModernButton searchButton = new ModernButton("Search", DarkTheme.PRIMARY);
        searchButton.setPreferredSize(new Dimension(100, 40));
        searchButton.addActionListener(e -> searchBooks(searchField.getText()));

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        if (isAdmin) {
            ModernButton editButton = new ModernButton("Edit Book", DarkTheme.WARNING);
            editButton.setPreferredSize(new Dimension(120, 40));
            editButton.addActionListener(e -> editSelectedBook());

            ModernButton deleteButton = new ModernButton("Delete", DarkTheme.ERROR);
            deleteButton.setPreferredSize(new Dimension(120, 40));
            deleteButton.addActionListener(e -> deleteSelectedBook());

            buttonPanel.add(editButton);
            buttonPanel.add(deleteButton);
        }

        ModernButton refreshButton = new ModernButton("Refresh", DarkTheme.PRIMARY);
        refreshButton.setPreferredSize(new Dimension(120, 40));
        refreshButton.addActionListener(e -> loadBooks());

        ModernButton closeButton = new ModernButton("Close", new Color(149, 165, 166));
        closeButton.setPreferredSize(new Dimension(120, 40));
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        toolbar.add(searchPanel, BorderLayout.WEST);
        toolbar.add(buttonPanel, BorderLayout.EAST);

        // Table with Scroll
        String[] columns = {"ID", "Title", "Author", "ISBN", "Category", "Available", "Total", "Added Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        booksTable = new ModernTable(tableModel);

        // Custom renderer for availability
        booksTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value instanceof Integer) {
                    int available = (int) value;
                    setHorizontalAlignment(SwingConstants.CENTER);
                    if (available == 0) {
                        setForeground(DarkTheme.ERROR);
                    } else if (available < 5) {
                        setForeground(DarkTheme.WARNING);
                    } else {
                        setForeground(DarkTheme.SUCCESS);
                    }
                    setBackground(row % 2 == 0 ? DarkTheme.SURFACE : DarkTheme.SURFACE_LIGHT);
                    setForeground(DarkTheme.TEXT_PRIMARY);
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(booksTable);
        scrollPane.setBorder(new EmptyBorder(0, 30, 30, 30));
        scrollPane.getViewport().setBackground(DarkTheme.BACKGROUND);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(toolbar, BorderLayout.CENTER);
        mainPanel.add(scrollPane, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadBooks() {
        tableModel.setRowCount(0);
        for (Book book : bookDAO.getAllBooks()) {
            Object[] row = {
                    book.getId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getIsbn(),
                    book.getCategory(),
                    book.getAvailable(),
                    book.getQuantity(),
                    book.getAddedDate()
            };
            tableModel.addRow(row);
        }
    }

    private void searchBooks(String query) {
        if (query.trim().isEmpty()) {
            loadBooks();
            return;
        }

        tableModel.setRowCount(0);
        for (Book book : bookDAO.searchBooks(query)) {
            Object[] row = {
                    book.getId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getIsbn(),
                    book.getCategory(),
                    book.getAvailable(),
                    book.getQuantity(),
                    book.getAddedDate()
            };
            tableModel.addRow(row);
        }
    }

    private void editSelectedBook() {
        int selectedRow = booksTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a book to edit",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String bookId = (String) tableModel.getValueAt(selectedRow, 0);
        Book book = bookDAO.getBookById(bookId);

        if (book != null) {
            new ModernEditBookDialog((JFrame) getParent(), book).setVisible(true);
            loadBooks(); // Refresh table after editing
        }
    }

    private void deleteSelectedBook() {
        int selectedRow = booksTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a book to delete",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String bookId = (String) tableModel.getValueAt(selectedRow, 0);
        String bookTitle = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "<html><div style='text-align: center;'>"
                        + "<h3>Confirm Delete</h3>"
                        + "<p>Are you sure you want to delete:</p>"
                        + "<p><b>" + bookTitle + "</b> (" + bookId + ")?</p>"
                        + "</div></html>",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (bookDAO.deleteBook(bookId)) {
                JOptionPane.showMessageDialog(this,
                        "Book deleted successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                loadBooks();
            }
        }
    }
}

class ModernMembersViewDialog extends JDialog {
    private JTable membersTable;
    private DefaultTableModel tableModel;
    private UserDAO userDAO;

    public ModernMembersViewDialog(JFrame parent) {
        super(parent, "Members Management", true);
        userDAO = new UserDAO();
        initializeUI();
        loadMembers();
    }

    private void initializeUI() {
        setSize(900, 500);
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(DarkTheme.BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DarkTheme.SURFACE_LIGHT);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Members Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        JLabel countLabel = new JLabel(userDAO.getMembers().size() + " members");
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        countLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(countLabel, BorderLayout.EAST);

        // Table with Scroll
        String[] columns = {"ID", "Name", "Email", "Phone", "Address"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        membersTable = new ModernTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(membersTable);
        scrollPane.setBorder(new EmptyBorder(0, 30, 30, 30));
        scrollPane.getViewport().setBackground(DarkTheme.BACKGROUND);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        buttonPanel.setBackground(DarkTheme.BACKGROUND);

        ModernButton deleteButton = new ModernButton("Delete Member", DarkTheme.ERROR);
        deleteButton.setPreferredSize(new Dimension(150, 40));
        deleteButton.addActionListener(e -> deleteSelectedMember());

        ModernButton refreshButton = new ModernButton("Refresh", DarkTheme.PRIMARY);
        refreshButton.setPreferredSize(new Dimension(150, 40));
        refreshButton.addActionListener(e -> loadMembers());

        ModernButton closeButton = new ModernButton("Close", new Color(149, 165, 166));
        closeButton.setPreferredSize(new Dimension(150, 40));
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadMembers() {
        tableModel.setRowCount(0);
        for (User user : userDAO.getMembers()) {
            Object[] row = {
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getPhone(),
                    user.getAddress()
            };
            tableModel.addRow(row);
        }
    }

    private void deleteSelectedMember() {
        int selectedRow = membersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a member to delete",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String memberId = (String) tableModel.getValueAt(selectedRow, 0);
        String memberName = (String) tableModel.getValueAt(selectedRow, 1);

        // Prevent deletion of default admin
        if (memberId.equals("ADM001")) {
            JOptionPane.showMessageDialog(this,
                    "Cannot delete the default administrator account",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "<html><div style='text-align: center;'>"
                        + "<h3>Confirm Delete</h3>"
                        + "<p>Are you sure you want to delete member:</p>"
                        + "<p><b>" + memberName + "</b> (" + memberId + ")?</p>"
                        + "</div></html>",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (userDAO.deleteUser(memberId)) {
                JOptionPane.showMessageDialog(this,
                        "Member deleted successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                loadMembers();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to delete member",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

class ModernProfileDialog extends JDialog {
    private User currentUser;
    private UserDAO userDAO;
    private JTextField nameField, emailField, phoneField, addressField;
    private JPasswordField passwordField, confirmPasswordField;

    public ModernProfileDialog(JFrame parent, User user) {
        super(parent, "My Profile", true);
        this.currentUser = user;
        this.userDAO = new UserDAO();
        initializeUI();
        loadUserData();
    }

    private void initializeUI() {
        setSize(500, 600);
        setLocationRelativeTo(getParent());
        setResizable(false);
        getContentPane().setBackground(DarkTheme.BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DarkTheme.SURFACE_LIGHT);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("My Profile");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        JLabel subTitleLabel = new JLabel("Update your information");
        subTitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subTitleLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subTitleLabel, BorderLayout.SOUTH);

        // Form Panel with Scroll Pane
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(DarkTheme.BACKGROUND);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 5, 10, 5);

        // User ID (read-only)
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel idLabel = new JLabel("User ID");
        idLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        idLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(idLabel, gbc);

        gbc.gridy = 1;
        JTextField idField = new ModernTextField(20);
        idField.setText(currentUser.getId());
        idField.setEditable(false);
        idField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(idField, gbc);

        // Name
        gbc.gridy = 2;
        JLabel nameLabel = new JLabel("Name *");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nameLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(nameLabel, gbc);

        gbc.gridy = 3;
        nameField = new ModernTextField(20);
        nameField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(nameField, gbc);

        // Email
        gbc.gridy = 4;
        JLabel emailLabel = new JLabel("Email *");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        emailLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(emailLabel, gbc);

        gbc.gridy = 5;
        emailField = new ModernTextField(20);
        emailField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(emailField, gbc);

        // Phone
        gbc.gridy = 6;
        JLabel phoneLabel = new JLabel("Phone *");
        phoneLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        phoneLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(phoneLabel, gbc);

        gbc.gridy = 7;
        phoneField = new ModernTextField(20);
        phoneField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(phoneField, gbc);

        // Address
        gbc.gridy = 8;
        JLabel addressLabel = new JLabel("Address *");
        addressLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        addressLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(addressLabel, gbc);

        gbc.gridy = 9;
        addressField = new ModernTextField(20);
        addressField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(addressField, gbc);

        // Password (optional)
        gbc.gridy = 10;
        JLabel passwordLabel = new JLabel("New Password (optional)");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        passwordLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(passwordLabel, gbc);

        gbc.gridy = 11;
        passwordField = new ModernPasswordField(20);
        passwordField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(passwordField, gbc);

        // Confirm Password
        gbc.gridy = 12;
        JLabel confirmLabel = new JLabel("Confirm Password");
        confirmLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        confirmLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(confirmLabel, gbc);

        gbc.gridy = 13;
        confirmPasswordField = new ModernPasswordField(20);
        confirmPasswordField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(confirmPasswordField, gbc);

        // Create scroll pane for form
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(new EmptyBorder(30, 40, 30, 40));
        scrollPane.getViewport().setBackground(DarkTheme.BACKGROUND);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBorder(new EmptyBorder(20, 0, 20, 0));
        buttonPanel.setBackground(DarkTheme.BACKGROUND);

        ModernButton updateButton = new ModernButton("Update Profile", DarkTheme.SUCCESS);
        updateButton.setPreferredSize(new Dimension(150, 45));
        updateButton.addActionListener(e -> updateProfile());

        ModernButton cancelButton = new ModernButton("Cancel", DarkTheme.ERROR);
        cancelButton.setPreferredSize(new Dimension(150, 45));
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(updateButton);
        buttonPanel.add(cancelButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadUserData() {
        nameField.setText(currentUser.getName());
        emailField.setText(currentUser.getEmail());
        phoneField.setText(currentUser.getPhone());
        addressField.setText(currentUser.getAddress());
    }

    private void updateProfile() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill all required fields (*)",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check if email is being changed to an existing email
        if (!email.equals(currentUser.getEmail()) && userDAO.getUserByEmail(email) != null) {
            JOptionPane.showMessageDialog(this,
                    "Email already exists",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Update user object
        currentUser.setName(name);
        currentUser.setEmail(email);
        currentUser.setPhone(phone);
        currentUser.setAddress(address);

        // Update password if provided
        if (!password.isEmpty()) {
            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(this,
                        "Passwords do not match",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            currentUser.setPassword(password);
        }

        // Save changes
        if (userDAO.updateUser(currentUser)) {
            JOptionPane.showMessageDialog(this,
                    "<html><div style='text-align: center;'>"
                            + "<h3>Success!</h3>"
                            + "<p>Profile updated successfully!</p>"
                            + "</div></html>",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Failed to update profile",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}

class ModernBrowseBooksDialog extends JDialog {
    private User currentUser;
    private BookDAO bookDAO;
    private JTable booksTable;
    private DefaultTableModel tableModel;

    public ModernBrowseBooksDialog(JFrame parent, User user) {
        super(parent, "Browse Books", true);
        this.currentUser = user;
        this.bookDAO = new BookDAO();
        initializeUI();
        loadBooks();
    }

    private void initializeUI() {
        setSize(900, 500);
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(DarkTheme.BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DarkTheme.SURFACE_LIGHT);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Browse Available Books");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        JLabel countLabel = new JLabel(bookDAO.getAvailableBooks().size() + " books available");
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        countLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(countLabel, BorderLayout.EAST);

        // Table with Scroll
        String[] columns = {"ID", "Title", "Author", "Category", "Available"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        booksTable = new ModernTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(booksTable);
        scrollPane.setBorder(new EmptyBorder(0, 30, 30, 30));
        scrollPane.getViewport().setBackground(DarkTheme.BACKGROUND);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        buttonPanel.setBackground(DarkTheme.BACKGROUND);

        ModernButton borrowButton = new ModernButton("Borrow Book", DarkTheme.SUCCESS);
        borrowButton.setPreferredSize(new Dimension(150, 40));
        borrowButton.addActionListener(e -> borrowSelectedBook());

        ModernButton refreshButton = new ModernButton("Refresh", DarkTheme.PRIMARY);
        refreshButton.setPreferredSize(new Dimension(150, 40));
        refreshButton.addActionListener(e -> loadBooks());

        ModernButton closeButton = new ModernButton("Close", new Color(149, 165, 166));
        closeButton.setPreferredSize(new Dimension(150, 40));
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(borrowButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadBooks() {
        tableModel.setRowCount(0);
        for (Book book : bookDAO.getAvailableBooks()) {
            Object[] row = {
                    book.getId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getCategory(),
                    book.getAvailable()
            };
            tableModel.addRow(row);
        }
    }

    private void borrowSelectedBook() {
        int selectedRow = booksTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a book to borrow",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String bookId = (String) tableModel.getValueAt(selectedRow, 0);
        Book book = bookDAO.getBookById(bookId);

        if (book != null && book.isAvailable()) {
            // Generate transaction ID
            String transId = "T" + String.format("%06d", new Random().nextInt(999999));

            // Create transaction (14 days due date)
            Transaction transaction = new Transaction(transId, bookId, currentUser.getId(),
                    LocalDate.now().plusDays(14));

            // Update book availability
            book.borrowBook();
            bookDAO.updateBook(book);

            // Save transaction
            TransactionDAO transDAO = new TransactionDAO();
            transDAO.addTransaction(transaction);

            JOptionPane.showMessageDialog(this,
                    "<html><div style='text-align: center;'>"
                            + "<h3>Success!</h3>"
                            + "<p>Book borrowed successfully!</p>"
                            + "<p><b>Transaction ID:</b> " + transId + "</p>"
                            + "<p><b>Due Date:</b> " + transaction.getDueDate() + "</p>"
                            + "</div></html>",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            loadBooks();
        }
    }
}

class ModernMyBooksDialog extends JDialog {
    private User currentUser;
    private JTable booksTable;
    private DefaultTableModel tableModel;
    private TransactionDAO transactionDAO;
    private BookDAO bookDAO;

    public ModernMyBooksDialog(JFrame parent, User user) {
        super(parent, "My Borrowed Books", true);
        this.currentUser = user;
        this.transactionDAO = new TransactionDAO();
        this.bookDAO = new BookDAO();
        initializeUI();
        loadMyBooks();
    }

    private void initializeUI() {
        setSize(900, 500);
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(DarkTheme.BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DarkTheme.SURFACE_LIGHT);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("My Borrowed Books");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        long borrowedCount = transactionDAO.getUserTransactions(currentUser.getId()).stream()
                .filter(t -> "borrowed".equals(t.getStatus()))
                .count();
        JLabel countLabel = new JLabel(borrowedCount + " books borrowed");
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        countLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(countLabel, BorderLayout.EAST);

        // Table with Scroll
        String[] columns = {"Transaction ID", "Book ID", "Title", "Author", "Borrow Date", "Due Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        booksTable = new ModernTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(booksTable);
        scrollPane.setBorder(new EmptyBorder(0, 30, 30, 30));
        scrollPane.getViewport().setBackground(DarkTheme.BACKGROUND);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        buttonPanel.setBackground(DarkTheme.BACKGROUND);

        ModernButton returnButton = new ModernButton("Return Book", DarkTheme.SUCCESS);
        returnButton.setPreferredSize(new Dimension(150, 40));
        returnButton.addActionListener(e -> returnSelectedBook());

        ModernButton refreshButton = new ModernButton("Refresh", DarkTheme.PRIMARY);
        refreshButton.setPreferredSize(new Dimension(150, 40));
        refreshButton.addActionListener(e -> loadMyBooks());

        ModernButton closeButton = new ModernButton("Close", new Color(149, 165, 166));
        closeButton.setPreferredSize(new Dimension(150, 40));
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(returnButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadMyBooks() {
        tableModel.setRowCount(0);
        List<Transaction> userTransactions = transactionDAO.getUserTransactions(currentUser.getId());

        for (Transaction transaction : userTransactions) {
            if ("borrowed".equals(transaction.getStatus()) || "overdue".equals(transaction.getStatus())) {
                Book book = bookDAO.getBookById(transaction.getBookId());
                if (book != null) {
                    Object[] row = {
                            transaction.getId(),
                            book.getId(),
                            book.getTitle(),
                            book.getAuthor(),
                            transaction.getBorrowDate(),
                            transaction.getDueDate(),
                            transaction.getStatus()
                    };
                    tableModel.addRow(row);
                }
            }
        }
    }

    private void returnSelectedBook() {
        int selectedRow = booksTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a book to return",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String transactionId = (String) tableModel.getValueAt(selectedRow, 0);

        if (transactionDAO.returnBook(transactionId)) {
            // Update book availability
            String bookId = (String) tableModel.getValueAt(selectedRow, 1);
            Book book = bookDAO.getBookById(bookId);
            if (book != null) {
                book.returnBook();
                bookDAO.updateBook(book);
            }

            JOptionPane.showMessageDialog(this,
                    "Book returned successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            loadMyBooks();
        }
    }
}

class ModernTransactionsViewDialog extends JDialog {
    private JTable transactionsTable;
    private DefaultTableModel tableModel;
    private TransactionDAO transactionDAO;
    private BookDAO bookDAO;
    private UserDAO userDAO;

    public ModernTransactionsViewDialog(JFrame parent) {
        super(parent, "All Transactions", true);
        this.transactionDAO = new TransactionDAO();
        this.bookDAO = new BookDAO();
        this.userDAO = new UserDAO();
        initializeUI();
        loadTransactions();
    }

    private void initializeUI() {
        setSize(1200, 500);
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(DarkTheme.BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DarkTheme.SURFACE_LIGHT);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("All Transactions");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        JLabel countLabel = new JLabel(transactionDAO.getAllTransactions().size() + " transactions");
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        countLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(countLabel, BorderLayout.EAST);

        // Table with Scroll
        String[] columns = {"ID", "Book ID", "Book Title", "User ID", "User Name", "Borrow Date", "Due Date", "Return Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        transactionsTable = new ModernTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(transactionsTable);
        scrollPane.setBorder(new EmptyBorder(0, 30, 30, 30));
        scrollPane.getViewport().setBackground(DarkTheme.BACKGROUND);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        buttonPanel.setBackground(DarkTheme.BACKGROUND);

        ModernButton refreshButton = new ModernButton("Refresh", DarkTheme.PRIMARY);
        refreshButton.setPreferredSize(new Dimension(150, 40));
        refreshButton.addActionListener(e -> loadTransactions());

        ModernButton closeButton = new ModernButton("Close", new Color(149, 165, 166));
        closeButton.setPreferredSize(new Dimension(150, 40));
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadTransactions() {
        tableModel.setRowCount(0);
        for (Transaction transaction : transactionDAO.getAllTransactions()) {
            Book book = bookDAO.getBookById(transaction.getBookId());
            User user = userDAO.getUserById(transaction.getUserId());

            String bookTitle = book != null ? book.getTitle() : "Unknown Book";
            String userName = user != null ? user.getName() : "Unknown User";

            Object[] row = {
                    transaction.getId(),
                    transaction.getBookId(),
                    bookTitle,
                    transaction.getUserId(),
                    userName,
                    transaction.getBorrowDate(),
                    transaction.getDueDate(),
                    transaction.getReturnDate(),
                    transaction.getStatus()
            };
            tableModel.addRow(row);
        }
    }
}

class ModernOverdueReportDialog extends JDialog {
    private JTable overdueTable;
    private DefaultTableModel tableModel;
    private TransactionDAO transactionDAO;
    private BookDAO bookDAO;
    private UserDAO userDAO;

    public ModernOverdueReportDialog(JFrame parent) {
        super(parent, "Overdue Books Report", true);
        this.transactionDAO = new TransactionDAO();
        this.bookDAO = new BookDAO();
        this.userDAO = new UserDAO();
        initializeUI();
        loadOverdueBooks();
    }

    private void initializeUI() {
        setSize(1100, 400);
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(DarkTheme.BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DarkTheme.ERROR);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Overdue Books Report");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        JLabel countLabel = new JLabel(transactionDAO.getOverdueTransactions().size() + " overdue books");
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        countLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(countLabel, BorderLayout.EAST);

        // Table with Scroll
        String[] columns = {"Transaction ID", "Book ID", "Book Title", "User ID", "User Name", "Borrow Date", "Due Date", "Days Overdue"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        overdueTable = new ModernTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(overdueTable);
        scrollPane.setBorder(new EmptyBorder(0, 30, 30, 30));
        scrollPane.getViewport().setBackground(DarkTheme.BACKGROUND);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        buttonPanel.setBackground(DarkTheme.BACKGROUND);

        ModernButton refreshButton = new ModernButton("Refresh", DarkTheme.PRIMARY);
        refreshButton.setPreferredSize(new Dimension(150, 40));
        refreshButton.addActionListener(e -> loadOverdueBooks());

        ModernButton closeButton = new ModernButton("Close", new Color(149, 165, 166));
        closeButton.setPreferredSize(new Dimension(150, 40));
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadOverdueBooks() {
        tableModel.setRowCount(0);
        for (Transaction transaction : transactionDAO.getOverdueTransactions()) {
            long daysOverdue = java.time.temporal.ChronoUnit.DAYS.between(
                    transaction.getDueDate(), LocalDate.now());

            Book book = bookDAO.getBookById(transaction.getBookId());
            User user = userDAO.getUserById(transaction.getUserId());

            String bookTitle = book != null ? book.getTitle() : "Unknown Book";
            String userName = user != null ? user.getName() : "Unknown User";

            Object[] row = {
                    transaction.getId(),
                    transaction.getBookId(),
                    bookTitle,
                    transaction.getUserId(),
                    userName,
                    transaction.getBorrowDate(),
                    transaction.getDueDate(),
                    daysOverdue
            };
            tableModel.addRow(row);
        }
    }
}

class ModernBookHistoryDialog extends JDialog {
    private User currentUser;
    private JTable historyTable;
    private DefaultTableModel tableModel;
    private TransactionDAO transactionDAO;
    private BookDAO bookDAO;

    public ModernBookHistoryDialog(JFrame parent, User user) {
        super(parent, "My Book History", true);
        this.currentUser = user;
        this.transactionDAO = new TransactionDAO();
        this.bookDAO = new BookDAO();
        initializeUI();
        loadHistory();
    }

    private void initializeUI() {
        setSize(1000, 500);
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(DarkTheme.BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DarkTheme.SURFACE_LIGHT);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("My Book History");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        JLabel countLabel = new JLabel(transactionDAO.getUserTransactions(currentUser.getId()).size() + " total transactions");
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        countLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(countLabel, BorderLayout.EAST);

        // Table with Scroll
        String[] columns = {"Transaction ID", "Book ID", "Title", "Author", "Borrow Date", "Due Date", "Return Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new ModernTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setBorder(new EmptyBorder(0, 30, 30, 30));
        scrollPane.getViewport().setBackground(DarkTheme.BACKGROUND);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        buttonPanel.setBackground(DarkTheme.BACKGROUND);

        ModernButton refreshButton = new ModernButton("Refresh", DarkTheme.PRIMARY);
        refreshButton.setPreferredSize(new Dimension(150, 40));
        refreshButton.addActionListener(e -> loadHistory());

        ModernButton closeButton = new ModernButton("Close", new Color(149, 165, 166));
        closeButton.setPreferredSize(new Dimension(150, 40));
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadHistory() {
        tableModel.setRowCount(0);
        List<Transaction> userTransactions = transactionDAO.getUserTransactions(currentUser.getId());

        for (Transaction transaction : userTransactions) {
            Book book = bookDAO.getBookById(transaction.getBookId());
            if (book != null) {
                Object[] row = {
                        transaction.getId(),
                        book.getId(),
                        book.getTitle(),
                        book.getAuthor(),
                        transaction.getBorrowDate(),
                        transaction.getDueDate(),
                        transaction.getReturnDate(),
                        transaction.getStatus()
                };
                tableModel.addRow(row);
            }
        }
    }
}

// ==================== MODERN EDIT BOOK DIALOG ====================

class ModernEditBookDialog extends JDialog {
    private Book book;
    private BookDAO bookDAO;
    private JTextField titleField, authorField, isbnField, categoryField, quantityField;

    public ModernEditBookDialog(JFrame parent, Book book) {
        super(parent, "Edit Book", true);
        this.book = book;
        this.bookDAO = new BookDAO();
        initializeUI();
        loadBookData();
    }

    private void initializeUI() {
        setSize(500, 550);
        setLocationRelativeTo(getParent());
        setResizable(false);
        getContentPane().setBackground(DarkTheme.BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DarkTheme.SURFACE_LIGHT);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Edit Book");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        JLabel subTitleLabel = new JLabel("Update book information");
        subTitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subTitleLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subTitleLabel, BorderLayout.SOUTH);

        // Form Panel with Scroll Pane
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(DarkTheme.BACKGROUND);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 5, 10, 5);

        // Book ID (read-only)
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel idLabel = new JLabel("Book ID");
        idLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        idLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(idLabel, gbc);

        gbc.gridy = 1;
        JTextField idField = new ModernTextField(20);
        idField.setText(book.getId());
        idField.setEditable(false);
        idField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(idField, gbc);

        // Title
        gbc.gridy = 2;
        JLabel titleLabel2 = new JLabel("Title *");
        titleLabel2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLabel2.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(titleLabel2, gbc);

        gbc.gridy = 3;
        titleField = new ModernTextField(20);
        titleField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(titleField, gbc);

        // Author
        gbc.gridy = 4;
        JLabel authorLabel = new JLabel("Author *");
        authorLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        authorLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(authorLabel, gbc);

        gbc.gridy = 5;
        authorField = new ModernTextField(20);
        authorField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(authorField, gbc);

        // ISBN
        gbc.gridy = 6;
        JLabel isbnLabel = new JLabel("ISBN *");
        isbnLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        isbnLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(isbnLabel, gbc);

        gbc.gridy = 7;
        isbnField = new ModernTextField(20);
        isbnField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(isbnField, gbc);

        // Category
        gbc.gridy = 8;
        JLabel categoryLabel = new JLabel("Category *");
        categoryLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        categoryLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(categoryLabel, gbc);

        gbc.gridy = 9;
        categoryField = new ModernTextField(20);
        categoryField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(categoryField, gbc);

        // Total Quantity
        gbc.gridy = 10;
        JLabel quantityLabel = new JLabel("Total Quantity *");
        quantityLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        quantityLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(quantityLabel, gbc);

        gbc.gridy = 11;
        quantityField = new ModernTextField(20);
        quantityField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(quantityField, gbc);

        // Current Available (read-only)
        gbc.gridy = 12;
        JLabel availableLabel = new JLabel("Currently Available");
        availableLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        availableLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(availableLabel, gbc);

        gbc.gridy = 13;
        JTextField availableField = new ModernTextField(20);
        availableField.setText(String.valueOf(book.getAvailable()));
        availableField.setEditable(false);
        availableField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(availableField, gbc);

        // Create scroll pane for form
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(new EmptyBorder(30, 40, 30, 40));
        scrollPane.getViewport().setBackground(DarkTheme.BACKGROUND);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBorder(new EmptyBorder(20, 0, 20, 0));
        buttonPanel.setBackground(DarkTheme.BACKGROUND);

        ModernButton updateButton = new ModernButton("Update Book", DarkTheme.SUCCESS);
        updateButton.setPreferredSize(new Dimension(150, 45));
        updateButton.addActionListener(e -> updateBook());

        ModernButton cancelButton = new ModernButton("Cancel", DarkTheme.ERROR);
        cancelButton.setPreferredSize(new Dimension(150, 45));
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(updateButton);
        buttonPanel.add(cancelButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadBookData() {
        titleField.setText(book.getTitle());
        authorField.setText(book.getAuthor());
        isbnField.setText(book.getIsbn());
        categoryField.setText(book.getCategory());
        quantityField.setText(String.valueOf(book.getQuantity()));
    }

    private void updateBook() {
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String isbn = isbnField.getText().trim();
        String category = categoryField.getText().trim();
        String quantityStr = quantityField.getText().trim();

        if (title.isEmpty() || author.isEmpty() || isbn.isEmpty() ||
                category.isEmpty() || quantityStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill all required fields (*)",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int newQuantity = Integer.parseInt(quantityStr);
            if (newQuantity < book.getAvailable()) {
                JOptionPane.showMessageDialog(this,
                        "New quantity cannot be less than currently available books (" + book.getAvailable() + ")",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (newQuantity <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Quantity must be greater than 0",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Update book object
            book.setTitle(title);
            book.setAuthor(author);
            book.setIsbn(isbn);
            book.setCategory(category);
            book.setQuantity(newQuantity);

            if (bookDAO.updateBook(book)) {
                JOptionPane.showMessageDialog(this,
                        "<html><div style='text-align: center;'>"
                                + "<h3>Success!</h3>"
                                + "<p>Book updated successfully!</p>"
                                + "</div></html>",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to update book",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid number for quantity",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}

// ==================== MODERN ISSUE BOOK DIALOG ====================

class ModernIssueBookDialog extends JDialog {
    private BookDAO bookDAO;
    private UserDAO userDAO;
    private TransactionDAO transactionDAO;
    private JComboBox<String> memberComboBox;
    private JComboBox<String> bookComboBox;
    private JTextField dueDateField;

    public ModernIssueBookDialog(JFrame parent) {
        super(parent, "Issue Book to Member", true);
        this.bookDAO = new BookDAO();
        this.userDAO = new UserDAO();
        this.transactionDAO = new TransactionDAO();
        initializeUI();
        loadData();
    }

    private void initializeUI() {
        setSize(500, 450);
        setLocationRelativeTo(getParent());
        setResizable(false);
        getContentPane().setBackground(DarkTheme.BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DarkTheme.SURFACE_LIGHT);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Issue Book to Member");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        JLabel subTitleLabel = new JLabel("Select member and book to issue");
        subTitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subTitleLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subTitleLabel, BorderLayout.SOUTH);

        // Form Panel with Scroll Pane
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(DarkTheme.BACKGROUND);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 5, 10, 5);

        // Member Selection
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel memberLabel = new JLabel("Select Member *");
        memberLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        memberLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(memberLabel, gbc);

        gbc.gridy = 1;
        memberComboBox = new JComboBox<>();
        memberComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        memberComboBox.setBackground(DarkTheme.SURFACE_LIGHT);
        memberComboBox.setForeground(DarkTheme.TEXT_PRIMARY);
        memberComboBox.setBorder(new EmptyBorder(5, 10, 5, 10));
        memberComboBox.setPreferredSize(new Dimension(300, 45));
        formPanel.add(memberComboBox, gbc);

        // Book Selection
        gbc.gridy = 2;
        JLabel bookLabel = new JLabel("Select Book *");
        bookLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        bookLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(bookLabel, gbc);

        gbc.gridy = 3;
        bookComboBox = new JComboBox<>();
        bookComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        bookComboBox.setBackground(DarkTheme.SURFACE_LIGHT);
        bookComboBox.setForeground(DarkTheme.TEXT_PRIMARY);
        bookComboBox.setBorder(new EmptyBorder(5, 10, 5, 10));
        bookComboBox.setPreferredSize(new Dimension(300, 45));
        formPanel.add(bookComboBox, gbc);

        // Due Date
        gbc.gridy = 4;
        JLabel dueDateLabel = new JLabel("Due Date *");
        dueDateLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        dueDateLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(dueDateLabel, gbc);

        gbc.gridy = 5;
        dueDateField = new ModernTextField(20);
        dueDateField.setText(LocalDate.now().plusDays(14).toString());
        dueDateField.setEditable(false);
        dueDateField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(dueDateField, gbc);

        // Available books info
        gbc.gridy = 6;
        JLabel infoLabel = new JLabel("Note: Only available books are shown");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        infoLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(infoLabel, gbc);

        // Create scroll pane for form
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(new EmptyBorder(30, 40, 30, 40));
        scrollPane.getViewport().setBackground(DarkTheme.BACKGROUND);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBorder(new EmptyBorder(20, 0, 20, 0));
        buttonPanel.setBackground(DarkTheme.BACKGROUND);

        ModernButton issueButton = new ModernButton("Issue Book", DarkTheme.SUCCESS);
        issueButton.setPreferredSize(new Dimension(150, 45));
        issueButton.addActionListener(e -> issueBook());

        ModernButton cancelButton = new ModernButton("Cancel", DarkTheme.ERROR);
        cancelButton.setPreferredSize(new Dimension(150, 45));
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(issueButton);
        buttonPanel.add(cancelButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadData() {
        // Load members
        memberComboBox.removeAllItems();
        for (User member : userDAO.getMembers()) {
            memberComboBox.addItem(member.getId() + " - " + member.getName());
        }

        // Load available books
        bookComboBox.removeAllItems();
        for (Book book : bookDAO.getAvailableBooks()) {
            bookComboBox.addItem(book.getId() + " - " + book.getTitle() + " (" + book.getAvailable() + " available)");
        }
    }

    private void issueBook() {
        if (memberComboBox.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a member",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (bookComboBox.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a book",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String memberSelection = (String) memberComboBox.getSelectedItem();
        String bookSelection = (String) bookComboBox.getSelectedItem();

        if (memberSelection == null || bookSelection == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select both member and book",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Extract IDs from selection
        String memberId = memberSelection.split(" - ")[0];
        String bookId = bookSelection.split(" - ")[0];

        Book book = bookDAO.getBookById(bookId);
        if (book == null || !book.isAvailable()) {
            JOptionPane.showMessageDialog(this,
                    "Selected book is no longer available",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            loadData(); // Refresh data
            return;
        }

        // Generate transaction ID
        String transId = "T" + String.format("%06d", new Random().nextInt(999999));

        // Create transaction
        Transaction transaction = new Transaction(transId, bookId, memberId,
                LocalDate.now().plusDays(14));

        // Update book availability
        book.borrowBook();
        bookDAO.updateBook(book);

        // Save transaction
        transactionDAO.addTransaction(transaction);

        JOptionPane.showMessageDialog(this,
                "<html><div style='text-align: center;'>"
                        + "<h3>Success!</h3>"
                        + "<p>Book issued successfully!</p>"
                        + "<p><b>Transaction ID:</b> " + transId + "</p>"
                        + "<p><b>Due Date:</b> " + transaction.getDueDate() + "</p>"
                        + "</div></html>",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}

// ==================== MODERN ADD MEMBER DIALOG ====================

class ModernAddMemberDialog extends JDialog {
    private JTextField nameField, emailField, phoneField, addressField;
    private JPasswordField passwordField;
    private UserDAO userDAO;

    public ModernAddMemberDialog(JFrame parent) {
        super(parent, "Add New Member", true);
        userDAO = new UserDAO();
        initializeUI();
    }

    private void initializeUI() {
        setSize(500, 550);
        setLocationRelativeTo(getParent());
        setResizable(false);
        getContentPane().setBackground(DarkTheme.BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DarkTheme.SURFACE_LIGHT);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Add New Member");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);

        JLabel subTitleLabel = new JLabel("Register a new library member");
        subTitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subTitleLabel.setForeground(DarkTheme.TEXT_SECONDARY);

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subTitleLabel, BorderLayout.SOUTH);

        // Form Panel with Scroll Pane
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(DarkTheme.BACKGROUND);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 5, 10, 5);

        // Name
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel nameLabel = new JLabel("Full Name *");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nameLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(nameLabel, gbc);

        gbc.gridy = 1;
        nameField = new ModernTextField(20);
        nameField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(nameField, gbc);

        // Email
        gbc.gridy = 2;
        JLabel emailLabel = new JLabel("Email Address *");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        emailLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(emailLabel, gbc);

        gbc.gridy = 3;
        emailField = new ModernTextField(20);
        emailField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(emailField, gbc);

        // Phone
        gbc.gridy = 4;
        JLabel phoneLabel = new JLabel("Phone Number *");
        phoneLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        phoneLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(phoneLabel, gbc);

        gbc.gridy = 5;
        phoneField = new ModernTextField(20);
        phoneField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(phoneField, gbc);

        // Address
        gbc.gridy = 6;
        JLabel addressLabel = new JLabel("Address *");
        addressLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        addressLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(addressLabel, gbc);

        gbc.gridy = 7;
        addressField = new ModernTextField(20);
        addressField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(addressField, gbc);

        // Password
        gbc.gridy = 8;
        JLabel passwordLabel = new JLabel("Password *");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        passwordLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        formPanel.add(passwordLabel, gbc);

        gbc.gridy = 9;
        passwordField = new ModernPasswordField(20);
        passwordField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(passwordField, gbc);

        // Create scroll pane for form
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(new EmptyBorder(30, 40, 30, 40));
        scrollPane.getViewport().setBackground(DarkTheme.BACKGROUND);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBorder(new EmptyBorder(20, 0, 20, 0));
        buttonPanel.setBackground(DarkTheme.BACKGROUND);

        ModernButton addButton = new ModernButton("Add Member", DarkTheme.SUCCESS);
        addButton.setPreferredSize(new Dimension(150, 45));
        addButton.addActionListener(e -> addMember());

        ModernButton cancelButton = new ModernButton("Cancel", DarkTheme.ERROR);
        cancelButton.setPreferredSize(new Dimension(150, 45));
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(addButton);
        buttonPanel.add(cancelButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void addMember() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() ||
                address.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill all required fields",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (userDAO.getUserByEmail(email) != null) {
            JOptionPane.showMessageDialog(this,
                    "Email already exists",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Generate member ID
        String memberId = "MEM" + String.format("%03d", userDAO.getMembers().size() + 1);

        User newMember = new User(memberId, name, email, password, "member", phone, address);

        if (userDAO.addUser(newMember)) {
            JOptionPane.showMessageDialog(this,
                    "<html><div style='text-align: center;'>"
                            + "<h3>Success!</h3>"
                            + "<p>Member added successfully!</p>"
                            + "<p><b>Member ID:</b> " + memberId + "</p>"
                            + "<p><b>Default Password:</b> " + password + "</p>"
                            + "</div></html>",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Failed to add member",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}

// ==================== MAIN CLASS ====================

public class LibraryManagementSystem {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Set dark theme look and feel
                UIManager.put("control", DarkTheme.BACKGROUND);
                UIManager.put("info", DarkTheme.SURFACE);
                UIManager.put("nimbusBase", DarkTheme.SURFACE_LIGHT);
                UIManager.put("nimbusFocus", DarkTheme.PRIMARY);
                UIManager.put("nimbusBorder", DarkTheme.BORDER);
                UIManager.put("nimbusLightBackground", DarkTheme.SURFACE);
                UIManager.put("text", DarkTheme.TEXT_PRIMARY);

                // Set Segoe UI as default font for better emoji support
                Font segoeFont = new Font("Segoe UI", Font.PLAIN, 12);
                UIManager.put("Button.font", segoeFont);
                UIManager.put("ToggleButton.font", segoeFont);
                UIManager.put("RadioButton.font", segoeFont);
                UIManager.put("CheckBox.font", segoeFont);
                UIManager.put("ColorChooser.font", segoeFont);
                UIManager.put("ComboBox.font", segoeFont);
                UIManager.put("Label.font", segoeFont);
                UIManager.put("List.font", segoeFont);
                UIManager.put("MenuBar.font", segoeFont);
                UIManager.put("MenuItem.font", segoeFont);
                UIManager.put("RadioButtonMenuItem.font", segoeFont);
                UIManager.put("CheckBoxMenuItem.font", segoeFont);
                UIManager.put("Menu.font", segoeFont);
                UIManager.put("PopupMenu.font", segoeFont);
                UIManager.put("OptionPane.font", segoeFont);
                UIManager.put("Panel.font", segoeFont);
                UIManager.put("ProgressBar.font", segoeFont);
                UIManager.put("ScrollPane.font", segoeFont);
                UIManager.put("Viewport.font", segoeFont);
                UIManager.put("TabbedPane.font", segoeFont);
                UIManager.put("Table.font", segoeFont);
                UIManager.put("TableHeader.font", segoeFont);
                UIManager.put("TextField.font", segoeFont);
                UIManager.put("PasswordField.font", segoeFont);
                UIManager.put("TextArea.font", segoeFont);
                UIManager.put("TextPane.font", segoeFont);
                UIManager.put("EditorPane.font", segoeFont);
                UIManager.put("TitledBorder.font", segoeFont);
                UIManager.put("ToolBar.font", segoeFont);
                UIManager.put("ToolTip.font", segoeFont);
                UIManager.put("Tree.font", segoeFont);

                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception e) {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            // Apply dark theme to all components
            UIManager.put("Panel.background", DarkTheme.BACKGROUND);
            UIManager.put("Label.foreground", DarkTheme.TEXT_PRIMARY);
            UIManager.put("TextField.background", DarkTheme.SURFACE_LIGHT);
            UIManager.put("TextField.foreground", DarkTheme.TEXT_PRIMARY);
            UIManager.put("TextField.caretForeground", DarkTheme.PRIMARY);
            UIManager.put("PasswordField.background", DarkTheme.SURFACE_LIGHT);
            UIManager.put("PasswordField.foreground", DarkTheme.TEXT_PRIMARY);
            UIManager.put("PasswordField.caretForeground", DarkTheme.PRIMARY);
            UIManager.put("Button.background", DarkTheme.SURFACE_LIGHT);
            UIManager.put("Button.foreground", DarkTheme.TEXT_PRIMARY);
            UIManager.put("Table.background", DarkTheme.SURFACE);
            UIManager.put("Table.foreground", DarkTheme.TEXT_PRIMARY);
            UIManager.put("Table.gridColor", DarkTheme.BORDER);
            UIManager.put("TableHeader.background", DarkTheme.SURFACE_LIGHT);
            UIManager.put("TableHeader.foreground", DarkTheme.TEXT_PRIMARY);
            UIManager.put("ScrollPane.background", DarkTheme.BACKGROUND);
            UIManager.put("Viewport.background", DarkTheme.BACKGROUND);

            new ModernLoginFrame().setVisible(true);
        });
    }
}