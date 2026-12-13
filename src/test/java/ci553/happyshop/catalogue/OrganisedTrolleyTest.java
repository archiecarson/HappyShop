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
}