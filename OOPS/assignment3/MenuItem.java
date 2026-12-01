package assignment3;

// CartItem extends this so possibly can make it abstract

public class MenuItem {
    
    private String itemId;

    private String name;

    private int price;

    private MenuItemCategory category;

    private boolean isVegetarian;

    public MenuItem(
        String id,
        String name,
        int price,
        MenuItemCategory category
    ){
        this.itemId = id;
        this.name = name;
        this.price = price;
        this.category = category;
    }

    public String getMenuItemId(){
        return this.itemId;
    }

    public String getMenuItemName(){
        return this.name;
    }

    public int getMenuItemPrice(){
        return this.price;
    }

    public MenuItemCategory getMenuItemCategory(){
        return this.category;
    }
}
