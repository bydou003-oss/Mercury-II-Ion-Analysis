package com.example.nitriteanalyzer;

import android.content.Context;
import android.content.SharedPreferences;

public class FormulaManager {

    private static final String PREF_NAME = "formula_pref";

    private static final String KEY_COLOR_K = "color_k";
    private static final String KEY_COLOR_B = "color_b";
    private static final String KEY_FLUOR_K = "fluor_k";
    private static final String KEY_FLUOR_B = "fluor_b";

    // 默认值
    public static final double DEFAULT_COLOR_K = 0.0012;
    public static final double DEFAULT_COLOR_B = 0.5705;

    public static final double DEFAULT_FLUOR_K = 0.001353;
    public static final double DEFAULT_FLUOR_B = 0.308754;

    private static SharedPreferences getPref(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static double getColorK(Context c) {
        return getPref(c).getFloat(KEY_COLOR_K, (float) DEFAULT_COLOR_K);
    }

    public static double getColorB(Context c) {
        return getPref(c).getFloat(KEY_COLOR_B, (float) DEFAULT_COLOR_B);
    }

    public static double getFluorK(Context c) {
        return getPref(c).getFloat(KEY_FLUOR_K, (float) DEFAULT_FLUOR_K);
    }

    public static double getFluorB(Context c) {
        return getPref(c).getFloat(KEY_FLUOR_B, (float) DEFAULT_FLUOR_B);
    }

    public static void saveColor(Context c, double k, double b) {
        getPref(c).edit()
                .putFloat(KEY_COLOR_K, (float) k)
                .putFloat(KEY_COLOR_B, (float) b)
                .apply();
    }

    public static void saveFluor(Context c, double k, double b) {
        getPref(c).edit()
                .putFloat(KEY_FLUOR_K, (float) k)
                .putFloat(KEY_FLUOR_B, (float) b)
                .apply();
    }
}