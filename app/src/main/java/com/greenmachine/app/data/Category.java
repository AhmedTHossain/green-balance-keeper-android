package com.greenmachine.app.data;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

import com.greenmachine.app.R;

public enum Category {
    Food(R.string.category_food, R.drawable.ic_utensils),
    Gas(R.string.category_gas, R.drawable.ic_fuel),
    Bills(R.string.category_bills, R.drawable.ic_receipt),
//    Transport(R.string.category_transport, R.drawable.ic_bus),
    Grocery(R.string.category_grocery, R.drawable.ic_grocery),
    Health(R.string.category_health, R.drawable.ic_medkit),
    Other(R.string.category_other, R.drawable.ic_package);

    @StringRes public final int labelRes;
    @DrawableRes public final int iconRes;

    Category(@StringRes int labelRes, @DrawableRes int iconRes) {
        this.labelRes = labelRes;
        this.iconRes = iconRes;
    }

    public static Category safeValueOf(String name) {
        if (name == null) return Other;
        try {
            return Category.valueOf(name);
        } catch (IllegalArgumentException e) {
            return Other;
        }
    }
}
