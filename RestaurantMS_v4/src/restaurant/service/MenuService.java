package restaurant.service;

import restaurant.model.FoodCategory;
import restaurant.model.MenuItem;

import java.util.*;

public class MenuService {

    private final List<MenuItem>                    menuItems   = new ArrayList<>();
    private final Map<FoodCategory, List<MenuItem>> categoryMap = new HashMap<>();
    private int nextItemId = 1;

    public MenuService() {
        loadDefaultMenu();
    }

    private void loadDefaultMenu() {
        addItem("Samosa",             30.0,  FoodCategory.VEG_STARTER,     true,  25, "samosa.png");
        addItem("Paneer Tikka",      150.0,  FoodCategory.VEG_STARTER,     true,  15, "paneer_tikka.png");
        addItem("Veg Spring Roll",    90.0,  FoodCategory.VEG_STARTER,     true,  20, "spring_roll.png");
        addItem("Chicken Wings",     160.0,  FoodCategory.NON_VEG_STARTER, false, 18, "chicken_wings.png");
        addItem("Fish Amritsari",    180.0,  FoodCategory.NON_VEG_STARTER, false, 12, "fish.png");
        addItem("Dal Makhani",       200.0,  FoodCategory.VEG_MAIN,        true,  20, "dal_makhani.png");
        addItem("Veg Biryani",       220.0,  FoodCategory.VEG_MAIN,        true,  15, "veg_biryani.png");
        addItem("Palak Paneer",      240.0,  FoodCategory.VEG_MAIN,        true,  18, "palak_paneer.png");
        addItem("Butter Chicken",    280.0,  FoodCategory.NON_VEG_MAIN,    false, 20, "butter_chicken.png");
        addItem("Mutton Rogan Josh", 320.0,  FoodCategory.NON_VEG_MAIN,    false, 10, "rogan_josh.png");
        addItem("Chicken Biryani",   300.0,  FoodCategory.NON_VEG_MAIN,    false, 15, "chicken_biryani.png");
        addItem("Gulab Jamun",        60.0,  FoodCategory.DESSERT,         true,  30, "gulab_jamun.png");
        addItem("Ice Cream",          80.0,  FoodCategory.DESSERT,         true,  25, "ice_cream.png");
        addItem("Mango Lassi",        70.0,  FoodCategory.BEVERAGE,        true,  30, "lassi.png");
        addItem("Masala Chai",        30.0,  FoodCategory.BEVERAGE,        true,  50, "chai.png");
        addItem("French Fries",      100.0,  FoodCategory.SNACK,           true,  20, "fries.png");
    }

    public void addItem(String name, double price, FoodCategory category, boolean isVeg, int stock, String imageName) {
        if (name == null || name.trim().isEmpty())   throw new IllegalArgumentException("Item name cannot be empty.");
        if (price <= 0)                              throw new IllegalArgumentException("Price must be greater than 0.");
        if (stock < 0)                               throw new IllegalArgumentException("Stock cannot be negative.");

        MenuItem item = new MenuItem(nextItemId++, name.trim(), price, category, isVeg, stock, imageName);
        menuItems.add(item);
        categoryMap.computeIfAbsent(category, k -> new ArrayList<>()).add(item);
    }

    public void addItem(String name, double price, FoodCategory category, boolean isVeg) {
        addItem(name, price, category, isVeg, 20, null);
    }

    public synchronized boolean decrementStock(int itemId) {
        MenuItem item = getItemById(itemId);
        if (item == null) throw new IllegalArgumentException("Item ID " + itemId + " not found.");
        return item.decrementStock();
    }

    public List<MenuItem> getAllItems()    { return menuItems; }
    public int            getNextItemId() { return nextItemId; }

    public MenuItem getItemById(int id) {
        Iterator<MenuItem> it = menuItems.iterator();
        while (it.hasNext()) {
            MenuItem item = it.next();
            if (item.getItemId() == id) return item;
        }
        return null;
    }

    public List<MenuItem> getVegItems() {
        List<MenuItem> r = new ArrayList<>();
        for (MenuItem m : menuItems) if (m.isVeg()) r.add(m);
        return r;
    }

    public List<MenuItem> getNonVegItems() {
        List<MenuItem> r = new ArrayList<>();
        for (MenuItem m : menuItems) if (!m.isVeg()) r.add(m);
        return r;
    }

    public List<MenuItem> getAvailableItems() {
        List<MenuItem> r = new ArrayList<>();
        for (MenuItem m : menuItems) if (m.isAvailable()) r.add(m);
        return r;
    }

    public synchronized boolean removeItem(int itemId) {
        Iterator<MenuItem> it = menuItems.iterator();
        while (it.hasNext()) {
            MenuItem item = it.next();
            if (item.getItemId() == itemId) {
                it.remove();
                List<MenuItem> catList = categoryMap.get(item.getCategory());
                if (catList != null) catList.remove(item);
                return true;
            }
        }
        return false;
    }

    public List<MenuItem> getItemsSortedByPrice() {
        List<MenuItem> sorted = new ArrayList<>(menuItems);
        sorted.sort(Comparator.comparingDouble(MenuItem::getPrice));
        return sorted;
    }

    public String getMenuDisplay() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-4s %-3s %-22s %-18s %-8s %s\n", "ID", "T", "Name", "Category", "Price", "Stock"));
        sb.append("-".repeat(70)).append("\n");
        for (MenuItem item : menuItems) {
            String stockStr = item.isAvailable() ? String.valueOf(item.getStock()) : "OUT";
            sb.append(String.format("%-4d %-3s %-22s %-18s %-8.2f %s\n",
                    item.getItemId(),
                    item.isVeg() ? "[V]" : "[N]",
                    item.getName(),
                    item.getCategory().getDisplayName(),
                    item.getPrice(),
                    stockStr));
        }
        return sb.toString();
    }
}
