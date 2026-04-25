package com.greenmachine.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.RadioGroup;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.greenmachine.app.R;
import com.greenmachine.app.data.BillsResetMode;
import com.greenmachine.app.data.Paycheck;
import com.greenmachine.app.data.Storage;
import com.greenmachine.app.util.Format;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class PaycheckSetupActivity extends AppCompatActivity {

    public static final String EXTRA_EDIT = "edit";

    private Storage storage;
    private TextInputEditText amountField;
    private TextInputEditText dateField;
    private Button submit;
    private RadioGroup resetGroup;
    private Paycheck initial;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_paycheck_setup);

        storage = new Storage(this);
        boolean edit = getIntent().getBooleanExtra(EXTRA_EDIT, false);
        initial = edit ? storage.getPaycheck() : null;

        amountField = findViewById(R.id.amount);
        dateField = findViewById(R.id.date);
        submit = findViewById(R.id.submit);
        resetGroup = findViewById(R.id.reset_mode_group);

        BillsResetMode currentMode = storage.getBillsResetMode();
        resetGroup.check(currentMode == BillsResetMode.MONTH_ROLLOVER
                ? R.id.reset_month : R.id.reset_payday);

        if (initial != null) {
            amountField.setText(Format.currencyPlain(initial.amount));
            dateField.setText(displayDate(initial.nextPayday));
            dateField.setTag(initial.nextPayday);
            submit.setText(R.string.cta_update_cycle);
        }

        dateField.setOnClickListener(v -> showDatePicker());
        dateField.setOnFocusChangeListener((v, has) -> { if (has) showDatePicker(); });
        submit.setOnClickListener(v -> save());
    }

    private void showDatePicker() {
        long min = todayMidnightUtc();
        CalendarConstraints constraints = new CalendarConstraints.Builder()
                .setStart(min)
                .setValidator(DateValidatorPointForward.from(min))
                .build();

        Object existing = dateField.getTag();
        long selection = existing instanceof String
                ? isoToUtc((String) existing) : MaterialDatePicker.todayInUtcMilliseconds();

        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.label_next_payday)
                .setSelection(selection)
                .setCalendarConstraints(constraints)
                .build();

        picker.addOnPositiveButtonClickListener(utcMillis -> {
            String iso = utcToIso(utcMillis);
            dateField.setText(displayDate(iso));
            dateField.setTag(iso);
        });
        picker.show(getSupportFragmentManager(), "date");
    }

    private void save() {
        String text = amountField.getText() == null ? "" : amountField.getText().toString().trim();
        Object tag = dateField.getTag();
        double amt = 0;
        try { amt = Double.parseDouble(text); } catch (NumberFormatException ignore) {}

        if (amt <= 0 || !(tag instanceof String) || TextUtils.isEmpty((String) tag)) {
            amountField.requestFocus();
            return;
        }

        Paycheck p = new Paycheck(
                amt,
                (String) tag,
                initial != null ? initial.startedAt : Format.nowIso()
        );
        storage.setPaycheck(p);

        BillsResetMode mode = resetGroup.getCheckedRadioButtonId() == R.id.reset_month
                ? BillsResetMode.MONTH_ROLLOVER
                : BillsResetMode.NEXT_PAYDAY;
        storage.setBillsResetMode(mode);

        if (initial != null) {
            setResult(RESULT_OK);
            finish();
        } else {
            startActivity(new Intent(this, MainActivity.class)
                    .setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK));
            finish();
        }
    }

    private static long todayMidnightUtc() {
        return MaterialDatePicker.todayInUtcMilliseconds();
    }

    private static long isoToUtc(String iso) {
        try {
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            fmt.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date d = fmt.parse(iso);
            return d != null ? d.getTime() : MaterialDatePicker.todayInUtcMilliseconds();
        } catch (Exception e) {
            return MaterialDatePicker.todayInUtcMilliseconds();
        }
    }

    private static String utcToIso(long utcMillis) {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        fmt.setTimeZone(TimeZone.getTimeZone("UTC"));
        return fmt.format(new Date(utcMillis));
    }

    private static String displayDate(String iso) {
        return Format.payday(iso);
    }
}
