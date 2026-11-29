package com.mobos.launcher;

import android.graphics.drawable.Drawable;

final class AppInfo {
    final String label;
    final String packageName;
    final Drawable systemIcon;

    AppInfo(String label, String packageName, Drawable systemIcon) {
        this.label = label;
        this.packageName = packageName;
        this.systemIcon = systemIcon;
    }
}
