package com.mycompany.budgetapp;

import com.mycompany.budgetapp.service.BudgetItem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BudgetItemTest {

    @Test
    @DisplayName("BudgetItem stores name, amount, and date correctly")
    void testBudgetItemStoresFields() {
        
        BudgetItem item = new BudgetItem("Food", 12.50f, "2025-02-20");

        
        assertEquals("Food", item.getName());
        assertEquals(12.50f, item.getAmount());
        assertEquals("2025-02-20", item.getDate());
    }

    @Test
    @DisplayName("BudgetItem toString returns readable user-friendly text")
    void testToStringReadable() {
        
        BudgetItem item = new BudgetItem("Rent", 500f, "2025-02-19");

        
        String text = item.toString();

       
        assertTrue(text.contains("Rent"));
        assertTrue(text.contains("500"));
    }
}
