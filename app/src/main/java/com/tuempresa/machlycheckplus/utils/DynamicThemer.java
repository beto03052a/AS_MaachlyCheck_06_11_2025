package com.tuempresa.machlycheckplus.utils;

import android.app.Activity;
import android.view.View;

import com.tuempresa.machlycheckplus.R;

public class DynamicThemer {

    // Umbral simple: < 50 lux = oscuro; >= 50 lux = claro
    public static void applyLight(Activity activity, View root, float lux) {
        if (root == null) return;
        if (lux < 50f) {
            root.setBackgroundResource(R.drawable.bg_dark_solid);
            // (Opcional) puedes también cambiar status bar/nav bar a tonos oscuros aquí
        } else {
            root.setBackgroundResource(R.drawable.bg_gradient);
        }
    }
}
