package assignment3;

import java.util.ArrayList;
import java.util.List;

public class Order {
    
    private String orderId;

    private Customer customer;

    private List<CartItem> cart;

    private int totalAmount;

    private OrderStatus status;

    public Order(){
        this.cart = new ArrayList<>();
        this.status = OrderStatus.DEFAULT;
    }

    public Order(
        String orderId,
        Customer customer,
        List<CartItem> cart
    ){
        this();
        this.orderId = orderId;
        this.customer = customer;
        this.cart = cart;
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

    public String placeOrder(Cart cart, DiscountType type){
        this.totalAmount = cart.applyDiscount(cart.getTotal(), type);

        updateStatus(OrderStatus.PLACED);

        return "Order for " + this.customer.getName()
             + " has been placed. OrderId: " + this.orderId;
    }

    public String updateStatus(OrderStatus status){
        
        if(this.status.equals(OrderStatus.CANCELLED)
             || this.status.equals(OrderStatus.DELIVERED)){
            return "Status cannot be updated";
        }
        
        this.status = status;
        return "Status of order " + this.orderId + " has been updated to " + this.status;
    }

    public String getOrderSummary(){
       String response = " --------- Order Summary --------- \n"
       + "Order Id : " + this.orderId + "\n"
       + "Customer Name : " + this.customer.getName() + "\n"
       + "Total Amount : " + this.totalAmount + "\n"
       + "Status : " + this.status + "\n";

       return response;
    }
}
