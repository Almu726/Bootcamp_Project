package com.mycompany.budgetapp.service;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.*;

public class DequeDataStore implements DataStoreService {
    private final Deque<BudgetItem> items = new ArrayDeque<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void pushItem(BudgetItem item) {
        items.addLast(item);
    }

    @Override
    public BudgetItem pollItem() {
        return items.pollFirst();
    }

    @Override
    public List<BudgetItem> getAllItems() {
        return new ArrayList<>(items);
    }

    @Override
    public void saveToJson(String filename) {
        Map<String, Object> output = new LinkedHashMap<>();
        output.put("sortedBy", "none");
        output.put("items", getAllItems());

        try {
            objectMapper.writeValue(new File(filename), output);
            System.out.println("Saved to " + filename);
        } catch (IOException e) {
            System.err.println("Failed to save to " + filename);
            e.printStackTrace();
        }
    }

    @Override
    public int loadItems() {
        return 0;
    }

    public void sortItems(String criteria) {
        List<BudgetItem> list = getAllItems();

        switch (criteria.toLowerCase()) {
            case "amount":
                list.sort(Comparator.comparingDouble(BudgetItem::getAmount));
                break;
            case "name":
            case "category":
                list.sort(Comparator.comparing(BudgetItem::getName, String.CASE_INSENSITIVE_ORDER));
                break;
            case "date":

                list.sort(Comparator.comparing(BudgetItem::getDate, Comparator.nullsLast(String::compareTo)));
                break;
            default:
                System.out.println("Unknown sort criteria: " + criteria + ". No sorting performed.");
                return;
        }

        items.clear();
        items.addAll(list);
    }


    public void saveToJson(String filename, String sortedBy) {
        Map<String, Object> output = new LinkedHashMap<>();
        output.put("sortedBy", sortedBy == null ? "none" : sortedBy);
        output.put("items", getAllItems());

        try {
            objectMapper.writeValue(new File(filename), output);
            System.out.println("Saved to " + filename);
        } catch (IOException e) {
            System.err.println("Failed to save to " + filename);
            e.printStackTrace();
        }
    }


    public List<BudgetItem> searchByCategory(String category) {
        List<BudgetItem> results = new ArrayList<>();
        if (category == null || category.trim().isEmpty()) return results;
        String q = category.trim().toLowerCase();

        for (BudgetItem it : items) {
            if (it.getName() != null && it.getName().toLowerCase().contains(q)) {
                results.add(it);
            }
        }
        return results;
    }


    public List<BudgetItem> searchByDateRange(String startIso, String endIso) {
        List<BudgetItem> results = new ArrayList<>();
        if (startIso == null || endIso == null) return results;

        try {
            LocalDate start = LocalDate.parse(startIso);
            LocalDate end = LocalDate.parse(endIso);

            for (BudgetItem it : items) {
                String d = it.getDate();
                if (d == null) continue;
                try {
                    LocalDate dt = LocalDate.parse(d);
                    if ((dt.isEqual(start) || dt.isAfter(start)) &&
                            (dt.isEqual(end) || dt.isBefore(end))) {
                        results.add(it);
                    }
                } catch (DateTimeParseException ex) {

                }
            }
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date range provided. Use format YYYY-MM-DD.");
            return results;
        }

        return results;
    }


    public void saveSearchResults(String filename, String searchType, String query, List<BudgetItem> results) {
        Map<String, Object> output = new LinkedHashMap<>();
        output.put("searchType", searchType);
        output.put("query", query);
        output.put("results", results);

        try {
            objectMapper.writeValue(new File(filename), output);
            System.out.println("Search results saved to " + filename);
        } catch (IOException e) {
            System.err.println("Failed to save search results to " + filename);
            e.printStackTrace();
        }
    }
}

