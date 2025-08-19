package de.schnitzel.lagerapp.BarcodeKram;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.Camera;
import androidx.camera.core.CameraControl;
import androidx.camera.core.CameraInfo;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.Preview;
import androidx.camera.core.TorchState;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import de.schnitzel.lagerapp.R;

public class BarcodeScannerActivity extends AppCompatActivity {

    private PreviewView previewView;
    private ProcessCameraProvider cameraProvider;
    private BarcodeScanner scanner;
    private Camera camera;
    private ImageAnalysis imageAnalysis;
    private Preview preview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_barcode_scanner);

        previewView = findViewById(R.id.previewView);
        Button btnFlash = findViewById(R.id.btnFlashlight);

        btnFlash.setOnClickListener(v -> toggleFlashlight(btnFlash));
        btnFlash.setEnabled(false); // Deaktiviert, bis Kamera läuft

        scanner = BarcodeScanning.getClient();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, 1001);
        }
    }

    private void toggleFlashlight(Button btnFlash) {
        if (camera != null) {
            CameraInfo cameraInfo = camera.getCameraInfo();
            CameraControl cameraControl = camera.getCameraControl();

            Integer torchState = cameraInfo.getTorchState().getValue();

            if (torchState != null) {
                boolean isTorchOn = (torchState == TorchState.ON);
                cameraControl.enableTorch(!isTorchOn);
                btnFlash.setText(!isTorchOn ? "🔦 Licht aus" : "🔦 Licht an");
            } else {
                Toast.makeText(this, "Taschenlampenstatus unbekannt", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Kamera nicht bereit", Toast.LENGTH_SHORT).show();
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);
        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();
                bindPreviewAndAnalyzer();
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Kamera konnte nicht gestartet werden", Toast.LENGTH_SHORT).show();
                finish();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void bindPreviewAndAnalyzer() {
        if (cameraProvider == null) return;

        try {
            CameraSelector cameraSelector = new CameraSelector.Builder()
                    .requireLensFacing(CameraSelector.LENS_FACING_BACK)
                    .build();

            // Vorherige Bindungen aufheben
            cameraProvider.unbindAll();

            // Preview einrichten
            preview = new Preview.Builder().build();
            preview.setSurfaceProvider(previewView.getSurfaceProvider());

            // Bildanalyse einrichten
            imageAnalysis = new ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build();

            imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(this), imageProxy -> {
                @SuppressLint("UnsafeOptInUsageError")
                InputImage image = InputImage.fromMediaImage(
                        imageProxy.getImage(),
                        imageProxy.getImageInfo().getRotationDegrees()
                );

                scanner.process(image)
                        .addOnSuccessListener(barcodes -> {
                            for (Barcode barcode : barcodes) {
                                String rawValue = barcode.getRawValue();
                                if (rawValue != null) {
                                    cleanupAndFinish(rawValue);
                                    return;
                                }
                            }
                            imageProxy.close();
                        })
                        .addOnFailureListener(e -> {
                            imageProxy.close();
                            Toast.makeText(this, "Fehler beim Scannen", Toast.LENGTH_SHORT).show();
                        });
            });

            // Kamera an Lebenszyklus binden
            camera = cameraProvider.bindToLifecycle(
                    this,
                    cameraSelector,
                    preview,
                    imageAnalysis
            );

            // Taschenlampen-Button aktivieren
            Button btnFlash = findViewById(R.id.btnFlashlight);
            btnFlash.setEnabled(true);
            btnFlash.setText(
                    camera.getCameraInfo().getTorchState().getValue() == TorchState.ON
                            ? "🔦 Licht aus" : "🔦 Licht an"
            );

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Kamera konnte nicht initialisiert werden", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void cleanupAndFinish(String barcode) {
        // Ressourcen freigeben
        if (imageAnalysis != null) {
            imageAnalysis.clearAnalyzer();
        }

        if (preview != null) {
            preview.setSurfaceProvider(null);
        }

        if (cameraProvider != null) {
            cameraProvider.unbindAll();
        }

        if (scanner != null) {
            scanner.close();
        }

        // Ergebnis zurückgeben und Activity beenden
        Intent resultIntent = new Intent();
        resultIntent.putExtra("ean", barcode);
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1001 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            Toast.makeText(this, "Kamerazugriff erforderlich", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (cameraProvider != null) {
            cameraProvider.unbindAll();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (imageAnalysis != null) {
            imageAnalysis.clearAnalyzer();
        }
        if (preview != null) {
            preview.setSurfaceProvider(null);
        }
        if (scanner != null) {
            scanner.close();
        }
    }
}
