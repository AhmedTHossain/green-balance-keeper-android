package com.greenmachine.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.greenmachine.app.R;
import com.greenmachine.app.data.Bill;
import com.greenmachine.app.data.BillsResetMode;
import com.greenmachine.app.data.Expense;
import com.greenmachine.app.data.Paycheck;
import com.greenmachine.app.data.Storage;
import com.greenmachine.app.util.Bills;
import com.greenmachine.app.util.Format;
import com.greenmachine.app.util.Haptics;

import java.util.Date;
import java.util.List;
import java.util.Set;

public class BillsActivity extends AppCompatActivity {

    private Storage storage;
    private BillAdapter adapter;
    private RecyclerView list;
    private View emptyState;
    private TextView billsCount;
    private TextView billsTotal;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bills);

        storage = new Storage(this);

        ImageButton back = findViewById(R.id.btn_back);
        Button add = findViewById(R.id.btn_add_bill);
        list = findViewById(R.id.bills_list);
        emptyState = findViewById(R.id.empty_state);
        billsCount = findViewById(R.id.bills_count);
        billsTotal = findViewById(R.id.bills_total);

        adapter = new BillAdapter(this::openEdit, this::togglePaid);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        back.setOnClickListener(v -> finish());
        add.setOnClickListener(v -> openAdd());
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    private void render() {
        List<Bill> bills = storage.getBills();
        Paycheck paycheck = storage.getPaycheck();
        BillsResetMode mode = storage.getBillsResetMode();
        String cycleKey = Bills.currentCycleKey(paycheck, mode);
        Set<String> paid = storage.getPaidBillIds(cycleKey);

        billsCount.setText(getString(R.string.label_bills_count, bills.size()));
        billsTotal.setText(Format.currency(Bills.totalReserved(bills)));

        if (bills.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            list.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            list.setVisibility(View.VISIBLE);
            adapter.submit(bills, paid, paycheck, mode);
        }
    }

    private void openAdd() {
        AddBillSheet sheet = new AddBillSheet();
        sheet.setOnSaved(this::onBillSaved);
        sheet.show(getSupportFragmentManager(), "add-bill");
    }

    private void openEdit(Bill bill) {
        AddBillSheet sheet = AddBillSheet.forEdit(bill);
        sheet.setOnSaved(this::onBillSaved);
        sheet.setOnDeleted(this::onBillDeleted);
        sheet.show(getSupportFragmentManager(), "edit-bill");
    }

    private void onBillSaved(Bill b) {
        List<Bill> existing = storage.getBills();
        boolean isEdit = false;
        for (Bill e : existing) {
            if (e.id.equals(b.id)) { isEdit = true; break; }
        }
        if (isEdit) storage.updateBill(b);
        else storage.addBill(b);
        Toast.makeText(this, getString(R.string.toast_bill_saved, b.name),
                Toast.LENGTH_SHORT).show();
        render();
    }

    private void onBillDeleted(String id) {
        storage.deleteBill(id);
        render();
    }

    private void togglePaid(Bill bill, boolean paid) {
        Paycheck paycheck = storage.getPaycheck();
        BillsResetMode mode = storage.getBillsResetMode();
        String cycleKey = Bills.currentCycleKey(paycheck, mode);
        storage.setBillPaid(cycleKey, bill.id, paid);

        if (paid) {
            // Create a matching expense so the bill appears in the feed.
            Expense e = new Expense(
                    bill.amount,
                    bill.category,
                    "Bill: " + bill.name,
                    null,
                    Format.nowIso()
            );
            e.fromBillId = bill.id;
            storage.addExpense(e);
            Haptics.success(this);
            Toast.makeText(this, getString(R.string.toast_bill_paid, bill.name),
                    Toast.LENGTH_SHORT).show();
        } else {
            // Remove the generated expense for this bill in the current cycle, if any.
            Date cycleStart = Bills.cycleStartDate(paycheck, mode);
            List<Expense> all = storage.getExpenses();
            for (Expense e : all) {
                if (bill.id.equals(e.fromBillId)
                        && !Format.parseIso(e.createdAt).before(cycleStart)) {
                    storage.deleteExpense(e.id);
                    break;
                }
            }
            Haptics.impact(this, Haptics.Impact.LIGHT);
        }
        render();
    }
}
