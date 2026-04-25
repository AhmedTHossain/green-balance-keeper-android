package com.greenmachine.app.data;

import androidx.annotation.Nullable;

import java.util.UUID;

public final class Expense {
    public String id;
    public double amount;
    public Category category;
    @Nullable public String note;
    @Nullable public String receipt; // base64 data URL — matches web schema
    public String createdAt;         // ISO-8601
    @Nullable public String fromBillId; // non-null when this expense was generated from a bill mark-paid

    public Expense() {}

    public Expense(double amount, Category category, @Nullable String note,
                   @Nullable String receipt, String createdAt) {
        this.id = UUID.randomUUID().toString();
        this.amount = amount;
        this.category = category;
        this.note = note;
        this.receipt = receipt;
        this.createdAt = createdAt;
    }
}
