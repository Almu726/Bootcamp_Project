package com.mycompany.budgetapp;

import com.mycompany.budgetapp.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DequeDataStoreTest {

    private DequeDataStore datastore;

    @BeforeEach
    void setUp() {
        datastore = new DequeDataStore();
    }

    @Test
    @DisplayName("pushItem stores items and getAllItems returns them")
    void testPushAndGetAll() {

        BudgetItem a = new BudgetItem("Food", 10f, "2025-02-20");
        BudgetItem b = new BudgetItem("Bills", 20f, "2025-02-21");


        datastore.pushItem(a);
        datastore.pushItem(b);

        List<BudgetItem> items = datastore.getAllItems();


        assertEquals(2, items.size());
        assertTrue(items.contains(a));
        assertTrue(items.contains(b));
    }

    @Test
    @DisplayName("pollItem removes items in FIFO order (user-visible behaviour)")
    void testPollItem() {

        BudgetItem a = new BudgetItem("Train", 5f, "2025-02-20");
        BudgetItem b = new BudgetItem("Coffee", 3f, "2025-02-21");
        datastore.pushItem(a);
        datastore.pushItem(b);


        assertEquals(a, datastore.pollItem());
        assertEquals(b, datastore.pollItem());
        assertNull(datastore.pollItem()); // empty
    }
}
