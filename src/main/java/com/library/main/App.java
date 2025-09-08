package com.library.main;

import com.library.entity.*;
import com.library.service.*;
import java.util.Scanner;
import java.util.List;
import java.time.LocalDate;

public class App {
    private static UserService userService = new UserService();
    private static LibrarianService librarianService = new LibrarianService();
    private static BookService bookService = new BookService();
    private static CategoryService categoryService = new CategoryService();
    private static UserBookIssueService userBookIssueService = new UserBookIssueService();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Welcome to Library Management System!");
        
        while (true) {
            showMainMenu();
            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline
            
            switch (choice) {
                case 1:
                    registerUser();
                    break;
                case 2:
                    registerLibrarian();
                    break;
                case 3:
                    userLogin();
                    break;
                case 4:
                    librarianLogin();
                    break;
                case 5:
                    System.out.println("Thank you for using Library Management System!");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void showMainMenu() {
        System.out.println("\n=== MAIN MENU ===");
        System.out.println("1. Register User");
        System.out.println("2. Register Librarian");
        System.out.println("3. User Login");
        System.out.println("4. Librarian Login");
        System.out.println("5. Exit");
        System.out.print("Choose an option: ");
    }

    private static void registerUser() {
        System.out.println("\n=== USER REGISTRATION ===");
        System.out.print("Enter name: ");
        String name = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter phone: ");
        String phone = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        // Fix: Use individual parameters instead of User object
        userService.addUser(name, email, phone, password);
        System.out.println("User registered successfully!");
    }

    private static void registerLibrarian() {
        System.out.println("\n=== LIBRARIAN REGISTRATION ===");
        System.out.print("Enter name: ");
        String name = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        // Fix: Use individual parameters instead of Librarian object
        librarianService.addLibrarian(name, email, password);
        System.out.println("Librarian registered successfully!");
    }

    private static void userLogin() {
        System.out.println("\n=== USER LOGIN ===");
        System.out.print("Enter username or email: ");
        String usernameOrEmail = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        // Fix: Use the correct login method
        User user = userService.login(usernameOrEmail, password);
        if (user != null) {
            System.out.println("Login successful! Welcome " + user.getName());
            userMenu(user);
        } else {
            System.out.println("Invalid credentials!");
        }
    }

    private static void librarianLogin() {
        System.out.println("\n=== LIBRARIAN LOGIN ===");
        System.out.print("Enter username or email: ");
        String usernameOrEmail = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        // Fix: Use the correct login method (assuming LibrarianService has similar login method)
        Librarian librarian = librarianService.login(usernameOrEmail, password);
        if (librarian != null) {
            System.out.println("Login successful! Welcome " + librarian.getName());
            librarianMenu(librarian);
        } else {
            System.out.println("Invalid credentials!");
        }
    }

    private static void userMenu(User user) {
        while (true) {
            System.out.println("\n=== USER MENU ===");
            System.out.println("1. View All Books");
            System.out.println("2. View My Issued Books");
            System.out.println("3. Logout");
            System.out.print("Choose an option: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    viewAllBooks();
                    break;
                case 2:
                    viewUserIssuedBooks(user.getId());
                    break;
                case 3:
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private static void librarianMenu(Librarian librarian) {
        while (true) {
            System.out.println("\n=== LIBRARIAN MENU ===");
            System.out.println("1. Add Category");
            System.out.println("2. Add Book");
            System.out.println("3. Issue Book");
            System.out.println("4. Return Book");
            System.out.println("5. View All Books");
            System.out.println("6. View All Users");
            System.out.println("7. View All Issues");
            System.out.println("8. Logout");
            System.out.print("Choose an option: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    addCategory();
                    break;
                case 2:
                    addBook();
                    break;
                case 3:
                    issueBook(librarian);
                    break;
                case 4:
                    returnBook();
                    break;
                case 5:
                    viewAllBooks();
                    break;
                case 6:
                    viewAllUsers();
                    break;
                case 7:
                    viewAllIssues();
                    break;
                case 8:
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private static void addCategory() {
        System.out.println("\n=== ADD CATEGORY ===");
        System.out.print("Enter category name: ");
        String categoryName = scanner.nextLine();
        categoryService.addCategory(categoryName);
        System.out.println("Category added successfully!");
    }

    private static void addBook() {
        System.out.println("\n=== ADD BOOK ===");
        System.out.print("Enter book name: ");
        String bookName = scanner.nextLine();
        System.out.print("Enter author name: ");
        String author = scanner.nextLine();
        System.out.print("Enter price: ");
        double price = scanner.nextDouble();
        scanner.nextLine();
        System.out.print("Enter category name: ");
        String categoryName = scanner.nextLine();

        // Fix: Get category by name (assuming this method exists in CategoryService)
        Category category = categoryService.getCategoryByName(categoryName);
        if (category != null) {
            // Fix: Use individual parameters instead of Book object
            bookService.addBook(bookName, author, price, category);
            System.out.println("Book added successfully!");
        } else {
            System.out.println("Category not found!");
        }
    }

    private static void issueBook(Librarian librarian) {
        System.out.println("\n=== ISSUE BOOK ===");
        System.out.print("Enter user ID: ");
        Long userId = scanner.nextLong();
        System.out.print("Enter book ID: ");
        Long bookId = scanner.nextLong();
        scanner.nextLine();

        // Fix: Use correct method names (assuming they exist)
        User user = userService.getUser(userId);
        Book book = bookService.getBook(bookId);

        if (user != null && book != null) {
            LocalDate issueDate = LocalDate.now();
            LocalDate returnDate = issueDate.plusDays(14); // 14 days loan period
            
            UserBookIssue issue = new UserBookIssue(user, book, librarian, issueDate, returnDate, "ISSUED");
            userBookIssueService.addIssue(issue);
            System.out.println("Book issued successfully!");
        } else {
            System.out.println("User or Book not found!");
        }
    }

    private static void returnBook() {
        System.out.println("\n=== RETURN BOOK ===");
        System.out.print("Enter issue ID: ");
        Long issueId = scanner.nextLong();
        scanner.nextLine();

        userBookIssueService.returnBook(issueId);
        System.out.println("Book returned successfully!");
    }

    private static void viewAllBooks() {
        System.out.println("\n=== ALL BOOKS ===");
        List<Book> books = bookService.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("No books available.");
        } else {
            for (Book book : books) {
                System.out.println(book);
            }
        }
    }

    private static void viewAllUsers() {
        System.out.println("\n=== ALL USERS ===");
        List<User> users = userService.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("No users found.");
        } else {
            for (User user : users) {
                System.out.println(user);
            }
        }
    }

    private static void viewAllIssues() {
        System.out.println("\n=== ALL ISSUES ===");
        List<UserBookIssue> issues = userBookIssueService.getAllIssues();
        if (issues.isEmpty()) {
            System.out.println("No issues found.");
        } else {
            for (UserBookIssue issue : issues) {
                System.out.println(issue);
            }
        }
    }

    private static void viewUserIssuedBooks(Long userId) {
        System.out.println("\n=== MY ISSUED BOOKS ===");
        List<UserBookIssue> userIssues = userBookIssueService.getIssuesByUserId(userId);
        if (userIssues.isEmpty()) {
            System.out.println("No books issued to you.");
        } else {
            for (UserBookIssue issue : userIssues) {
                System.out.println(issue);
            }
        }
    }
}