package assignment3;

import java.util.ArrayList;
import java.util.List;

public class Order {
    
    private String orderId;

    private Customer customer;

    private List<CartItem> cart;

    private double totalAmount;

    private OrderStatus status;

    public Order(){
        this.cart = new ArrayList<>();
        this.status = OrderStatus.PLACED;
    }

    public Order(
        String orderId,
        Customer customer,
        List<CartItem> cart,
        double totalAmount
    ){
        this();
        this.orderId = orderId;
        this.customer = customer;
        this.cart = cart;
        this.totalAmount = totalAmount;
    }

    public String getOrderId(){
        return this.orderId;
    }

    public Customer getCustomer(){
        return this.customer;
    }

    public OrderStatus getOrderStatus(){
        return this.status;
    }

    // placeOrder(Cart, DiscountStrategy)
    // updateStatus(OrderStatus)
    // getOrderSummary()
    // Business rule: Once DELIVERED or CANCELLED, status cannot change.

    public String updateStatus(OrderStatus nextStatus){
        
        if(!this.status.canTransitionTo(nextStatus)){
            return "Invalid status transition from " + this.status + " to " + nextStatus;
        }
        
        this.status = nextStatus;
        return "Status of order " + this.orderId + " has been updated to " + this.status;
    }

    public String getOrderSummary(){
       StringBuilder sb = new StringBuilder();

        sb.append(" --------- Order Summary --------- \n");
        sb.append("Order Id : ").append(this.orderId).append("\n");
        sb.append("Customer Name : ").append(this.customer.getName()).append("\n");
        sb.append("Items :\n");

        for(CartItem ci : this.cart){
            sb.append("  - ")
            .append(ci.getMenuItem().getMenuItemName())
            .append(" x ")
            .append(ci.getQuantity())
            .append(" = ")
            .append(ci.getSubtotal())
            .append("\n");
        }

        sb.append("Total Amount : ").append(this.totalAmount).append("\n");
        sb.append("Status : ").append(this.status).append("\n");

        return sb.toString();
    }
}
