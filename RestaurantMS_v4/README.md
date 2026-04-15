# Restaurant Management System - B.Tech OSDL Lab Project

## Project Structure

```
RestaurantMS/
├── pom.xml                          ← Maven build file (manages JavaFX dependencies)
├── README.md
└── src/
    ├── module-info.java             ← Java module declaration for JavaFX
    └── restaurant/
        ├── model/
        │   ├── FoodCategory.java    ← Enum for food categories
        │   ├── Person.java          ← Abstract base class
        │   ├── Customer.java        ← Extends Person (Inheritance)
        │   ├── MenuItem.java        ← Food item with Serializable
        │   └── Order.java           ← Order model with ArrayList
        ├── service/
        │   ├── MenuService.java     ← Menu CRUD, Collections (ArrayList, HashMap, Iterator)
        │   └── OrderService.java    ← Order management, Generics (Pair<K,V>)
        ├── thread/
        │   ├── OrderPreparationThread.java ← Implements Runnable + synchronized block
        │   └── BillingThread.java          ← Extends Thread + synchronized method
        ├── util/
        │   ├── Pair.java            ← Generic class Pair<K, V>
        │   └── FileHandler.java     ← File I/O + Serialization/Deserialization
        └── gui/
            └── RestaurantApp.java   ← JavaFX main application window
```

---

## Concepts Used & Where

| Concept                        | File(s)                                           |
|-------------------------------|---------------------------------------------------|
| Encapsulation                  | MenuItem, Customer, Order (private fields + getters/setters) |
| Inheritance                    | Customer extends Person                           |
| Polymorphism                   | Person.getDetails() overridden in Customer        |
| Abstraction                    | Person is abstract with abstract method           |
| Constructor Overloading        | MenuItem (2 constructors), Customer (2 constructors) |
| Enum                           | FoodCategory.java                                 |
| Wrapper Classes / Autoboxing   | Order.java (Integer orderId, auto-boxing/unboxing) |
| Multithreading (Runnable)      | OrderPreparationThread implements Runnable         |
| Multithreading (Thread)        | BillingThread extends Thread                      |
| Synchronization                | synchronized block in OrderPreparationThread      |
|                                | synchronized method in BillingThread              |
| File Handling                  | FileHandler (FileWriter, FileReader, BufferedWriter) |
| Serialization                  | FileHandler (ObjectOutputStream / ObjectInputStream) |
| Generics                       | Pair<K,V> class, used in OrderService             |
| Collections - ArrayList        | MenuService, OrderService, Order                  |
| Collections - HashMap          | MenuService (categoryMap)                         |
| Collections - Iterator         | MenuService.getItemById()                         |
| Sorting (Comparator)           | MenuService.getItemsSortedByPrice()               |
| JavaFX GUI                     | RestaurantApp.java (Tabs, Buttons, TextFields, Labels) |

---

## How to Run

### Prerequisites
- Java 17 or higher (JDK)
- Maven installed (or use Maven wrapper)
- Internet connection (first run, to download JavaFX via Maven)

### Steps

#### Option 1: Using Maven (Recommended)
```bash
# Navigate to project folder
cd RestaurantMS

# Run the application
mvn javafx:run
```

#### Option 2: Using an IDE (IntelliJ IDEA / Eclipse)
1. Open the `RestaurantMS` folder as a Maven project
2. Let the IDE download dependencies (JavaFX)
3. Run `RestaurantApp.java` directly

#### Option 3: Manual Compile (with JavaFX SDK downloaded separately)
```bash
# Download JavaFX SDK from: https://gluonhq.com/products/javafx/
# Example with JavaFX SDK at /path/to/javafx-sdk-21

javac --module-path /path/to/javafx-sdk-21/lib \
      --add-modules javafx.controls \
      -d out \
      src/module-info.java \
      src/restaurant/model/*.java \
      src/restaurant/util/*.java \
      src/restaurant/service/*.java \
      src/restaurant/thread/*.java \
      src/restaurant/gui/*.java

java --module-path /path/to/javafx-sdk-21/lib:out \
     --add-modules javafx.controls \
     -m restaurant.management/restaurant.gui.RestaurantApp
```

---

## How to Use the Application

### Tab 1: Menu Management
- View the pre-loaded menu items with IDs
- Enter item name, price, select category, click **Add Item**
- Click **Refresh Menu** to update the display

### Tab 2: Place Order
- Enter customer name, phone, and table number
- Type an Item ID (from Menu tab) and click **Add to Order**
- Add as many items as needed
- Click **Place Order & Start Preparation**
  - This saves the order to file
  - Starts a **Kitchen Thread** (Runnable) for preparation simulation
  - Starts a **Billing Thread** (Thread) after 3 seconds

### Tab 3: View Orders
- **View Active Orders** → shows all orders in memory
- **Load Orders from File** → reads `orders_log.txt` (FileReader)

---

## Output Files Generated
- `orders_log.txt` → Human-readable bill receipts (FileWriter/FileReader)
- `orders_data.ser` → Serialized order objects (ObjectOutputStream/ObjectInputStream)

---

## Viva Questions & Answers

**Q: What is the difference between extends Thread and implements Runnable?**
A: BillingThread extends Thread (can't extend any other class). OrderPreparationThread implements Runnable (more flexible, can extend another class).

**Q: What is synchronization and why is it needed?**
A: Prevents race conditions when multiple threads access shared data. Used with `synchronized` keyword on methods or blocks.

**Q: What is serialization?**
A: Converting an object to a byte stream to save to a file. Deserialization is the reverse. Classes must implement `Serializable`.

**Q: How is generics used here?**
A: `Pair<K, V>` is a generic class that works with any types. Example: `Pair<Integer, String>` stores order ID and customer name.

**Q: What is autoboxing?**
A: Automatic conversion from primitive to wrapper class. Example: `int id = 5; Integer wrappedId = id;` — Java auto-boxes the int.
