package assignment1;

import java.util.ArrayList;
import java.util.List;

public class Library {
    
    private ArrayList<Book> books;

    private ArrayList<Member> members;

    // public Library() { }

    // did not add this initially, added after AI suggested.
    public Library() {
        this.books = new ArrayList<>();
        this.members = new ArrayList<>();
    }

    public List<Book> getBooks(){
        return new ArrayList<>(this.books);
    }

    public List<Member> getMembers(){
        return new ArrayList<>(this.members);
    }

    public String addBook(Book book){

        ArrayList<Book> currentBooks = this.books;

        for(Book currentBook : currentBooks){
            if(currentBook.getIsbn().equals(book.getIsbn())){
                return "Book already exists";
            }
        }

        currentBooks.add(book);
        return "Book added Successfully";
    }

    public String registerMember(Member member){

        ArrayList<Member> currentMembers = this.members;

        for(Member currentMember : currentMembers){
            if(currentMember.getMemberId() == member.getMemberId()){
                return "Member already exists";
            }
        }
        // was about to check for duplicates but then realized
        // there can be multiple users with the same name but we will not allow it.

        currentMembers.add(member);
        return "Member added successfully";
    }

    public boolean hasBook(String title){

        for(Book currentBook : this.books){
            if(currentBook.getTitle().equals(title)){
                return true;
            }
        }

        return false;
    }


    // see i did not work on this as this was not in the requirement
    // that you have given me, I missed the part where members are borrowing 
    // books without the library. The relations between classes is something that i have
    // to learn still as I am new and I dont have a mental model of what is what and where
    // somehing is used. that is why I got a 5/10 in Composition
    // But I am still learning yk.
    public String borrowBook(Member member, Book book){

        ArrayList<Member> currentMembers = this.members;

        boolean bookExistsInCollection = this.hasBook(book.getTitle());

        // boolean isBookAvailable = book.getAvailability();
        // actually we dont need to check book availability here

        boolean isMemberRegistered = false;
        for(Member currentMember : currentMembers){
            if(currentMember.getName().equals(member.getName())){
                isMemberRegistered = true;
                break;
            }
        }

        if(!bookExistsInCollection){
            return "Book is not in the library collection";
        }

        if(!isMemberRegistered){
            return "Member is not registered at the library";
        }

        return member.borrowBook(book);
    }
}
