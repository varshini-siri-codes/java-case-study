import java.util.*; 
import java.sql.*; 
import java.time.LocalDateTime; 
// 1. Parent class: Product 
class Product { 
private int productID; 
private String name; 
private double price; 
private String category; 
Product(int id, String name, double price, String category) { 
this.productID = id; 
this.name = name; 
this.price = price; 
this.category = category; 
} 
public int getProductID() { 
return productID; 
} 
public String getName() { 
return name; 
} 
public double getPrice() { 
return price; 
} 
public String getCategory() { 
return category; 
} 
public double getDiscountRate() { 
return 0.0; 
} 
public double getDiscountedPrice() { 
return price - (price * getDiscountRate()); 
} 
public void display() { 
System.out.printf("%-5d %-20s %-12s Rs. %.2f%n", 
productID, name, category, price); 
} 
@Override 
public boolean equals(Object obj) { 
if (this == obj) 
return true 
if (!(obj instanceof Product)) 
return false; 
Product other = (Product) obj; 
return productID == other.productID; 
} 
@Override 
public int hashCode() { 
return Integer.hashCode(productID); 
} 
} 
// 2. Child class: ElectronicItem 
class ElectronicItem extends Product { 
ElectronicItem(int id, String name, double price) { 
super(id, name, price, "Electronics"); 
} 
@Override 
public double getDiscountRate() { 
return 0.05; 
} 
} 
// 3. Child class: ClothingIte 
class ClothingItem extends Product { 
ClothingItem(int id, String name, double price) { 
super(id, name, price, "Clothing"); 
} 
@Override 
public double getDiscountRate() { 
return 0.10; 
} 
} 
// 4. CartLine class 
class CartLine { 
private Product product; 
private int quantity; 
CartLine(Product product, int quantity) { 
this.product = product; 
this.quantity = quantity; 
} 
public Product getProduct() { 
return product; 
} 
public int getQuantity() { 
return quantity; 
public double getSubtotal() { 
return product.getPrice() * quantity; 
} 
public double getDiscount() { 
return getSubtotal() * product.getDiscountRate(); 
} 
public double getLineTotal() { 
return getSubtotal() - getDiscount(); 
} 
} 
// 5. Cart class using HashMap 
class Cart { 
private HashMap<Product, Integer> items = new HashMap<>(); 
public void addProduct(Product product, int quantity) { 
if (quantity <= 0) { 
System.out.println("Quantity must be greater than zero."); 
return; 
} 
int oldQuantity = items.getOrDefault(product, 0); 
items.put(product, oldQuantity + quantity); 
System.out.println("Product added to cart."); 
} 
public void removeProduct(Product product) { 
if (items.remove(product) != null) 
System.out.println("Product removed from cart."); 
else 
System.out.println("Product is not in the cart."); 
} 
public boolean isEmpty() { 
return items.isEmpty(); 
} 
public ArrayList<CartLine> getCartLines() { 
ArrayList<CartLine> lines = new ArrayList<>(); 
for (Map.Entry<Product, Integer> entry : items.entrySet()) { 
lines.add(new CartLine(entry.getKey(), entry.getValue())); 
} 
return lines; 
} 
public double getTotal() { 
double total = 0; 
for (CartLine line : getCartLines()) { 
total += line.getLineTotal(); 
} 
return total; 
} 
public void displayCart() { 
if (isEmpty()) { 
System.out.println("Your cart is empty."); 
return; 
} 
System.out.println("\n--------- SHOPPING CART ---------"); 
for (CartLine line : getCartLines()) { 
Product p = line.getProduct(); 
System.out.println(p.getName() + 
" | Qty: " + line.getQuantity() + 
" | Price: Rs. " + 
String.format("%.2f", line.getLineTotal())); 
} 
System.out.printf("Total after discount: Rs. %.2f%n", getTotal()); 
} 
public void clear() { 
items.clear(); 
} 
} 
// 6. Order class 
class Order { 
private int orderID; 
private String customerName; 
private ArrayList<CartLine> items; 
private double totalAmount; 
private String paymentStatus; 
Order(int id, String customerName, ArrayList<CartLine> items) { 
this.orderID = id; 
this.customerName = customerName; 
this.items = new ArrayList<>(items); 
this.totalAmount = 0; 
for (CartLine line : items) { 
this.totalAmount += line.getLineTotal(); 
} 
this.paymentStatus = "PAID"; 
} 
public int getOrderID() { 
return orderID; 
} 
public String getCustomerName() { 
return customerName; 
} 
public ArrayList<CartLine> getItems() { 
return items; 
} 
public double getTotalAmount() { 
return totalAmount; 
} 
public String getPaymentStatus() { 
return paymentStatus; 
} 
} 
// 7. Database class using JDBC 
class Database { 
private Connection con;
Database() { 
try { 
Class.forName("com.mysql.cj.jdbc.Driver"); 
con = DriverManager.getConnection( 
"jdbc:mysql://localhost:3306/ECommerceDB", 
"root", 
"YOUR_MYSQL_PASSWORD"); 
System.out.println("Database connected successfully."); 
} catch (Exception e) { 
System.out.println("Database connection failed: " 
+ e.getMessage()); 
} 
} 
public void saveOrder(Order order) { 
if (con == null) { 
System.out.println("Order was not saved: database unavailable."); 
return; 
} 
String orderSQL = 
"INSERT INTO orders(customerName, orderDate, totalAmount, paymentStatus) " 
+ "VALUES (?, ?, ?, ?)"; 
String itemSQL = 
"INSERT INTO order_items(orderID, productID, productName, " 
+ "category, quantity, unitPrice, discountRate, lineTotal) " 
+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?)"; 
try { 
con.setAutoCommit(false); 
int generatedOrderID; 
// Insert order details 
try (PreparedStatement ps = con.prepareStatement( 
orderSQL, Statement.RETURN_GENERATED_KEYS)) { 
ps.setString(1, order.getCustomerName()); 
ps.setTimestamp(2, 
Timestamp.valueOf(LocalDateTime.now())); 
ps.setDouble(3, order.getTotalAmount()); 
ps.setString(4, order.getPaymentStatus()); 
ps.executeUpdate(); 
try (ResultSet keys = ps.getGeneratedKeys()) { 
if (!keys.next()) 
throw new SQLException("Order ID was not generated."); 
generatedOrderID = keys.getInt(1); 
} 
} 
// Insert purchased products 
try (PreparedStatement ps = con.prepareStatement(itemSQL)) {  
for (CartLine line : order.getItems()) { 
Product p = line.getProduct(); 
ps.setInt(1, generatedOrderID); 
ps.setInt(2, p.getProductID()); 
ps.setString(3, p.getName()); 
ps.setString(4, p.getCategory()); 
ps.setInt(5, line.getQuantity()); 
ps.setDouble(6, p.getPrice()); 
ps.setDouble(7, p.getDiscountRate()); 
ps.setDouble(8, line.getLineTotal()); 
ps.addBatch(); 
} 
ps.executeBatch(); 
} 
con.commit(); 
System.out.println("Order saved successfully. Database Order ID: " 
+ generatedOrderID); 
} catch (SQLException e) { 
try { 
con.rollback(); 
} catch (SQLException ex) { 
System.out.println("Rollback failed: " + ex.getMessage()); 
} 
System.out.println("Unable to save order: " + e.getMessage()); 
} finally { 
try { 
con.setAutoCommit(true); 
} catch (SQLException e) { 
System.out.println(e.getMessage()); 
}  
} 
} 
// Retrieve saved orders 
public void retrieveOrders() { 
if (con == null) 
return; 
String sql = "SELECT orderID, customerName, orderDate, " 
+ "totalAmount, paymentStatus FROM orders ORDER BY orderID"; 
try (PreparedStatement ps = con.prepareStatement(sql); 
ResultSet rs = ps.executeQuery()) { 
System.out.println("\n------ SAVED ORDERS ------"); 
while (rs.next()) { 
System.out.println( 
"Order ID: " + rs.getInt("orderID") 
+ " | Customer: " + rs.getString("customerName") 
+ " | Total: Rs. " + rs.getDouble("totalAmount") 
+ " | Status: " + rs.getString("paymentStatus")); 
} 
} catch (SQLException e) { 
System.out.println("Retrieval error: " + e.getMessage()); 
} 
} 
public void close() { 
try { 
if (con != null) 
con.close(); 
} catch (SQLException e) { 
System.out.println(e.getMessage()); 
} 
} 
} 
// 8. Main class: ECommerceSystem 
public class ECommerceSystem { 
private static ArrayList<Product> catalogue = new ArrayList<>(); 
private static Cart cart = new Cart(); 
// Load products 
private static void loadProducts() { 
catalogue.add(new ElectronicItem(101, "Headphones", 2000)); 
catalogue.add(new ElectronicItem(102, "Keyboard", 1500)); 
catalogue.add(new ClothingItem(201, "T-Shirt", 800)); 
catalogue.add(new ClothingItem(202, "Jeans", 1800)); 
} 
// Display products 
private static void displayProducts() { 
System.out.println("\n----------- PRODUCTS -----------"); 
System.out.printf("%-5s %-20s %-12s %s%n", 
"ID", "Name", "Category", "Price"); 
for (Product p : catalogue) { 
p.display(); 
} 
} 
// Find product using ID 
private static Product findProduct(int id) { 
for (Product p : catalogue) { 
if (p.getProductID() == id) 
return p; 
} 
return null; 
} 
// Payment processing 
private static boolean processPayment(double amount, Scanner sc) { 
System.out.printf("Amount to pay: Rs. %.2f%n", amount) 
System.out.print("Confirm payment? (yes/no): "); 
String choice = sc.nextLine().trim(); 
if (choice.equalsIgnoreCase("yes")) { 
System.out.println("Payment successful (demo payment)."); 
return true; 
} 
System.out.println("Payment cancelled."); 
return false; 
} 
// Main method 
public static void main(String[] args) { 
Scanner sc = new Scanner(System.in); 
Database db = new Database(); 
loadProducts(); 
System.out.print("Enter customer name: "); 
String customerName = sc.nextLine(); 
boolean running = true; 
while (running) { 
System.out.println("\n===== E-COMMERCE SHOPPING CART ====="); 
System.out.println("1. View Products"); 
System.out.println("2. Add Product to Cart"); 
System.out.println("3. View Cart"); 
System.out.println("4. Remove Product from Cart"); 
System.out.println("5. Place Order / Checkout"); 
System.out.println("6. View Saved Orders"); 
System.out.println("7. Exit") 
System.out.print("Enter choice: "); 
int choice; 
try { 
choice = Integer.parseInt(sc.nextLine()); 
} catch (NumberFormatException e) { 
System.out.println("Enter a valid menu number."); 
continue; 
} 
switch (choice) { 
case 1: 
displayProducts(); 
break; 
case 2: 
displayProducts(); 
System.out.print("Enter product ID: "); 
int id = Integer.parseInt(sc.nextLine()); 
Product selected = findProduct(id); 
if (selected == null) { 
System.out.println("Invalid product ID."); 
break; 
} 
System.out.print("Enter quantity: "); 
int quantity = Integer.parseInt(sc.nextLine()) 
cart.addProduct(selected, quantity); 
break; 
case 3: 
cart.displayCart(); 
break; 
case 4: 
System.out.print("Enter product ID to remove: "); 
int removeID = Integer.parseInt(sc.nextLine()) 
Product removeProduct = findProduct(removeID); 
if (removeProduct != null) 
cart.removeProduct(removeProduct); 
else  
System.out.println("Invalid product ID."); 
                    break; 
 
                case 5: 
                    if (cart.isEmpty()) { 
                        System.out.println("Cart is empty. Add products first."); 
                        break; 
                    } 
                    cart.displayCart(); 
                    double amount = cart.getTotal(); 
                    if (processPayment(amount, sc)) { 
                        Order order = new Order( 
                                0, 
                                customerName, 
                                cart.getCartLines()); 
                       db.saveOrder(order); 
                        System.out.printf("Order total: Rs. %.2f%n", amount); 
                        cart.clear(); 
                    } 
                    break; 
                case 6: 
                    db.retrieveOrders(); 
                    break; 
                case 7: 
                    running = false; 
                    System.out.println("Thank you for shopping!"); 
                    break; 
                default: 
                    System.out.println("Invalid choice. Try again."); 
            } 
        } 
        db.close(); 
sc.close(); 
} 
}