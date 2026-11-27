package com.example.myexpenses;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class Fmt {
    private static final DecimalFormat DF =
            new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.US));


    public static String num(double d) {
        return DF.format(d);
    }
}
