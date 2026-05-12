11# Smart Library Management System

A Java Swing GUI application for managing a library's books, members, and lending operations. Built entirely on custom data structures with zero dependency on `java.util` collections.

## Features

- **Book Management** — Add, remove, update, and search books by ID, title, author, ISBN, or category. Track multiple copies per ISBN.
- **Member Management** — Register, update, remove, and search members. Supports Student and Staff membership types.
- **Lending System** — Borrow, return, and renew books with automatic 14-day loan periods and RM 1.00/day overdue fines.
- **Undo** — Per-member undo stack to reverse the most recent borrow.
- **Overdue Detection** — View all currently overdue books with calculated fines.
- **File Persistence** — All data saved to/loaded from text files on exit/startup.

## Data Structures

All data structures are hand-implemented — no `java.util` collections.

| Structure | Purpose | Implementation |
|-----------|---------|----------------|
| `BST<T>` | Book catalogue & member directory | Generic binary search tree with key-extractor function |
| `LendingQueue` | Active lending transactions | Singly linked list used as FIFO queue |
| `BorrowStack` | Per-member borrow history for undo | Singly linked list used as LIFO stack |
| `ArrayList<T>` | Search results & collections | Dynamic array with auto-resize |
| `HashMap<K,V>` | Member-to-stack mapping | Separate-chaining hash table with auto-rehash |
| `Node<T>` | Generic linked-list node | Shared by queue and stack |

## Architecture

```
src/smartlibrary/
├── ds/                    Custom data structures
│   ├── BST.java           Generic binary search tree
│   ├── BSTNode.java       BST node
│   ├── ArrayList.java     Dynamic array
│   ├── HashMap.java       Hash map with separate chaining
│   ├── LendingQueue.java  FIFO queue (singly linked list)
│   ├── BorrowStack.java   LIFO stack (singly linked list)
│   └── Node.java          Generic linked-list node
├── entity/                Data models
│   ├── Book.java          Book with 8 fields (bookId, isbn, title, author, publisher, year, category, available)
│   ├── Member.java        Member with 6 fields (memberId, name, phone, email, memberType, active)
│   └── Transaction.java   Lending record with 7 fields (transactionId, bookId, memberId, borrowDate, dueDate, returnDate, fine)
├── service/
│   ├── LibraryADT.java    28-method interface
│   └── SmartLibrary.java  Full implementation coordinating all data structures
├── persistence/
│   └── FileManager.java   Text file load/save (pipe-delimited)
└── Main.java              Swing GUI with tabbed interface
```

## Build & Run

```bash
cd smartlibrary

# Compile (with FlatLaf on classpath)
javac -d out_mvn -sourcepath . -cp "lib/flatlaf-3.5.4.jar" smartlibrary/Main.java

# Run
java -cp out_mvn:lib/flatlaf-3.5.4.jar smartlibrary.Main
```

## Data Files

On first run, data files are created in the working directory. On exit, all data is saved automatically.

| File | Format | Example |
|------|--------|---------|
| `books.txt` | `bookId\|isbn\|title\|author\|publisher\|year\|category\|available` | `1\|978-0-13-468599-1\|Data Structures\|Mark Weiss\|Pearson\|2021\|Computer Science\|true` |
| `members.txt` | `memberId\|name\|phone\|email\|memberType\|active` | `1001\|Alice Tan\|012-345-6789\|alice@uni.edu\|Student\|true` |
| `transactions.txt` | `transactionId\|bookId\|memberId\|borrowDate\|dueDate\|returnDate\|fine` | `1\|2\|1001\|2026-05-01\|2026-05-15\|null\|0.0` |

## Business Rules

- **Borrow limit** — Each member can borrow up to 5 books simultaneously.
- **Loan period** — 14 days from borrow date.
- **Fine** — RM 1.00 per day overdue, calculated on return.
- **Renewal** — Extends due date by 14 days (only on active borrows).
- **Undo** — Reverses the member's most recent borrow.
- **Member removal** — Blocked if the member has active (unreturned) borrows.
- **Book removal** — Blocked if the book is currently borrowed.

## GUI

The application opens a tabbed window with three tabs:

- **Books** — Table view with Add, Update, Remove, Search (by title/author/category/ISBN), and Refresh buttons.
- **Members** — Table view with Register, Update, Remove, Search (by name), and Refresh buttons.
- **Lending** — Table of active transactions with Borrow, Return, Renew, Undo Last Borrow, Show Overdue, Member History, and Refresh buttons.
