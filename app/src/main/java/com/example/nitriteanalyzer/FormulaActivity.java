package com.example.nitriteanalyzer;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class FormulaActivity extends AppCompatActivity {

    private EditText etBColor, etKColor, etBFlu, etKFlu;
    private TextView tvColorPreview, tvFluorPreview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formula);

        View root = findViewById(R.id.rootFormula);
        if (root != null) applyStatusBarPadding(root);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());

        etBColor = findViewById(R.id.etBColor);
        etKColor = findViewById(R.id.etKColor);
        etBFlu = findViewById(R.id.etBFlu);
        etKFlu = findViewById(R.id.etKFlu);
        MaterialButton btnSave = findViewById(R.id.btnSave);

        tvColorPreview = findViewById(R.id.tvColorFormulaPreview);
        tvFluorPreview = findViewById(R.id.tvFluorFormulaPreview);

        etKColor.setText(formatNum(FormulaManager.getColorK(this)));
        etBColor.setText(formatNum(FormulaManager.getColorB(this)));
        etKFlu.setText(formatNum(FormulaManager.getFluorK(this)));
        etBFlu.setText(formatNum(FormulaManager.getFluorB(this)));

        refreshPreview();

        TextWatcher watcher = new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                refreshPreview();
            }
        };

        etKColor.addTextChangedListener(watcher);
        etBColor.addTextChangedListener(watcher);
        etKFlu.addTextChangedListener(watcher);
        etBFlu.addTextChangedListener(watcher);

        btnSave.setOnClickListener(v -> save());
    }

    private void refreshPreview() {
        Double kC = tryParse(etKColor.getText().toString());
        Double bC = tryParse(etBColor.getText().toString());
        Double kF = tryParse(etKFlu.getText().toString());
        Double bF = tryParse(etBFlu.getText().toString());

        if (tvColorPreview != null) {
            tvColorPreview.setText(buildFormulaPreview("Current formula: Y(B/R) = ", kC, bC));
        }

        if (tvFluorPreview != null) {
            tvFluorPreview.setText(buildFormulaPreview("Current formula: Y(B/G) = ", kF, bF));
        }
    }

    private String buildFormulaPreview(String prefix, Double k, Double b) {
        String kStr = k == null ? "--" : formatNum(k);
        String bStr;

        if (b == null) {
            bStr = "+ --";
        } else if (b >= 0) {
            bStr = "+ " + formatNum(b);
        } else {
            bStr = "- " + formatNum(Math.abs(b));
        }

        return prefix + kStr + "X " + bStr;
    }

    private void save() {
        Double kColor = tryParse(etKColor.getText().toString());
        Double bColor = tryParse(etBColor.getText().toString());
        Double kFlu = tryParse(etKFlu.getText().toString());
        Double bFlu = tryParse(etBFlu.getText().toString());

        if (kColor == null || bColor == null || kFlu == null || bFlu == null) {
            Toast.makeText(this, "Enter valid numbers: k and b cannot be empty.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (kColor == 0.0 || kFlu == 0.0) {
            Toast.makeText(this, "k cannot be 0", Toast.LENGTH_SHORT).show();
            return;
        }

        FormulaManager.saveColor(this, kColor, bColor);
        FormulaManager.saveFluor(this, kFlu, bFlu);

        refreshPreview();
        Toast.makeText(this, "Formula saved.", Toast.LENGTH_SHORT).show();
    }

    private Double tryParse(String s) {
        try {
            String t = s == null ? "" : s.trim();
            if (t.isEmpty()) return null;
            return Double.parseDouble(t);
        } catch (Exception e) {
            return null;
        }
    }

    private String formatNum(double v) {
        if (Math.abs(v) < 1) {
            String s = String.format(Locale.US, "%.5f", v);
            return s.replaceAll("0+$", "").replaceAll("\\.$", "");
        }
        String s = String.format(Locale.US, "%.5f", v);
        return s.replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    private abstract static class SimpleTextWatcher implements TextWatcher {
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
    }

    private void applyStatusBarPadding(View root) {
        int statusBarHeight = getStatusBarHeight();
        root.setPadding(
                root.getPaddingLeft(),
                root.getPaddingTop() + statusBarHeight,
                root.getPaddingRight(),
                root.getPaddingBottom()
        );
    }

    private int getStatusBarHeight() {
        int result = 0;
        int resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) result = getResources().getDimensionPixelSize(resourceId);
        return result;
    }
}