package com.mobos.launcher;

import android.graphics.Typeface;
import android.util.TypedValue;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Styles de l’heure et de la date partagés entre l’accueil et les réglages :
 * les aperçus utilisent exactement les mêmes tailles, polices et couleurs.
 */
final class ClockStyle {

    static final String[] TIME_NAMES = {"Grand", "Fin", "Gras", "Compact"};
    static final String[] DATE_NAMES = {"Longue", "Courte", "Accent"};

    private static final int[] TIME_SIZES = {56, 46, 50, 34};
    private static final Typeface[] TIME_FONTS = {
            Typeface.MONOSPACE, Typeface.SANS_SERIF, Typeface.SANS_SERIF, Typeface.MONOSPACE
    };
    private static final int[] TIME_STYLES = {
            Typeface.NORMAL, Typeface.NORMAL, Typeface.BOLD, Typeface.NORMAL
    };
    private static final int[] TIME_COLORS = {
            R.color.ink, R.color.ink, R.color.accent, R.color.muted
    };
    private static final int[] DATE_SIZES = {13, 12, 13};
    private static final int[] DATE_STYLES = {
            Typeface.NORMAL, Typeface.NORMAL, Typeface.BOLD
    };
    private static final int[] DATE_COLORS = {
            R.color.muted, R.color.muted, R.color.accent
    };

    private ClockStyle() {
    }

    static void applyTime(TextView view, int style) {
        int i = clamp(style, TIME_SIZES.length);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, TIME_SIZES[i]);
        view.setTypeface(TIME_FONTS[i], TIME_STYLES[i]);
        view.setTextColor(view.getContext().getColor(TIME_COLORS[i]));
    }

    static void applyDate(TextView view, int style) {
        int i = clamp(style, DATE_SIZES.length);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, DATE_SIZES[i]);
        view.setTypeface(Typeface.SANS_SERIF, DATE_STYLES[i]);
        view.setTextColor(view.getContext().getColor(DATE_COLORS[i]));
    }

    static String formatDate(int style, Date date) {
        String pattern = clamp(style, DATE_SIZES.length) == 1 ? "dd/MM" : "EEEE d MMMM";
        return new SimpleDateFormat(pattern, Locale.FRANCE).format(date);
    }

    static int clamp(int value, int length) {
        return Math.max(0, Math.min(value, length - 1));
    }
}
