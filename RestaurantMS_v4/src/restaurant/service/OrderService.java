package restaurant.service;

import restaurant.model.Customer;
import restaurant.model.MenuItem;
import restaurant.model.Order;
import restaurant.util.FileHandler;
import restaurant.util.Pair;

import java.util.ArrayList;
import java.util.List;

public class OrderService {

    private List<Order> activeOrders;
    private int nextOrderId = 1;

    public OrderService() {
        activeOrders = new ArrayList<>();
        List<Order> saved = FileHandler.deserializeOrders();
        if (!saved.isEmpty()) {
            activeOrders.addAll(saved);
            nextOrderId = activeOrders.stream()
                    .mapToInt(Order::getOrderId).max().orElse(0) + 1;
        }
    }

    public Order placeOrder(Customer customer, List<MenuItem> selectedItems) {
        customer.setCustomerId(nextOrderId);
        Order order = new Order(nextOrderId++, customer);
        for (MenuItem item : selectedItems) order.addItem(item);
        activeOrders.add(order);

        // CONCEPT: Generics — Pair<Integer, String>
        Pair<Integer, String> orderLog = new Pair<>(order.getOrderId(), customer.getName());
        System.out.println("[OrderService] Order placed: " + orderLog);

        FileHandler.saveOrderToTextFile(order);
        FileHandler.serializeOrders(activeOrders);
        return order;
    }

    /** Process payment for an order */
    public boolean processPayment(int orderId, String paymentMethod) {
        for (Order order : activeOrders) {
            if (order.getOrderId() == orderId) {
                order.markPaid(paymentMethod);
                FileHandler.saveOrderToTextFile(order);   // save paid receipt
                FileHandler.serializeOrders(activeOrders);
                return true;
            }
        }
        return false;
    }

    /** Legacy - used by BillingThread */
    public boolean markAsPaid(int orderId) {
        return processPayment(orderId, "Cash");
    }

    public List<Order>  getAllOrders()          { return activeOrders; }

    public Order getOrderById(int orderId) {
        for (Order o : activeOrders)
            if (o.getOrderId() == orderId) return o;
        return null;
    }

    public List<Pair<Integer, String>> getOrderSummaryPairs() {
        List<Pair<Integer, String>> list = new ArrayList<>();
        for (Order o : activeOrders)
            list.add(new Pair<>(o.getOrderId(), o.getCustomer().getName()));
        return list;
    }

    public String getAllOrdersDisplay() {
        if (activeOrders.isEmpty()) return "No orders placed yet.";
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-8s %-16s %-8s %-10s %-12s %s\n",
                "Order#", "Customer", "Items", "Total", "Payment", "Status"));
        sb.append("-".repeat(70)).append("\n");
        for (Order o : activeOrders) {
            sb.append(String.format("%-8d %-16s %-8d %-10.2f %-12s %s\n",
                    o.getOrderId(), o.getCustomer().getName(),
                    o.getOrderedItems().size(), o.calculateTotal(),
                    o.getPaymentMethod(), o.isPaid() ? "PAID" : "PENDING"));
        }
        return sb.toString();
    }
}
