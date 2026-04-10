package com.example.nitriteanalyzer;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.exifinterface.media.ExifInterface;

import com.google.android.material.button.MaterialButton;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AnalysisActivity extends AppCompatActivity {

    public static final String EXTRA_IMAGE_URI = "image_uri";
    public static final String EXTRA_SOURCE = "source";
    public static final String SOURCE_CAMERA = "camera";
    public static final String SOURCE_GALLERY = "gallery";
    public static final String EXTRA_ACTION = "action";
    public static final String ACTION_RETAKE_CAMERA = "retake_camera";
    public static final String ACTION_REPICK_GALLERY = "repick_gallery";

    private CircleSelectImageView imageView;
    private TextView tvRgb, tvResult;
    private RadioGroup rgMode;
    private RadioButton rbColor, rbFluor;
    private MaterialButton btnAnalyze;
    private Bitmap bitmap;
    private String source = SOURCE_GALLERY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analysis);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                backToPicker();
            }
        });

        View root = findViewById(R.id.rootAnalysis);
        if (root != null) applyStatusBarPadding(root);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> backToPicker());
        toolbar.setNavigationContentDescription("Back");

        imageView = findViewById(R.id.selectImageView);
        tvRgb = findViewById(R.id.tvRgb);
        tvResult = findViewById(R.id.tvResult);
        rgMode = findViewById(R.id.rgMode);
        rbColor = findViewById(R.id.rbColor);
        rbFluor = findViewById(R.id.rbFluor);
        btnAnalyze = findViewById(R.id.btnAnalyze);

        String s = getIntent().getStringExtra(EXTRA_SOURCE);
        if (s != null && !s.trim().isEmpty()) source = s;

        Uri imageUri = null;
        String uriStr = getIntent().getStringExtra(EXTRA_IMAGE_URI);
        if (uriStr != null && !uriStr.trim().isEmpty()) imageUri = Uri.parse(uriStr);

        if (imageUri == null) {
            Toast.makeText(this, "No image received.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadImage(imageUri);
        btnAnalyze.setOnClickListener(v -> analyzeAndSave());
    }

    private void backToPicker() {
        Intent result = new Intent();
        if (SOURCE_CAMERA.equals(source)) {
            result.putExtra(EXTRA_ACTION, ACTION_RETAKE_CAMERA);
        } else {
            result.putExtra(EXTRA_ACTION, ACTION_REPICK_GALLERY);
        }
        setResult(RESULT_OK, result);
        finish();
    }

    private void loadImage(Uri uri) {
        try {
            Bitmap raw = decodeSampledBitmapFromUri(uri, 1280, 1280);
            if (raw == null) throw new IllegalStateException("bitmap == null");
            bitmap = rotateBitmapIfRequired(uri, raw);
            imageView.setImageBitmap(bitmap);
        } catch (OutOfMemoryError oom) {
            Toast.makeText(this, "Image is too large (out of memory). Please choose a smaller one.", Toast.LENGTH_LONG).show();
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to load image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void analyzeAndSave() {
        if (bitmap == null) {
            Toast.makeText(this, "Image not loaded.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!imageView.hasSelection()) {
            tvRgb.setText("Tap the image to select a region.");
            return;
        }

        float cxV = imageView.getCenterX();
        float cyV = imageView.getCenterY();
        float rV = imageView.getRadius();

        Matrix inv = new Matrix();
        imageView.getImageMatrix().invert(inv);

        float[] p = new float[]{cxV, cyV};
        inv.mapPoints(p);
        float cx = p[0];
        float cy = p[1];

        float[] pr = new float[]{cxV + rV, cyV};
        inv.mapPoints(pr);
        float radius = (float) Math.hypot(pr[0] - cx, pr[1] - cy);

        if (radius <= 0 || Float.isNaN(radius) || Float.isInfinite(radius)) {
            Toast.makeText(this, "Invalid selection radius. Please re-select.", Toast.LENGTH_SHORT).show();
            return;
        }

        int left = Math.max(0, (int) Math.floor(cx - radius));
        int right = Math.min(bitmap.getWidth() - 1, (int) Math.ceil(cx + radius));
        int top = Math.max(0, (int) Math.floor(cy - radius));
        int bottom = Math.min(bitmap.getHeight() - 1, (int) Math.ceil(cy + radius));

        if (left > right || top > bottom) {
            Toast.makeText(this, "Selection is outside the image. Please re-select.", Toast.LENGTH_SHORT).show();
            return;
        }

        int w = right - left + 1;
        int h = bottom - top + 1;
        int[] pixels = new int[w * h];
        bitmap.getPixels(pixels, 0, w, left, top, w, h);

        long sumR = 0, sumG = 0, sumB = 0;
        int count = 0;
        float r2 = radius * radius;

        for (int j = 0; j < h; j++) {
            int y = top + j;
            float dy = y - cy;
            for (int i = 0; i < w; i++) {
                int x = left + i;
                float dx = x - cx;
                if (dx * dx + dy * dy <= r2) {
                    int pixel = pixels[j * w + i];
                    sumR += Color.red(pixel);
                    sumG += Color.green(pixel);
                    sumB += Color.blue(pixel);
                    count++;
                }
            }
        }

        if (count == 0) {
            Toast.makeText(this, "No valid pixels selected. Please re-select.", Toast.LENGTH_SHORT).show();
            return;
        }

        float avgR = sumR / (float) count;
        float avgG = sumG / (float) count;
        float avgB = sumB / (float) count;

        tvRgb.setText(String.format(Locale.US,
                "Average RGB: R=%.1f  G=%.1f  B=%.1f",
                avgR, avgG, avgB));

        boolean isColor = rbColor != null && rbColor.isChecked();

        if (isColor && avgR == 0f) {
            Toast.makeText(this, "R channel is 0 in the selected region. Please re-select.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isColor && avgG == 0f) {
            Toast.makeText(this, "G channel is 0 in the selected region. Please re-select.", Toast.LENGTH_SHORT).show();
            return;
        }

        double bD = isColor ? FormulaManager.getColorB(this) : FormulaManager.getFluorB(this);
        double kD = isColor ? FormulaManager.getColorK(this) : FormulaManager.getFluorK(this);
        float b = (float) bD;
        float k = (float) kD;

        if (k == 0f) {
            Toast.makeText(this, "k cannot be 0. Please update it in Formula Settings.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Colorimetric: Y = B / R
        // Fluorescence: Y = B / G
        float Y = isColor ? (avgB / avgR) : (avgB / avgG);
        float X = (Y - b) / k;

        tvResult.setText(String.format(Locale.US,
                "Mercury(II) Ion Concentration (μM): %.4f", X));

        HistoryManager hm = new HistoryManager(this);
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());

        hm.addRecord(time,
                isColor ? "Colorimetric" : "Fluorescence",
                String.format(Locale.US, "R=%.1f,G=%.1f,B=%.1f", avgR, avgG, avgB),
                X);

        Toast.makeText(this, "Saved to history.", Toast.LENGTH_SHORT).show();
    }

    private Bitmap decodeSampledBitmapFromUri(Uri uri, int reqW, int reqH) throws Exception {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inJustDecodeBounds = true;
        try (InputStream is = getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(is, null, opts);
        }

        int srcW = opts.outWidth;
        int srcH = opts.outHeight;
        if (srcW <= 0 || srcH <= 0) return null;

        int inSampleSize = 1;
        while ((srcW / inSampleSize) > reqW || (srcH / inSampleSize) > reqH) {
            inSampleSize *= 2;
        }

        BitmapFactory.Options opts2 = new BitmapFactory.Options();
        opts2.inSampleSize = inSampleSize;
        opts2.inPreferredConfig = Bitmap.Config.ARGB_8888;

        try (InputStream is2 = getContentResolver().openInputStream(uri)) {
            return BitmapFactory.decodeStream(is2, null, opts2);
        }
    }

    private Bitmap rotateBitmapIfRequired(Uri uri, Bitmap bm) {
        try (InputStream exifStream = getContentResolver().openInputStream(uri)) {
            if (exifStream == null) return bm;

            ExifInterface exif = new ExifInterface(exifStream);
            int orientation = exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
            );

            int rotate = 0;
            if (orientation == ExifInterface.ORIENTATION_ROTATE_90) rotate = 90;
            else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) rotate = 180;
            else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) rotate = 270;

            if (rotate == 0) return bm;

            Matrix m = new Matrix();
            m.postRotate(rotate);
            Bitmap rotated = Bitmap.createBitmap(bm, 0, 0, bm.getWidth(), bm.getHeight(), m, true);
            if (rotated != bm) bm.recycle();
            return rotated;
        } catch (Exception ignore) {
            return bm;
        }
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