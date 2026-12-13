package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.exception.ExcessiveOrderQuantityException; //importing the exceptions
import ci553.happyshop.catalogue.exception.UnderMinimumPaymentException;  //importing the exceptions
import ci553.happyshop.catalogue.Order;
import ci553.happyshop.catalogue.Product;
import ci553.happyshop.catalogue.Trolley;
import ci553.happyshop.storageAccess.DatabaseRW;
import ci553.happyshop.orderManagement.OrderHub;
import ci553.happyshop.utility.StorageLocation;
import ci553.happyshop.utility.ProductListFormatter;
import ci553.happyshop.catalogue.OrganisedTrolley;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

// This class includes TODO comments in addToTrolley() and checkout()
// indicating possible extension ideas to explore.
public class CustomerModel {
    public CustomerView cusView; //part of MVC
    private DatabaseRW databaseRW; //Interface type, not specific implementation
    //Benefits: Flexibility: Easily change the database implementation.

    // CHANGE: Removed eager `new RemoveProductNotifier()` instantiation here so headless JUnit tests
    // do not crash when JavaFX is not started.
    private RemoveProductNotifier notifier;
    private Product searchResult = null; // product found from search
    private Trolley trolley = new OrganisedTrolley();

    // Data passed to CustomerView for UI updates (including search, trolley and receipt page)
    private String searchResultImageName = "imageHolder.jpg";
    // Image file name representing the current search result.
    // - Product image if a product is found
    // - Default placeholder image otherwise
    private String searchResultProductText = "No product has been searched yet";
    // Textual representation of the product from the search result.
    // - Shows product details (e.g. "0001, 40-inch TV, ...") if found
    // - Otherwise shows a status message
    private String trolleyContentsText = "";
    // Textual representation of current trolley contents,
    // used for display in the Trolley page
    private String receiptContentsText = "";
    // Textual representation of the generated receipt after checkout,
    // used for display in the Receipt page

    // Dependency Injection via constructor
    public CustomerModel(DatabaseRW databaseRW) {
        this.databaseRW = databaseRW;
    }

    // CHANGE: Only initialize RemoveProductNotifier on the JavaFX Application Thread
    // so headless JUnit tests (including those using a mocked CustomerView) return null safely
    // instead of crashing when showRemovalMsg() or closeNotifierWindow() is called.
    private RemoveProductNotifier getNotifier() {
        try {
            if (!javafx.application.Platform.isFxApplicationThread()) {
                return null;
            }
            if (notifier == null && cusView != null) {
                notifier = new RemoveProductNotifier();
                notifier.cusView = this.cusView;
            }
            return notifier;
        } catch (Throwable e) {
            // Safely ignore JavaFX toolkit errors during headless unit testing
            return null;
        }
    }

    //SELECT productID, description, image, unitPrice,inStock quantity
    void search() {
        // CHANGE: Safely link the view to the notifier only if JavaFX/UI is active
        RemoveProductNotifier activeNotifier = getNotifier();
        if (activeNotifier != null) {
            activeNotifier.cusView = this.cusView;
        }

        String productId = cusView.tfId.getText().trim();
        if (!productId.isEmpty()) {
            searchResult = databaseRW.searchProductById(productId); //search database
            if (searchResult != null && searchResult.getStockQuantity() > 0) {
                double unitPrice = searchResult.getUnitPrice();
                String description = searchResult.getProductDescription();
                int stock = searchResult.getStockQuantity();

                String baseInfo = String.format("Product_Id: %s\n%s,\nPrice: £%.2f", productId, description, unitPrice);
                String quantityInfo = stock < 100 ? String.format("\n%d units left.", stock) : "";
                searchResultProductText = baseInfo + quantityInfo;
                System.out.println(searchResultProductText);
            } else {
                searchResult = null;
                searchResultProductText = "No Product was found with ID " + productId;
                System.out.println("No Product was found with ID " + productId);
            }
        } else {
            searchResult = null;
            searchResultProductText = "Please type ProductID";
            System.out.println("Please type ProductID.");
        }
        updateView();
    }

    void addToTrolley() {
        if (searchResult != null) {
            // Add the selected product to the trolley.
            // Currently this simply appends the product to the end of the list.
            // TODO: Improve the organisation of the trolley (see class Trolley).
            trolley.addProduct(searchResult);
            // Build a formatted string so the trolley contents can be displayed in the UI
            trolleyContentsText = ProductListFormatter.buildString(trolley.getProducts());
        } else {
            searchResultProductText = "Please search and get an available product before adding to trolley";
            System.out.println("must search and get an available product before add to trolley");
        }
        receiptContentsText = ""; // Clear receipt to switch back to trolleyPage (receipt shows only when not empty)
        updateView();
    }

    public void checkOut() {
        if (!trolley.getProducts().isEmpty()) {

            try {
                // 1. Run the validation checks BEFORE attempting to buy anything
                validateTrolley(trolley);

                // Group the products in the trolley by productId to optimize stock checking
                ArrayList<Product> groupedProducts = groupProductsById(trolley.getProducts());
                ArrayList<Product> insufficientProducts = databaseRW.purchaseStocks(groupedProducts);

                if (insufficientProducts.isEmpty()) { // If stock is sufficient for all products
                    //get OrderHub and tell it to make a new Order
                    OrderHub orderHub = OrderHub.getOrderHub();
                    Order theOrder = orderHub.newOrder(trolley.getProducts());
                    trolley.clear();

                    // CHANGE: Guard closeNotifierWindow() so headless JUnit tests do not crash
                    RemoveProductNotifier activeNotifier = getNotifier();
                    if (activeNotifier != null) {
                        activeNotifier.closeNotifierWindow(); // closes error window
                    }

                    trolleyContentsText = "";
                    searchResult = null;
                    searchResultProductText = "Thank you for shopping with us.";
                    receiptContentsText = String.format(
                            "Order_ID: %s\nOrdered_Date_Time: %s\n%s",
                            theOrder.getOrderId(),
                            theOrder.getOrderedDateTime(),
                            ProductListFormatter.buildString(theOrder.getProductList())
                    );
                    System.out.println(receiptContentsText);
                } else { // Some products have insufficient stock
                    StringBuilder errorMsg = new StringBuilder();
                    for (Product p : insufficientProducts) {
                        errorMsg.append("\u2022 " + p.getProductId()).append(", ")
                                .append(p.getProductDescription()).append(" (Only ")
                                .append(p.getStockQuantity()).append(" available, ")
                                .append(p.getOrderedQuantity()).append(" requested)\n");
                    }
                    searchResult = null;

                    // Remove products with insufficient stock from the trolley
                    for (Product insufficient : insufficientProducts) {
                        trolley.getProducts().removeIf(item -> item.getProductId().equals(insufficient.getProductId()));
                    }

                    // CHANGE: Guard showRemovalMsg() so headless JUnit tests do not crash when stock is low
                    RemoveProductNotifier activeNotifier = getNotifier();
                    if (activeNotifier != null) {
                        activeNotifier.showRemovalMsg("Checkout failed due to insufficient stock:\n" + errorMsg.toString());
                    }

                    // Update the trolley display text
                    trolleyContentsText = ProductListFormatter.buildString(trolley.getProducts());

                    System.out.println("stock is not enough. Insufficient items removed.");
                }

            } catch (UnderMinimumPaymentException | ExcessiveOrderQuantityException e) {
                // 2. Catch the custom exceptions and display them in the popup UI
                // CHANGE: Guard showRemovalMsg() so headless JUnit tests do not crash when validation blocks checkout
                RemoveProductNotifier activeNotifier = getNotifier();
                if (activeNotifier != null) {
                    activeNotifier.showRemovalMsg("Checkout Blocked:\n" + e.getMessage());
                }
                System.out.println(e.getMessage());
            }

        } else {
            trolleyContentsText = "Your trolley is empty";
            System.out.println("Your trolley is empty");
        }
        updateView();
    }

    /**
     * Groups products by their productId to optimize database queries and updates.
     * By grouping products, we can check the stock for a given `productId` once, rather than repeatedly
     */
    private ArrayList<Product> groupProductsById(ArrayList<Product> proList) {
        Map<String, Product> grouped = new HashMap<>();
        for (Product p : proList) {
            String id = p.getProductId();
            if (grouped.containsKey(id)) {
                Product existing = grouped.get(id);
                existing.setOrderedQuantity(existing.getOrderedQuantity() + p.getOrderedQuantity());
            } else {
                // Make a shallow copy to avoid modifying the original
                grouped.put(id, new Product(p.getProductId(), p.getProductDescription(),
                        p.getProductImageName(), p.getUnitPrice(), p.getOrderedQuantity(), p.getStockQuantity()));
            }
        }
        return new ArrayList<>(grouped.values());
    }

    /**
     * Checks the trolley against the shop's business rules before checkout.
     * Throws custom runtime exceptions if rules are violated.
     */
    private void validateTrolley(Trolley trolley) {
        double totalPrice = 0.0;

        for (Product p : trolley.getProducts()) {
            // Check Rule 1: Maximum quantity limit (50)
            if (p.getOrderedQuantity() > 50) {
                throw new ExcessiveOrderQuantityException(
                        "You cannot buy more than 50 of a single item"
                                + p.getOrderedQuantity() + " units of " + p.getProductDescription() + "."
                );
            }

            // Add this product's cost to the total price
            totalPrice += (p.getUnitPrice() * p.getOrderedQuantity());
        }

        // TEMPORARY TEST OVERRIDE to add an item under £5
        //totalPrice = 2.50;

        // Check Rule 2: Minimum payment limit (£5)
        if (totalPrice < 5.0) {
            throw new UnderMinimumPaymentException(
                    String.format("Minimum order is £5.00. Your current total is only £%.2f.", totalPrice)
            );
        }
    }

    void cancel() {
        trolley.clear();
        trolleyContentsText = "";

        // closeNotifierWindow() so JUnit tests do not crash
        RemoveProductNotifier activeNotifier = getNotifier();
        if (activeNotifier != null) {
            activeNotifier.closeNotifierWindow(); // Closes the popup if the user cancels
        }

        updateView();
    }

    void closeReceipt() {
        receiptContentsText = "";
    }

    void updateView() {
        if (searchResult != null) {
            searchResultImageName = searchResult.getProductImageName();
            String relativeImageUrl = StorageLocation.imageFolder + searchResultImageName; //relative file path, eg images/0001.jpg
            // Get the full absolute path to the image
            Path imageFullPath = Paths.get(relativeImageUrl).toAbsolutePath();
            searchResultImageName = imageFullPath.toUri().toString(); //get the image full Uri then convert to String
            System.out.println("Image absolute path: " + imageFullPath); // Debugging to ensure path is correct
        } else {
            searchResultImageName = "imageHolder.jpg";
        }
        // CHANGE: Added null check so headless unit tests without a CustomerView do not throw NullPointerException
        if (cusView != null) {
            cusView.update(searchResultImageName, searchResultProductText, trolleyContentsText, receiptContentsText);
        }
    }
    // extra notes:
    //Path.toUri(): Converts a Path object (a file or a directory path) to a URI object.
    //File.toURI(): Converts a File object (a file on the filesystem) to a URI object

    //for test
    public Trolley getTrolley() {
        return trolley;
    }
}