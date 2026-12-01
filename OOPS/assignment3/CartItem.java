package assignment3;

// cart item and menu item have a has-a relationship which is composition/aggregation

public class CartItem
{
    private int quantity;

    private MenuItem menuItem;

    public CartItem(MenuItem item, int quantity){
        this.menuItem = item;
        this.quantity = quantity;
    }

    public MenuItem getMenuItem(){
        return this.menuItem;
    }

    public int getQuantity(){
        return this.quantity;
    }

    public void setQuantity(int quantity){
        this.quantity = quantity;
    }

    // getSubtotal() → price × quantity

    public int getSubtotal(){
        return menuItem.getMenuItemPrice() * quantity;
    }
}
