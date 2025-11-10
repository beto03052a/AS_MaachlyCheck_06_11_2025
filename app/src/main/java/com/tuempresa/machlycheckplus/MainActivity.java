package com.tuempresa.machlycheckplus;

import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.tuempresa.machlycheckplus.ui.CheckInActivity;
import com.tuempresa.machlycheckplus.ui.HistoryActivity;
import com.tuempresa.machlycheckplus.ui.MapActivity;
import com.tuempresa.machlycheckplus.ui.SensorActivity;
import com.tuempresa.machlycheckplus.utils.DynamicThemer;
import com.tuempresa.machlycheckplus.utils.SensorHelper;

public class MainActivity extends AppCompatActivity implements SensorHelper.Listener {

    Button btnCheckIn, btnMap, btnSensors, btnHistory;
    private SensorHelper sensorHelper;
    private View root;

    private boolean darkMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        root = findViewById(R.id.root);

        btnCheckIn = findViewById(R.id.btnCheckIn);
        btnMap = findViewById(R.id.btnMap);
        btnSensors = findViewById(R.id.btnSensors);
        btnHistory = findViewById(R.id.btnHistory);

        // Eventos
        btnCheckIn.setOnClickListener(v -> startActivity(new Intent(this, CheckInActivity.class)));
        btnMap.setOnClickListener(v -> startActivity(new Intent(this, MapActivity.class)));
        btnSensors.setOnClickListener(v -> startActivity(new Intent(this, SensorActivity.class)));
        btnHistory.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));

        // Inicia sensor
        sensorHelper = new SensorHelper(this, this);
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

    // Llamado cuando cambia el nivel de luz
    @Override
    public void onLight(float lux) {
        runOnUiThread(() -> {
            DynamicThemer.applyLight(this, root, lux);
            updateButtonColors(lux);
        });
    }

    @Override public void onAccel(float ax, float ay, float az, boolean moving) {}
    @Override public void onOrientation(float azimuthDeg) {}

    // --- Animación de colores ---
    private void updateButtonColors(float lux) {
        boolean newDark = lux < 50f;
        if (newDark != darkMode) {
            darkMode = newDark;
            if (darkMode) {
                // 🌙 Modo oscuro
                animateButtonColors(btnCheckIn, "#FFA726", "#455A64", "#FFFFFF");
                animateButtonColors(btnMap, "#66BB6A", "#455A64", "#FFFFFF");
                animateButtonColors(btnSensors, "#FFEE58", "#607D8B", "#FFFFFF");
                animateButtonColors(btnHistory, "#29B6F6", "#607D8B", "#FFFFFF");
            } else {
                // 🌞 Modo claro
                animateButtonColors(btnCheckIn, "#455A64", "#FFA726", "#FFFFFF");
                animateButtonColors(btnMap, "#455A64", "#66BB6A", "#FFFFFF");
                animateButtonColors(btnSensors, "#607D8B", "#FFEE58", "#000000");
                animateButtonColors(btnHistory, "#607D8B", "#29B6F6", "#FFFFFF");
            }
        }
    }

    private void animateButtonColors(Button button, String oldBg, String newBg, String textColor) {
        int colorFrom = Color.parseColor(oldBg);
        int colorTo = Color.parseColor(newBg);

        ObjectAnimator colorAnim = ObjectAnimator.ofObject(
                button,
                "backgroundColor",
                new ArgbEvaluator(),
                colorFrom,
                colorTo
        );
        colorAnim.setDuration(300);
        colorAnim.start();

        button.setTextColor(Color.parseColor(textColor));
    }
}
