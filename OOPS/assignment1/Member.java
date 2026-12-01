package assignment1;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Member {
    
    // fields 

    private int memberId;

    private String name;

    private ArrayList<Book> borrowedBooks;
    
    // I assume adding this is better instead of init the array with a limit
    // in the long run as it is extendable
    private static final int MAX_BORROW_LIMIT = 3;

    // constructor

    public Member() { }

    // initially did not add this, adding while coding Main.java
    public Member(int id, String name){
        this.memberId = id;
        this.name = name;
        this.borrowedBooks = new ArrayList<>(); // did not add this and cause some error
    }
 
    // getters

    public int getMemberId(){
        return this.memberId;
    }

    public String getName(){
        return this.name;
    }
    
    public List<Book> getBorrowedBooks(){
        return new ArrayList<>(this.borrowedBooks);
    }

    // setters: not adding them because I dont see any usecase as of now


    // methods

    // using return type String to mock an API response.
    public String borrowBook(Book book){
        
        // first get all the books that the member currently has
        // here my initial assumption is that memberId is required 
        // and should be passed in the params.

        ArrayList<Book> currentBorrowedBooks = this.borrowedBooks;
        int size = currentBorrowedBooks.size();
        
        // check size and if it is currently 3 that means they cant borrow anymore
        if(size == MAX_BORROW_LIMIT){
            return "You have reached the max limit of " + MAX_BORROW_LIMIT + " books. Cannot borrow";
        }

        // now check if the book asking to get borrowed is already present or not
        for(Book borrowedBook : currentBorrowedBooks){
            if(borrowedBook.getTitle().equals(book.getTitle())){
                return "You have already borrowed book with Title " + book.getTitle();
            }
        }

        // if everything passes then we can add the book
        if(book.getAvailability()){
            currentBorrowedBooks.add(book);
            book.setAvailability(false);
        }else{
            return "Book is unavailable";
        }
        
        return "Successfully borrowed book with title " + book.getTitle();
    }


    public String returnBook(Book book){
        // This is what I initially wrote
        // ArrayList<Book> borrowedBooks = this.BorrowedBooks;

        // // now check if the book returned is present or not
        // // going with Isbn here as it is unique, kinda like a PK
        // for(Book borrowedBook : borrowedBooks){
        //     if(borrowedBook.getIsbn() == book.getIsbn()){
                
        //     }
        // }

        // had to google how to remove an element from an ArrayList 
        // as I thought we will have to decrease the size and adjust the 
        // next indices (this is my DSA brain thinking)

        // this might not be optimal but anyways, here you go
        
        ArrayList<Book> currentBorrowedBooks = this.borrowedBooks;

        // I am seeing iterator implementation in java for the first time
        // but I understand the code.

        Iterator<Book> it = currentBorrowedBooks.iterator();
        boolean found = false;

        while(it.hasNext()){
            Book borrowedBook = it.next();

            if(borrowedBook.getIsbn().equals(book.getIsbn())){
                it.remove();
                book.setAvailability(true);
                // this is the code that google gave. I feel it can be better.
                found = true;
                break;
            }
        }

        if(!found){
            return "Book is not present, cannot return";
        }

        return "Successfully return the book";
    }
}
