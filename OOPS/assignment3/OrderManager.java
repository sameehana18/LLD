package assignment3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class OrderManager {

    private Map<String, Order> orders;

    public OrderManager(){
        this.orders = new HashMap<>();
    }
    
    // createOrder()
    // getOrderById(String)
    // getOrdersByStatus(OrderStatus)
    // cancelOrder(String orderId)

    public Order createOrder(Customer customer, List<CartItem> cart){
        String id = UUID.randomUUID().toString();
        Order order = new Order(id, customer, cart);

        System.out.println("Successfully created order with id " + order.getOrderId());
        orders.put(id, order);
        return order;
    }

    public Order getOrderById(String orderId){
        return orders.get(orderId);
    }

    public List<Order> getOrdersByStatus(OrderStatus status){
        List<Order> list = new ArrayList<>();

        for(Order o : orders.values()){
            if(o.getOrderStatus().equals(status)){
                list.add(o);
            }
        }

        return Collections.unmodifiableList(list);
    }

    public String cancelOrder(String orderId){
        // check if the order exists
        Order o = this.getOrderById(orderId);
        if(o == null){
            return "Order with id " + orderId + " could not be found";
        }

        if(o.getOrderStatus().equals(OrderStatus.DELIVERED)){
            return "Order cannot be cancelled";
        }

        o.updateStatus(OrderStatus.CANCELLED);

        // should we be removing the order from the map since it is cancelled?

        return "Successfully cancelled order";
    }
}
