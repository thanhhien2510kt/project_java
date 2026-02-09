package com.expensemanager.service;

import com.expensemanager.dao.PlannedTransactionDAO;
import com.expensemanager.model.PlannedTransaction;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class PlannedTransactionService {
    private final PlannedTransactionDAO dao;

    public PlannedTransactionService() {
        this.dao = new PlannedTransactionDAO();
        // Ensure table exists
        this.dao.createTableIfNotExists();
    }

    public void create(PlannedTransaction pt) throws Exception {
        if (pt.getId() == null) {
            pt.setId(UUID.randomUUID().toString());
        }
        if (pt.getCreatedAt() == null) {
            pt.setCreatedAt(Instant.now());
        }
        pt.setUpdatedAt(Instant.now());
        dao.save(pt);
    }

    public void update(PlannedTransaction pt) throws Exception {
        pt.setUpdatedAt(Instant.now());
        dao.update(pt);
    }

    public void delete(String id) throws Exception {
        dao.delete(id);
    }

    public List<PlannedTransaction> findAllByMonth(String monthKey) throws Exception {
        return dao.findByMonth(monthKey);
    }
}
