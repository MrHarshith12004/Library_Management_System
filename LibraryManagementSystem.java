import java.util.*;
import java.io.*;

class Book implements Serializable {
    private int id;
    private String title;
    private String author;
    private boolean isBorrowed;

    public Book(int id, String title, String author) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isBorrowed = false;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public boolean isBorrowed() { return isBorrowed; }
    public void setBorrowed(boolean borrowed) { isBorrowed = borrowed; }

    @Override
    public String toString() {
        return String.format("ID: %d | Title: %s | Author: %s | %s", id, title, author, isBorrowed ? "Borrowed" : "Available");
    }
}

public class LibraryManagementSystem {
    private List<Book> books = new ArrayList<>();
    private final String FILE_NAME = "books.dat";

    public LibraryManagementSystem() {
        loadBooks();
    }

    public void addBook(Book book) {
        books.add(book);
        saveBooks();
    }

    public void updateBook(int id, String title, String author) {
        for (Book b : books) {
            if (b.getId() == id) {
                if (title != null && !title.isEmpty()) b = new Book(id, title, b.getAuthor());
                if (author != null && !author.isEmpty()) b = new Book(id, b.getTitle(), author);
                saveBooks();
                return;
            }
        }
    }

    public void deleteBook(int id) {
        books.removeIf(b -> b.getId() == id);
        saveBooks();
    }

    public Book searchBook(int id) {
        for (Book b : books) {
            if (b.getId() == id) return b;
        }
        return null;
    }

    public List<Book> searchBooksByTitle(String title) {
        List<Book> result = new ArrayList<>();
        for (Book b : books) {
            if (b.getTitle().toLowerCase().contains(title.toLowerCase())) result.add(b);
        }
        return result;
    }

    public void borrowBook(int id) {
        Book b = searchBook(id);
        if (b != null && !b.isBorrowed()) {
            b.setBorrowed(true);
            saveBooks();
        }
    }

    public void returnBook(int id) {
        Book b = searchBook(id);
        if (b != null && b.isBorrowed()) {
            b.setBorrowed(false);
            saveBooks();
        }
    }

    private void saveBooks() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            out.writeObject(books);
        } catch (IOException e) {
            System.out.println("Error saving books: " + e.getMessage());
        }
    }

    private void loadBooks() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            Object obj = in.readObject();
            if (obj instanceof List<?>) {
                List<?> rawList = (List<?>) obj;
                List<Book> safeList = new ArrayList<>();
                for (Object o : rawList) {
                    if (o instanceof Book) safeList.add((Book) o);
                }
                books = safeList;
            } else {
                books = new ArrayList<>();
            }
        } catch (Exception e) {
            books = new ArrayList<>();
        }
    }

    public void listBooks() {
        for (Book b : books) {
            System.out.println(b);
        }
    }

    public static void main(String[] args) {
        LibraryManagementSystem lib = new LibraryManagementSystem();
        try (Scanner sc = new Scanner(System.in)) {
            while (true) {
                System.out.println("\nLibrary Management System");
                System.out.println("1. Add Book");
                System.out.println("2. Update Book");
                System.out.println("3. Delete Book");
                System.out.println("4. Search Book by ID");
                System.out.println("5. Search Books by Title");
                System.out.println("6. Borrow Book");
                System.out.println("7. Return Book");
                System.out.println("8. List All Books");
                System.out.println("9. Exit");
                System.out.print("Choose an option: ");
                int choice = sc.nextInt();
                sc.nextLine();
                switch (choice) {
                    case 1:
                        System.out.print("Enter ID: ");
                        int id = sc.nextInt(); sc.nextLine();
                        System.out.print("Enter Title: ");
                        String title = sc.nextLine();
                        System.out.print("Enter Author: ");
                        String author = sc.nextLine();
                        lib.addBook(new Book(id, title, author));
                        break;
                    case 2:
                        System.out.print("Enter ID to update: ");
                        id = sc.nextInt(); sc.nextLine();
                        System.out.print("Enter new Title (leave blank to keep): ");
                        title = sc.nextLine();
                        System.out.print("Enter new Author (leave blank to keep): ");
                        author = sc.nextLine();
                        lib.updateBook(id, title, author);
                        break;
                    case 3:
                        System.out.print("Enter ID to delete: ");
                        id = sc.nextInt(); sc.nextLine();
                        lib.deleteBook(id);
                        break;
                    case 4:
                        System.out.print("Enter ID to search: ");
                        id = sc.nextInt(); sc.nextLine();
                        Book b = lib.searchBook(id);
                        System.out.println(b != null ? b : "Book not found.");
                        break;
                    case 5:
                        System.out.print("Enter title to search: ");
                        title = sc.nextLine();
                        List<Book> found = lib.searchBooksByTitle(title);
                        for (Book book : found) System.out.println(book);
                        break;
                    case 6:
                        System.out.print("Enter ID to borrow: ");
                        id = sc.nextInt(); sc.nextLine();
                        lib.borrowBook(id);
                        break;
                    case 7:
                        System.out.print("Enter ID to return: ");
                        id = sc.nextInt(); sc.nextLine();
                        lib.returnBook(id);
                        break;
                    case 8:
                        lib.listBooks();
                        break;
                    case 9:
                        System.out.println("Exiting...");
                        return;
                    default:
                        System.out.println("Invalid option.");
                }
            }
        }
    }
}
