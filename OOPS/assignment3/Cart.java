package assignment3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Cart {

    private static final int FIXED = 50;
    private static final int PERCENTAGE = 20;
    
    private Restaurant restaurant;

    private Map<String, CartItem> cart;

    public Cart(Restaurant restaurant){
        this.cart = new HashMap<>();
        this.restaurant = restaurant;
    }

    // addItem(MenuItem, int quantity)
    // removeItem(String itemId)
    // updateQuantity(String itemId, int newQty)
    // getTotal()
    // clear()
    // applyDiscount() from the interface DiscountStrategy

    public String addItem(MenuItem item, int quantity){
        // check if item exists in the menu
        if(!restaurant.isMenuItemPresent(item.getMenuItemId())){
            return item.getMenuItemName() + " is not present in the menu";
        }

        if(quantity <= 0){
            return "Quantity should be > 0";
        }

        CartItem ci = new CartItem(item, quantity);
        cart.put(item.getMenuItemId(), ci);
        return "Successfully added " + ci.getMenuItem().getMenuItemName();
    }

    public String removeItem(String itemId){
        CartItem ci = this.getCartItemById(itemId);

        if(!restaurant.isMenuItemPresent(itemId)){
            return ci.getMenuItem().getMenuItemName() + " is not present in the menu";
        }

        if(ci == null){
            return "Item was not found in the cart";
        }

        cart.remove(itemId, ci);
        return "Successfully removed item";
    }

    public String updateQuantity(String itemId, int newQty){
        CartItem ci = this.getCartItemById(itemId);

        if(!restaurant.isMenuItemPresent(itemId)){
            return ci.getMenuItem().getMenuItemName() + " is not present in the menu";
        }

        if(ci == null){
            return "Item was not found";
        }

        if(newQty < 0){
            return "Updated quantity should be >= 0";
        }

        ci.setQuantity(newQty);
        return "Successfully update item quantity to " + newQty;
    }

    public int getTotal(){
        int total = 0;
        for(CartItem ci : cart.values()){
            total += ci.getSubtotal();
        }
        return total;
    }

    public void clearCart(){
        cart.clear();
    }

    public int applyDiscount(int totalAmount, DiscountType type){

        int finalAmount = totalAmount;
        switch (type) {
            case DiscountType.FLAT:
                finalAmount -= FIXED; 
                break;
            case DiscountType.PERCENTAGE:
                finalAmount = finalAmount * (1 - (PERCENTAGE/100));
                break;
            default:
                break;
        }

        return finalAmount;
    }

    public Map<String, CartItem> getCart(){
        return Collections.unmodifiableMap(cart);
    }

    public List<CartItem> getCartList(){
        List<CartItem> list = new ArrayList<>();
        for(CartItem ci : cart.values()){
            list.add(ci);
        }

        return Collections.unmodifiableList(list);
    }

    private CartItem getCartItemById(String itemId){
        return cart.get(itemId);
    }
}
