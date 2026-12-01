package assignment3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Restaurant {
    
    private String name;

    private Map<String, MenuItem> menu;

    public Restaurant(String name){
        this.name = name;
        this.menu = new HashMap<String,MenuItem>();
    }

    public String getRestaurantName(){
        return this.name;
    }

    // no setter for name as we are not gonna change it.

    public String addMenuItem(MenuItem item){
        // here we can assume that the item is valid
        String itemId = item.getMenuItemId();

        // check for duplicates
        if(menu.containsKey(itemId)){
            return item.getMenuItemName() + " is already present in the menu";
        }

        menu.put(itemId, item);
        return "Successfully added " + item.getMenuItemName() + " to the menu";
    }

    public String removeMenuItem(String itemId){
        // check if the item is present in the menu and remove it
        MenuItem item = menu.get(itemId);

        if(item == null){
            return "Item with id " + itemId + " is not present in the menu";
        }

        menu.remove(itemId);
        return "Successfully removed " + item.getMenuItemName() + " from the menu";
    }

    public List<MenuItem> getMenu(){
        List<MenuItem> items = new ArrayList<>();

        for(MenuItem mi : menu.values()){
            items.add(mi);
        }

        return Collections.unmodifiableList(items);
    }

    public List<MenuItem> getMenuByCategory(MenuItemCategory category){
        List<MenuItem> items = new ArrayList<>();

        for(MenuItem mi : menu.values()){
            if(mi.getMenuItemCategory().equals(category)){
                items.add(mi);
            }
        }

        return Collections.unmodifiableList(items);
    }

    public boolean isMenuItemPresent(String itemId){
        return menu.containsKey(itemId);
    }
}
