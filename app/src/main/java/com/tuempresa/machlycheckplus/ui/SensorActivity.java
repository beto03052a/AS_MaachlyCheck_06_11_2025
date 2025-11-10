package com.tuempresa.machlycheckplus.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.tuempresa.machlycheckplus.R;
import com.tuempresa.machlycheckplus.utils.DynamicThemer;
import com.tuempresa.machlycheckplus.utils.SensorHelper;

public class SensorActivity extends AppCompatActivity implements SensorHelper.Listener {

    TextView txtLight, txtAccel, txtOrientation;
    SensorHelper helper;
    private View root; // referencia al fondo dinámico

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sensors);

        // Referencias UI
        root = findViewById(R.id.root);
        txtLight = findViewById(R.id.txtLight);
        txtAccel = findViewById(R.id.txtAccel);
        txtOrientation = findViewById(R.id.txtOrientation);

        // Inicializa sensor
        helper = new SensorHelper(this, this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        helper.start();
    }

    @Override
    protected void onPause() {
        super.onPause();
        helper.stop();
    }

    // --- Callbacks de SensorHelper ---

    @Override
    public void onLight(float lux) {
        runOnUiThread(() -> {
            txtLight.setText(String.format("Luz: %.2f lx", lux));
            DynamicThemer.applyLight(this, root, lux); // aplica tema dinámico
        });
    }

    @Override
    public void onAccel(float ax, float ay, float az, boolean moving) {
        runOnUiThread(() -> txtAccel.setText(
                String.format("Acelerómetro:\nX=%.2f Y=%.2f Z=%.2f\nEn movimiento: %s",
                        ax, ay, az, moving ? "Sí" : "No")));
    }

    @Override
    public void onOrientation(float azimuthDeg) {
        runOnUiThread(() -> txtOrientation.setText(
                String.format("Orientación (azimut): %.1f°", azimuthDeg)));
    }
}
