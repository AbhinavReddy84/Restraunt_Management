package restaurant.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


public class Order implements Serializable {

    private static final long serialVersionUID = 3L;

    // CONCEPT: Wrapper class (Integer instead of int)
    private Integer orderId;
    private Customer customer;
    private List<MenuItem> orderedItems;
    private String orderTime;
    private boolean isPaid;
    private String paymentMethod;  // NEW: "Cash", "UPI", "Card"

    // Constructor
    public Order(Integer orderId, Customer customer) {
        this.orderId       = orderId;
        this.customer      = customer;
        this.orderedItems  = new ArrayList<>();
        this.orderTime     = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        this.isPaid        = false;
        this.paymentMethod = "Pending";
    }

    public void addItem(MenuItem item) { orderedItems.add(item); }

    // CONCEPT: Unboxing - orderId (Integer) used in string context
    public double calculateTotal() {
        double total = 0.0;
        for (MenuItem item : orderedItems) total += item.getPrice();
        return total;
    }

    /** Mark order as paid via a given payment method */
    public void markPaid(String method) {
        this.isPaid        = true;
        this.paymentMethod = method;
    }

    public String getBillSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("==========================================\n");
        sb.append("          RESTAURANT BILL RECEIPT         \n");
        sb.append("==========================================\n");
        sb.append("Order ID  : ").append(orderId).append("\n");
        sb.append("Customer  : ").append(customer.getName()).append("\n");
        sb.append("Table     : ").append(customer.getTableNumber()).append("\n");
        sb.append("Date/Time : ").append(orderTime).append("\n");
        sb.append("------------------------------------------\n");
        sb.append(String.format("%-3s %-20s %10s\n", "T", "Item", "Price"));
        sb.append("------------------------------------------\n");
        for (MenuItem item : orderedItems) {
            sb.append(String.format("%-3s %-20s Rs.%7.2f\n",
                    item.isVeg() ? "[V]" : "[N]",
                    item.getName(), item.getPrice()));
        }
        sb.append("------------------------------------------\n");
        sb.append(String.format("%-24s Rs.%7.2f\n", "TOTAL", calculateTotal()));
        sb.append("==========================================\n");
        sb.append("Payment   : ").append(paymentMethod).append("\n");
        sb.append("Status    : ").append(isPaid ? "PAID" : "PENDING").append("\n");
        return sb.toString();
    }

    // Getters and Setters
    public Integer           getOrderId()      { return orderId; }
    public Customer          getCustomer()     { return customer; }
    public List<MenuItem>    getOrderedItems() { return orderedItems; }
    public String            getOrderTime()    { return orderTime; }
    public boolean           isPaid()          { return isPaid; }
    public void              setPaid(boolean p){ isPaid = p; }
    public String            getPaymentMethod(){ return paymentMethod; }
    public void              setPaymentMethod(String m){ paymentMethod = m; }

    @Override
    public String toString() {
        return String.format("Order#%d | %s | Items: %d | Total: Rs.%.2f | %s | %s",
                orderId, customer.getName(), orderedItems.size(),
                calculateTotal(), paymentMethod, isPaid ? "PAID" : "PENDING");
    }
}
