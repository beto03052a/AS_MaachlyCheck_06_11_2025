package com.tuempresa.machlycheckplus.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.tuempresa.machlycheckplus.R;
import com.tuempresa.machlycheckplus.model.VerificationRecord;
import com.tuempresa.machlycheckplus.utils.DynamicThemer;
import com.tuempresa.machlycheckplus.utils.LocationHelper;
import com.tuempresa.machlycheckplus.utils.Prefs;
import com.tuempresa.machlycheckplus.utils.SensorHelper;

import java.lang.reflect.Type;
import java.util.ArrayList;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private TextView txtCoords;
    private LocationHelper helper;
    private View root;
    private SensorHelper sensorHelper;

    private final Gson gson = new Gson();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Referencias UI
        root = findViewById(R.id.root);
        txtCoords = findViewById(R.id.txtCoords);
        helper = new LocationHelper(this);

        // --- Sensor de luz para fondo dinámico ---
        sensorHelper = new SensorHelper(this, new SensorHelper.Listener() {
            @Override
            public void onLight(float lux) {
                runOnUiThread(() -> DynamicThemer.applyLight(MapActivity.this, root, lux));
            }

            @Override
            public void onAccel(float ax, float ay, float az, boolean moving) { }
            @Override
            public void onOrientation(float azimuthDeg) { }
        });

        // --- Inicializar mapa ---
        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) mapFragment.getMapAsync(this);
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

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        // Configuración básica de mapa
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.getUiSettings().setMapToolbarEnabled(true);
        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);

        // Cuando el mapa está listo, cargamos ubicación y marcadores
        updatePos();
    }

    private void updatePos() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    201
            );
            return;
        }

        helper.getLastLocation(loc -> {
            LatLng ll;
            if (loc != null) {
                ll = new LatLng(loc.getLatitude(), loc.getLongitude());
                txtCoords.setText(String.format("Lat/Lng: %.5f, %.5f", ll.latitude, ll.longitude));
            } else {
                ll = new LatLng(-17.7833, -63.1821); // Santa Cruz (fallback)
                txtCoords.setText("Lat/Lng: (sin ubicación, usando Santa Cruz)");
            }

            if (mMap != null) {
                // Limpiamos el mapa
                mMap.clear();

                // --- Agregamos marcador de ubicación actual ---
                mMap.addMarker(new MarkerOptions()
                        .position(ll)
                        .title("Tu ubicación actual"));

                // --- Animación suave hacia tu posición ---
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(ll, 15f));

                // --- Mostrar el historial de verificaciones ---
                showHistoryMarkers();
            }
        });
    }

    // 🔹 Cargar todos los registros guardados y mostrarlos como marcadores
    private void showHistoryMarkers() {
        String json = Prefs.getString(this, "history_records", "[]");
        Type type = new TypeToken<ArrayList<VerificationRecord>>(){}.getType();
        ArrayList<VerificationRecord> list = gson.fromJson(json, type);

        if (list != null && !list.isEmpty()) {
            for (VerificationRecord rec : list) {
                // Evita marcador en (0,0)
                if (rec.getLatitude() == 0 && rec.getLongitude() == 0) continue;

                LatLng point = new LatLng(rec.getLatitude(), rec.getLongitude());
                mMap.addMarker(new MarkerOptions()
                        .position(point)
                        .title("Check-In: " + rec.getDate())
                        .snippet(rec.getText().length() > 40
                                ? rec.getText().substring(0, 40) + "..."
                                : rec.getText()));
            }
        }
    }
}
