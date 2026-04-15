package restaurant.model;


public abstract class Person {

    protected String name;
    protected String contactNumber;

    // Constructor
    public Person(String name, String contactNumber) {
        this.name = name;
        this.contactNumber = contactNumber;
    }

    // Abstract method - must be implemented by subclasses
    // CONCEPT: Abstraction + Polymorphism
    public abstract String getDetails();

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
}
