package com.mycompany.budgetapp.service;

import java.util.List;

public interface DataStoreService{
    void pushItem(BudgetItem item);
    BudgetItem pollItem();
    List<BudgetItem> getAllItems();
    void saveToJson(String filename);

    int loadItems();
}

