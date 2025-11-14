package com.mycompany.budgetapp;

import com.mycompany.budgetapp.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BudgetManagerTest {

    private BudgetManager manager;

    @BeforeEach
    void setUp() {
        manager = new BudgetManager(new DequeDataStore());
    }

    @Test
    @DisplayName("BudgetManager adds items which appear in the datastore")
    void testAddItems() {

        BudgetItem item = new BudgetItem("Groceries", 30f, "2025-02-18");


        manager.addItem(item);


        assertEquals(1, manager.getAllItems().size());
        assertEquals("Groceries", manager.getAllItems().getFirst().getName());
    }

    @Test
    @DisplayName("Search by category returns matching items only")
    void testSearchByCategory() {

        manager.addItem(new BudgetItem("Food", 10f, "2025-02-18"));
        manager.addItem(new BudgetItem("Bills", 20f, "2025-02-18"));
        manager.addItem(new BudgetItem("Food", 30f, "2025-02-19"));


        List<BudgetItem> results = manager.searchByCategory("Food");


        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(i -> i.getName().equalsIgnoreCase("Food")));
    }

    @Test
    @DisplayName("Search by date range returns correct items")
    void testSearchByDateRange() {

        manager.addItem(new BudgetItem("Food", 10f, "2025-02-10"));
        manager.addItem(new BudgetItem("Bills", 20f, "2025-02-15"));
        manager.addItem(new BudgetItem("Snacks", 5f, "2025-02-25"));


        List<BudgetItem> results = manager.searchByDateRange("2025-02-12", "2025-02-20");


        assertEquals(1, results.size());
        assertEquals("Bills", results.get(0).getName());
    }
}
