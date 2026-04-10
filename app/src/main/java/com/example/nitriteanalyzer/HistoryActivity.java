package com.example.nitriteanalyzer;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private HistoryManager hm;
    private ArrayList<HistoryRecord> data;

    private RecyclerView rv;
    private TextView tvEmpty;
    private HistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("Record Center");
        setSupportActionBar(toolbar);

        // ✅ Add status bar padding to avoid overlap
        applyStatusBarPadding(toolbar);

        // Back button in toolbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvEmpty = findViewById(R.id.tvEmpty);
        rv = findViewById(R.id.rvHistory);

        hm = new HistoryManager(this);
        data = hm.getAllRecords();

        adapter = new HistoryAdapter(data, record -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete this record?")
                    .setMessage("This action cannot be undone.")
                    .setPositiveButton("Delete", (d, w) -> {
                        hm.deleteById(record.id);
                        reload();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        refreshEmpty();
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload(); // Refresh when returning to this page
    }

    private void reload() {
        data.clear();
        data.addAll(hm.getAllRecords());
        adapter.notifyDataSetChanged();
        refreshEmpty();
    }

    private void refreshEmpty() {
        if (data.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rv.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rv.setVisibility(View.VISIBLE);
        }
    }

    // Top-right menu: Clear all
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Clear")
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Back button
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }

        // Clear all
        if (item.getItemId() == 1) {
            if (data.isEmpty()) return true;

            new AlertDialog.Builder(this)
                    .setTitle("Clear all records?")
                    .setMessage("This action cannot be undone.")
                    .setPositiveButton("Clear", (d, w) -> {
                        hm.clearAll();
                        reload();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // ✅ Add status bar height paddingTop to toolbar
    private void applyStatusBarPadding(Toolbar toolbar) {
        int statusBarHeight = getStatusBarHeight();
        toolbar.setPadding(
                toolbar.getPaddingLeft(),
                toolbar.getPaddingTop() + statusBarHeight,
                toolbar.getPaddingRight(),
                toolbar.getPaddingBottom()
        );
    }

    private int getStatusBarHeight() {
        int result = 0;
        int resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) {
            result = getResources().getDimensionPixelSize(resourceId);
        }
        return result;
    }

    // ============ Adapter ============
    interface OnDeleteClick {
        void onDelete(HistoryRecord r);
    }

    static class HistoryAdapter extends RecyclerView.Adapter<HistoryVH> {

        private final ArrayList<HistoryRecord> list;
        private final OnDeleteClick onDelete;

        HistoryAdapter(ArrayList<HistoryRecord> list, OnDeleteClick onDelete) {
            this.list = list;
            this.onDelete = onDelete;
        }

        @Override
        public HistoryVH onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            android.view.View v = android.view.LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_history, parent, false);
            return new HistoryVH(v);
        }

        @Override
        public void onBindViewHolder(HistoryVH h, int position) {
            HistoryRecord r = list.get(position);

            h.tvTitle.setText(String.format(Locale.US, "Sample %d", position + 1));
            h.tvTimeMode.setText(String.format(Locale.US, "%s · %s", r.timeStr, r.mode));
            h.tvRgb.setText(String.format(Locale.US, "RGB: (%d, %d, %d)", r.r, r.g, r.b));
            h.tvValue.setText(String.format(Locale.US, "Mercury(II) ion Concentration: %.4f μM", r.value));

            h.btnDelete.setOnClickListener(v -> onDelete.onDelete(r));
        }

        @Override
        public int getItemCount() {
            return list.size();
        }
    }

    static class HistoryVH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvTimeMode, tvRgb, tvValue;
        Button btnDelete;

        HistoryVH(android.view.View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvTimeMode = itemView.findViewById(R.id.tvTimeMode);
            tvRgb = itemView.findViewById(R.id.tvRgb);
            tvValue = itemView.findViewById(R.id.tvValue);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
