package com.pineroalarconlizardodemian.ios26android;

import android.graphics.drawable.Drawable;

public class AppEntry {

    public String label;
    public String packageName;
    public Drawable icon;

    public AppEntry(
            String label,
            String packageName,
            Drawable icon
    ) {
        this.label = label;
        this.packageName = packageName;
        this.icon = icon;
    }
}
