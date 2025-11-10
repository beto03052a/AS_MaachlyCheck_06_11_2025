package com.tuempresa.machlycheckplus.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.tuempresa.machlycheckplus.R;
import com.tuempresa.machlycheckplus.model.VerificationRecord;
import com.tuempresa.machlycheckplus.utils.DynamicThemer;
import com.tuempresa.machlycheckplus.utils.LocationHelper;
import com.tuempresa.machlycheckplus.utils.MLKitProcessor;
import com.tuempresa.machlycheckplus.utils.Prefs;
import com.tuempresa.machlycheckplus.utils.SensorHelper;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class CheckInActivity extends AppCompatActivity {

    ImageView imgPreview;
    TextView txtResult;
    Button btnTakePhoto, btnSaveRecord;

    Bitmap lastBitmap = null;
    double lastLat = 0, lastLng = 0;
    float lastLight = 0f;
    boolean lastMoving = false;

    SensorHelper sensorHelper;
    LocationHelper locationHelper;
    View root; // fondo raíz para cambiar el tema dinámico

    final String KEY_HISTORY = "history_records";
    final Gson gson = new Gson();

    // Lanzador de cámara
    ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            res -> {
                if (res.getResultCode() == RESULT_OK && res.getData() != null) {
                    Bitmap bmp = (Bitmap) res.getData().getExtras().get("data"); // miniatura
                    if (bmp != null) {
                        lastBitmap = bmp;
                        imgPreview.setImageBitmap(bmp);
                        runML(bmp);
                        getLocation();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_check_in);

        // --- Referencias UI ---
        root = findViewById(R.id.root);
        imgPreview = findViewById(R.id.imgPreview);
        txtResult = findViewById(R.id.txtResult);
        btnTakePhoto = findViewById(R.id.btnTakePhoto);
        btnSaveRecord = findViewById(R.id.btnSaveRecord);

        // --- Inicializa helpers ---
        sensorHelper = new SensorHelper(this, new SensorHelper.Listener() {
            @Override
            public void onLight(float lux) {
                lastLight = lux;
                runOnUiThread(() -> DynamicThemer.applyLight(CheckInActivity.this, root, lux));
            }

            @Override
            public void onAccel(float ax, float ay, float az, boolean moving) {
                lastMoving = moving;
            }

            @Override
            public void onOrientation(float azimuthDeg) {
                // No usamos orientación en esta pantalla
            }
        });

        locationHelper = new LocationHelper(this);

        // --- Eventos ---
        btnTakePhoto.setOnClickListener(v -> openCamera());
        btnSaveRecord.setOnClickListener(v -> saveRecord());
    }

    @Override
    protected void onResume() {
        super.onResume();
        sensorHelper.start();
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorHelper.stop();
    }

    // --- Abrir cámara ---
    private void openCamera() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, 100);
            return;
        }
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraLauncher.launch(intent);
    }

    // --- Obtener ubicación ---
    private void getLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
            return;
        }
        locationHelper.getLastLocation(loc -> {
            if (loc != null) {
                lastLat = loc.getLatitude();
                lastLng = loc.getLongitude();
            }
        });
    }

    // --- Procesar imagen con ML Kit ---
    private void runML(Bitmap bmp) {
        txtResult.setText("Procesando ML Kit...");
        MLKitProcessor.runTextRecognition(bmp)
                .addOnSuccessListener(text -> {
                    String ocr = text.getText();
                    StringBuilder sb = new StringBuilder();
                    sb.append("OCR detectado:\n")
                            .append(ocr.isEmpty() ? "(sin texto)" : ocr)
                            .append("\n\n");
                    MLKitProcessor.runObjectDetection(bmp)
                            .addOnSuccessListener(objects -> {
                                sb.append("Objetos detectados: ").append(objects.size());
                                txtResult.setText(sb.toString());
                            })
                            .addOnFailureListener(e -> {
                                sb.append("Error detección de objetos: ").append(e.getMessage());
                                txtResult.setText(sb.toString());
                            });
                })
                .addOnFailureListener(e ->
                        txtResult.setText("Error OCR: " + e.getMessage()));
    }

    // --- Guardar registro ---
    private void saveRecord() {
        if (lastBitmap == null) {
            Toast.makeText(this, "Primero toma una foto.", Toast.LENGTH_SHORT).show();
            return;
        }
        String text = txtResult.getText().toString();
        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()).format(new Date());
        VerificationRecord rec = new VerificationRecord(date, text,
                lastLat, lastLng, lastLight, lastMoving);

        ArrayList<VerificationRecord> list = loadHistory();
        list.add(0, rec);
        Prefs.putString(this, KEY_HISTORY, gson.toJson(list));
        Toast.makeText(this, "Registro guardado.", Toast.LENGTH_SHORT).show();
    }

    private ArrayList<VerificationRecord> loadHistory() {
        String json = Prefs.getString(this, KEY_HISTORY, "[]");
        Type type = new TypeToken<ArrayList<VerificationRecord>>() {
        }.getType();
        ArrayList<VerificationRecord> list = gson.fromJson(json, type);
        if (list == null) list = new ArrayList<>();
        return list;
    }

    // --- Permisos cámara / ubicación ---
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        // Puedes reintentar la acción aquí si lo deseas
    }
}
