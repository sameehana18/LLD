package assignment1;

public class Main {
    
    public static void main(String[] args) {
		
        // create 5 new books
        Book book1 = new Book("9780134685991", "Effective Java", "Joshua Bloch", true);
        Book book2 = new Book("9780132350884", "Clean Code", "Robert C. Martin", true);
        Book book3 = new Book("9780201633610", "Design Patterns", "Erich Gamma", true);
        Book book4 = new Book("9780135957059", "The Pragmatic Programmer", "David Thomas", true);
        Book book5 = new Book("9780262033848", "Introduction to Algorithms", "Thomas H. Cormen", true);

        // create 2 new members
        Member member1 = new Member(1, "Alice Johnson");
        Member member2 = new Member(2, "Bob Smith");

        // create a new library
        Library library = new Library();

        // register 2 members
        System.out.println(library.registerMember(member1));
        System.out.println(library.registerMember(member2));

        // add books to the library
        System.out.println(library.addBook(book1));
        System.out.println(library.addBook(book2));
        System.out.println(library.addBook(book3));
        System.out.println(library.addBook(book4));
        System.out.println(library.addBook(book5));

        // borrow books
        System.out.println(library.borrowBook(member1, book1));
        System.out.println(library.borrowBook(member1, book2));
        System.out.println(library.borrowBook(member1, book3));

        // try to borrow after reaching limit
        System.out.println(library.borrowBook(member1, book4));

        System.out.println(library.borrowBook(member2, book5));

        // book already borrowed
        System.out.println(library.borrowBook(member2, book5));

        // book is not available
        System.out.println(library.borrowBook(member2, book2));
	}
}
