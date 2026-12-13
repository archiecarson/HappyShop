package ci553.happyshop.catalogue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

public class OrganisedTrolleyTest {

    private OrganisedTrolley trolley;

    @BeforeEach
    public void setUp() {
        trolley = new OrganisedTrolley();
    }

    @Test
    public void testNewTrolleyIsEmpty() {
        assertTrue(trolley.getProducts().isEmpty());
    }

    @Test
    public void testAddSingleProduct() {
        Product toaster = new Product("0003", "Toaster", "0003.jpg", 19.99, 99);
        trolley.addProduct(toaster);

        ArrayList<Product> items = trolley.getProducts();
        assertEquals(1, items.size());
        assertEquals("0003", items.get(0).getProductId());
        assertEquals(1, items.get(0).getOrderedQuantity());
    }

    @Test
    public void testAddDuplicateProductsMergesQuantities() {
        Product firstToaster = new Product("0003", "Toaster", "0003.jpg", 19.99, 99);
        Product secondToaster = new Product("0003", "Toaster", "0003.jpg", 19.99, 99);

        trolley.addProduct(firstToaster);
        trolley.addProduct(secondToaster);

        ArrayList<Product> items = trolley.getProducts();
        assertEquals(1, items.size(), "Duplicate product IDs should merge into a single entry");
        assertEquals(2, items.get(0).getOrderedQuantity());
    }

    @Test
    public void testProductsAreSortedByProductIdAscending() {
        Product usbDrive = new Product("0008", "USB2 Drive", "0008.jpg", 7.99, 50);
        Product watch = new Product("0004", "Watch", "0004.jpg", 29.99, 40);
        Product tv = new Product("0001", "40 inch TV", "0001.jpg", 269.00, 20);

        trolley.addProduct(usbDrive);
        trolley.addProduct(watch);
        trolley.addProduct(tv);

        ArrayList<Product> items = trolley.getProducts();
        assertEquals(3, items.size());
        assertEquals("0001", items.get(0).getProductId());
        assertEquals("0004", items.get(1).getProductId());
        assertEquals("0008", items.get(2).getProductId());
    }

    @Test
    public void testClearEmptiesTrolley() {
        trolley.addProduct(new Product("0004", "Watch", "0004.jpg", 29.99, 40));
        trolley.addProduct(new Product("0008", "USB2 Drive", "0008.jpg", 7.99, 50));

        trolley.clear();

        assertTrue(trolley.getProducts().isEmpty());
    }

    @Test
    public void testPolymorphicBehaviourViaTrolleySupertype() {
        // Check thatTrolley and OrganisedTrolley behave properly when stored as a parent Trolley type
        Trolley baseTrolley = new Trolley();
        Trolley organisedTrolley = new OrganisedTrolley();

        Product usb1 = new Product("0008", "USB2 Drive", "0008.jpg", 7.99, 50);
        Product tv = new Product("0001", "40 inch TV", "0001.jpg", 269.00, 20);
        Product usb2 = new Product("0008", "USB2 Drive", "0008.jpg", 7.99, 50);

        baseTrolley.addProduct(usb1);
        baseTrolley.addProduct(tv);
        baseTrolley.addProduct(usb2);

        organisedTrolley.addProduct(usb1);
        organisedTrolley.addProduct(tv);
        organisedTrolley.addProduct(usb2);

        // Trolley keeps duplicates in order
        assertEquals(3, baseTrolley.getProducts().size());
        assertEquals("0008", baseTrolley.getProducts().get(0).getProductId());

        // OrganisedTrolley merges duplicates and sorts by ID even through a Trolley variable
        assertEquals(2, organisedTrolley.getProducts().size());
        assertEquals("0001", organisedTrolley.getProducts().get(0).getProductId());
        assertEquals("0008", organisedTrolley.getProducts().get(1).getProductId());
        assertEquals(2, organisedTrolley.getProducts().get(1).getOrderedQuantity());

        // Make sure clear() still empties both trolleys
        baseTrolley.clear();
        organisedTrolley.clear();
        assertTrue(baseTrolley.getProducts().isEmpty());
        assertTrue(organisedTrolley.getProducts().isEmpty());
    }
}