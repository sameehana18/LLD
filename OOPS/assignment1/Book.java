package assignment1;


public class Book {
    
    // fields: always keep the fields private so that 
    // no caller should be able to access and modify them directly [Encapsulation]

    private String isbn;

    private String title;

    private String author;

    private boolean isAvailable;


    // constructor

    // default constructor
    public Book() { }

    // adding this cuz I think it will be helpful for testing. Not really sure how useful
    // it is in prod.
    public Book(String isbn, String title, String author, boolean isAvailable){
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.isAvailable = isAvailable;
    }


    // getters: since the fields are private we need some methods 
    // to access and return the values

    // using the keyword "this" here refers to the object's fields for which we
    // are calling the getters for.

    public String getIsbn(){
        return this.isbn;
    }

    public String getTitle(){
        return this.title;
    }

    public String getAuthor(){
        return this.author;
    }

    public boolean getAvailability(){
        return this.isAvailable;
    }

    // setters: since the fields are private, we need some
    // methods to save and change values

    public void setIsbn(String isbn){
        this.isbn = isbn;
    }

    public void setTitle(String title){
        this.title = title;
    }

    public void setAuthor(String author){
        this.author = author;
    }

    public void setAvailability(boolean isAvailable){
        this.isAvailable = isAvailable;
    }
}
