package com.greenmachine.app.data;

import androidx.annotation.Nullable;

import java.util.UUID;

public final class Bill {
    public String id;
    public String name;
    public double amount;
    public int dueDay;           // 1-31
    public Category category;
    @Nullable public String icon; // reserved for future; MVP uses category icon
    public String createdAt;     // ISO-8601

    public Bill() {}

    public Bill(String name, double amount, int dueDay, Category category, String createdAt) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.amount = amount;
        this.dueDay = dueDay;
        this.category = category;
        this.createdAt = createdAt;
    }
}
