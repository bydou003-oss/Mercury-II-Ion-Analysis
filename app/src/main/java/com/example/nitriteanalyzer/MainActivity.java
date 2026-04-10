package com.example.nitriteanalyzer;

import android.Manifest;
import android.content.ClipData;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import java.io.File;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int CAMERA_REQUEST = 100;
    private static final int GALLERY_REQUEST = 101;
    private static final int ANALYSIS_REQUEST = 102;

    private static final int PERMISSION_CAMERA = 200;
    private static final int PERMISSION_STORAGE = 201;

    private Uri tempCameraUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ✅ Add status bar padding to the page root (avoid overlap with system bar)
        View root = findViewById(R.id.rootMain);
        if (root != null) applyStatusBarPadding(root);

        // Buttons (could be View/LinearLayout)
        View btnGallery = findViewById(R.id.btnGallery);
        View btnCamera  = findViewById(R.id.btnCamera);

        Button btnHistory = findViewById(R.id.btnHistory);
        Button btnFormula = findViewById(R.id.btnFormula);

        btnGallery.setOnClickListener(v -> checkStoragePermission());
        btnCamera.setOnClickListener(v -> checkCameraPermission());

        btnHistory.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));

        btnFormula.setOnClickListener(v ->
                startActivity(new Intent(this, FormulaActivity.class)));
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    PERMISSION_CAMERA);
        } else {
            openCamera();
        }
    }

    private void checkStoragePermission() {
        String perm = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                ? Manifest.permission.READ_MEDIA_IMAGES
                : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(this, perm) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{perm},
                    PERMISSION_STORAGE);
        } else {
            openGallery();
        }
    }

    private Uri createImageUri() {
        File dir = getExternalFilesDir(null);
        if (dir == null) dir = getFilesDir();

        File photoFile = new File(dir, "camera_" + System.currentTimeMillis() + ".jpg");
        String authority = getPackageName() + ".fileprovider";

        return FileProvider.getUriForFile(this, authority, photoFile);
    }

    private void openCamera() {
        try {
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

            if (intent.resolveActivity(getPackageManager()) == null) {
                Toast.makeText(this, "No camera app found.", Toast.LENGTH_SHORT).show();
                return;
            }

            tempCameraUri = createImageUri();
            intent.putExtra(MediaStore.EXTRA_OUTPUT, tempCameraUri);

            intent.setClipData(ClipData.newRawUri("output", tempCameraUri));
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            List<ResolveInfo> resInfoList = getPackageManager()
                    .queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY);

            for (ResolveInfo resolveInfo : resInfoList) {
                String packageName = resolveInfo.activityInfo.packageName;
                grantUriPermission(packageName, tempCameraUri,
                        Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            }

            startActivityForResult(intent, CAMERA_REQUEST);

        } catch (Exception e) {
            Toast.makeText(this, "Failed to launch camera: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, GALLERY_REQUEST);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission denied.", Toast.LENGTH_SHORT).show();
            }
        }

        if (requestCode == PERMISSION_STORAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                Toast.makeText(this, "Gallery permission denied.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // ===== 1) Return from camera/gallery -> open AnalysisActivity =====
        if (requestCode == CAMERA_REQUEST) {
            if (resultCode != RESULT_OK) {
                Toast.makeText(this, "Cancelled.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (tempCameraUri == null) {
                Toast.makeText(this, "Camera failed: Uri is null.", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent it = new Intent(this, AnalysisActivity.class);
            it.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            it.putExtra(AnalysisActivity.EXTRA_IMAGE_URI, tempCameraUri.toString());
            it.putExtra(AnalysisActivity.EXTRA_SOURCE, AnalysisActivity.SOURCE_CAMERA);
            startActivityForResult(it, ANALYSIS_REQUEST);
            return;
        }

        if (requestCode == GALLERY_REQUEST) {
            if (resultCode != RESULT_OK) {
                Toast.makeText(this, "Cancelled.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (data == null || data.getData() == null) {
                Toast.makeText(this, "No image selected.", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent it = new Intent(this, AnalysisActivity.class);
            it.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            it.putExtra(AnalysisActivity.EXTRA_IMAGE_URI, data.getData().toString());
            it.putExtra(AnalysisActivity.EXTRA_SOURCE, AnalysisActivity.SOURCE_GALLERY);
            startActivityForResult(it, ANALYSIS_REQUEST);
            return;
        }

        // ===== 2) Return from AnalysisActivity -> Main decides to open camera/gallery again =====
        if (requestCode == ANALYSIS_REQUEST) {
            if (resultCode != RESULT_OK || data == null) {
                // Normal back to main; do nothing
                return;
            }

            String action = data.getStringExtra(AnalysisActivity.EXTRA_ACTION);
            if (AnalysisActivity.ACTION_RETAKE_CAMERA.equals(action)) {
                openCamera();
            } else if (AnalysisActivity.ACTION_REPICK_GALLERY.equals(action)) {
                openGallery();
            }
        }
    }

    // ===== Add status bar padding to avoid overlap =====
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
