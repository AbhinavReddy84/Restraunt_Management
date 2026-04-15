package restaurant.thread;

import restaurant.model.Order;
import restaurant.service.OrderService;


public class BillingThread extends Thread {

    private Order order;
    private OrderService orderService;
    private String billingStatus;

    // Shared billing counter (synchronized access)
    private static int billsProcessed = 0;

    public BillingThread(Order order, OrderService orderService) {
        super("BillingThread-Order#" + order.getOrderId());
        this.order = order;
        this.orderService = orderService;
        this.billingStatus = "NOT_STARTED";
    }

    @Override
    public void run() {
        billingStatus = "PROCESSING";
        System.out.println("[Billing Thread] Processing bill for Order #"
                + order.getOrderId() + " | Customer: " + order.getCustomer().getName());

        try {
            // Simulate billing processing time
            Thread.sleep(1500);

            // Mark order as paid
            orderService.markAsPaid(order.getOrderId());

            // CONCEPT: Synchronized method to update shared counter
            incrementBillCount();

            billingStatus = "COMPLETED";
            System.out.println("[Billing Thread] Bill for Order #"
                    + order.getOrderId() + " PROCESSED! Total: Rs."
                    + String.format("%.2f", order.calculateTotal()));

        } catch (InterruptedException e) {
            billingStatus = "FAILED";
            Thread.currentThread().interrupt();
            System.out.println("[Billing Thread] Billing interrupted!");
        }
    }

    // CONCEPT: Synchronized method - thread-safe counter update
    private static synchronized void incrementBillCount() {
        billsProcessed++;
        System.out.println("[Billing Thread] Total bills processed: " + billsProcessed);
    }

    public String getBillingStatus() {
        return billingStatus;
    }

    public static int getBillsProcessed() {
        return billsProcessed;
    }
}
