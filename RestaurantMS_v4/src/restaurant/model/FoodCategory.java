package restaurant.model;


public enum FoodCategory {
    VEG_STARTER("Veg Starter",         true),
    NON_VEG_STARTER("Non-Veg Starter", false),
    VEG_MAIN("Veg Main Course",        true),
    NON_VEG_MAIN("Non-Veg Main",       false),
    DESSERT("Dessert",                 true),
    BEVERAGE("Beverage",               true),
    SNACK("Snack",                     true);

    private final String displayName;
    private final boolean vegCategory;   // default veg-ness for the category

    FoodCategory(String displayName, boolean vegCategory) {
        this.displayName  = displayName;
        this.vegCategory  = vegCategory;
    }

    public String  getDisplayName() { return displayName; }
    public boolean isVegCategory()  { return vegCategory; }

    @Override
    public String toString() { return displayName; }
}
