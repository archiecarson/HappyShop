package ci553.happyshop.catalogue;

import ci553.happyshop.orderManagement.OrderState;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;

import static ci553.happyshop.orderManagement.OrderState.*;
import static org.junit.jupiter.api.Assertions.*;

public class OrderTest {

    @Test
    public void testOrderMetadataAndProductList() {
        Product p1 = new Product("0001", "Milk", "0001.jpg", 1.50, 100);
        Product p2 = new Product("0002", "Bread", "0002.jpg", 1.20, 100);
        p1.setOrderedQuantity(2);
        p2.setOrderedQuantity(1);

        ArrayList<Product> products = new ArrayList<>();
        products.add(p1);
        products.add(p2);

        Order order = new Order(101, Ordered, "2026-12-12 10:30:00", products);

        assertEquals(101, order.getOrderId());
        assertEquals(Ordered, order.getState());
        assertEquals("2026-12-12 10:30:00", order.getOrderedDateTime());
        assertEquals(2, order.getProductList().size());
    }

    @Test
    public void testOrderDetailsContainsMetadataAndProducts() {
        Product p1 = new Product("0001", "Milk", "0001.jpg", 1.50, 100);
        Product p2 = new Product("0002", "Bread", "0002.jpg", 1.20, 100);

        ArrayList<Product> products = new ArrayList<>();
        products.add(p1);
        products.add(p2);

        Order order = new Order(102, Ordered, "2026-12-12 11:00:00", products);
        String details = order.orderDetails();

        assertTrue(details.contains("102"));
        assertTrue(details.contains("Ordered"));
        assertTrue(details.contains("2026-12-12 11:00:00"));
        assertTrue(details.contains("Milk"));
        assertTrue(details.contains("Bread"));
    }

    @Test
    public void testSetStateUpdatesState() {
        ArrayList<Product> products = new ArrayList<>();
        products.add(new Product("0001", "Milk", "0001.jpg", 1.50, 100));

        Order order = new Order(103, Ordered, "2026-12-12 11:15:00", products);
        order.setState(OrderState.Progressing);

        assertEquals(OrderState.Progressing, order.getState());
    }
}