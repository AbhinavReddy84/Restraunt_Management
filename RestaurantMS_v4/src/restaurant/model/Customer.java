package restaurant.model;

import java.io.Serializable;


public class Customer extends Person implements Serializable {

    private static final long serialVersionUID = 2L;

    private int customerId;
    private String tableNumber;

    // Constructor 1: Full details
    public Customer(int customerId, String name, String contactNumber, String tableNumber) {
        super(name, contactNumber); // Call parent constructor (Inheritance)
        this.customerId = customerId;
        this.tableNumber = tableNumber;
    }

    // Constructor 2: Overloaded - walk-in customer without table
    // CONCEPT: Constructor Overloading
    public Customer(String name, String contactNumber) {
        this(0, name, contactNumber, "Takeaway");
    }

    // CONCEPT: Polymorphism - overriding abstract method from Person
    @Override
    public String getDetails() {
        return String.format("Customer[%d]: %s | Phone: %s | Table: %s",
                customerId, name, contactNumber, tableNumber);
    }

    // Getters and Setters
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getTableNumber() { return tableNumber; }
    public void setTableNumber(String tableNumber) { this.tableNumber = tableNumber; }

    @Override
    public String toString() {
        return getDetails();
    }
}
