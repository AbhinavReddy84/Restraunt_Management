package restaurant.thread;

import restaurant.model.Order;


public class OrderPreparationThread implements Runnable {

    private Order order;
    private String threadStatus; // shared status updated by this thread

    // Shared lock object for synchronization
    // CONCEPT: Synchronization - prevents race conditions
    private static final Object KITCHEN_LOCK = new Object();

    public OrderPreparationThread(Order order) {
        this.order = order;
        this.threadStatus = "WAITING";
    }

    @Override
    public void run() {
        // CONCEPT: Synchronization block - only one order enters kitchen at a time
        synchronized (KITCHEN_LOCK) {
            try {
                threadStatus = "PREPARING";
                System.out.println("[Kitchen Thread] Preparing Order #"
                        + order.getOrderId() + " for " + order.getCustomer().getName()
                        + " | Thread: " + Thread.currentThread().getName());

                // Simulate preparation time (1 second per item, max 5 sec)
                int prepTime = Math.min(order.getOrderedItems().size() * 1000, 5000);
                Thread.sleep(prepTime);

                threadStatus = "READY";
                System.out.println("[Kitchen Thread] Order #"
                        + order.getOrderId() + " is READY!");

            } catch (InterruptedException e) {
                threadStatus = "INTERRUPTED";
                Thread.currentThread().interrupt();
                System.out.println("[Kitchen Thread] Order preparation interrupted!");
            }
        }
    }

    public String getThreadStatus() {
        return threadStatus;
    }

    // Static method to start preparation in a new thread
    public static Thread startPreparation(Order order) {
        OrderPreparationThread prep = new OrderPreparationThread(order);
        Thread thread = new Thread(prep, "KitchenThread-Order#" + order.getOrderId());
        thread.setDaemon(true); // Daemon thread - doesn't block JVM exit
        thread.start();
        return thread;
    }
}
