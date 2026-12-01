package assignment3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Cart {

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

        if(ci == null){
            return "Item was not found in the cart";
        }

        cart.remove(itemId, ci);
        return "Successfully removed item";
    }

    public String updateQuantity(String itemId, int newQty){
        CartItem ci = this.getCartItemById(itemId);

        if(ci == null){
            return "Item was not found in the cart";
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

    public double applyDiscount(DiscountStrategy strategy){
        return strategy.applyDiscount(this.getTotal());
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
