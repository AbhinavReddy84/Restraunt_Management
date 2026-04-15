package restaurant.model;

import java.io.Serializable;

public class MenuItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private int          itemId;
    private String       name;
    private double       price;
    private FoodCategory category;
    private boolean      isVeg;
    private int          stock;
    private String       imageName;

    public MenuItem(int itemId, String name, double price, FoodCategory category, boolean isVeg, int stock, String imageName) {
        this.itemId    = itemId;
        this.name      = name;
        this.price     = price;
        this.category  = category;
        this.isVeg     = isVeg;
        this.stock     = stock;
        this.imageName = imageName;
    }

    public MenuItem(int itemId, String name, double price, FoodCategory category, boolean isVeg) {
        this(itemId, name, price, category, isVeg, 20, null);
    }

    public MenuItem(int itemId, String name, double price, FoodCategory category) {
        this(itemId, name, price, category, category.isVegCategory(), 20, null);
    }

    public MenuItem(String name, double price, FoodCategory category) {
        this(0, name, price, category, category.isVegCategory(), 20, null);
    }

    public synchronized boolean decrementStock() {
        if (stock > 0) { stock--; return true; }
        return false;
    }

    public synchronized void incrementStock() { stock++; }

    public int     getItemId()                 { return itemId; }
    public void    setItemId(int id)           { this.itemId = id; }
    public String  getName()                   { return name; }
    public void    setName(String n)           { this.name = n; }
    public double  getPrice()                  { return price; }
    public void    setPrice(double p)          { this.price = p; }
    public FoodCategory getCategory()          { return category; }
    public void    setCategory(FoodCategory c) { this.category = c; }
    public boolean isVeg()                     { return isVeg; }
    public void    setVeg(boolean v)           { this.isVeg = v; }
    public int     getStock()                  { return stock; }
    public void    setStock(int s)             { this.stock = s; }
    public String  getImageName()              { return imageName; }
    public void    setImageName(String img)    { this.imageName = img; }
    public boolean isAvailable()               { return stock > 0; }

    @Override
    public String toString() {
        return String.format("[%d] %s %-20s %-18s Rs.%.2f  Stock:%d",
                itemId, isVeg ? "[V]" : "[N]", name, category.getDisplayName(), price, stock);
    }
}
