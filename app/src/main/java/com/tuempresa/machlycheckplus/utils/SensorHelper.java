package com.tuempresa.machlycheckplus.utils;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

public class SensorHelper implements SensorEventListener {

    public interface Listener {
        void onLight(float lux);
        void onAccel(float ax, float ay, float az, boolean moving);
        void onOrientation(float azimuthDeg);
    }

    private final SensorManager sm;
    private final Sensor light, accel, magnet;
    private final Listener listener;

    private float[] gravity = new float[3];
    private float[] geomag = new float[3];
    private boolean hasGravity = false, hasGeomag = false;

    public SensorHelper(Context ctx, Listener listener) {
        this.listener = listener;
        sm = (SensorManager) ctx.getSystemService(Context.SENSOR_SERVICE);
        light = sm.getDefaultSensor(Sensor.TYPE_LIGHT);
        accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        magnet = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
    }

    public void start() {
        if (light != null) sm.registerListener(this, light, SensorManager.SENSOR_DELAY_UI);
        if (accel != null) sm.registerListener(this, accel, SensorManager.SENSOR_DELAY_UI);
        if (magnet != null) sm.registerListener(this, magnet, SensorManager.SENSOR_DELAY_UI);
    }

    public void stop() {
        sm.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_LIGHT) {
            if (listener != null) listener.onLight(event.values[0]);
        } else if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float ax = event.values[0], ay = event.values[1], az = event.values[2];
            boolean moving = Math.sqrt(ax*ax + ay*ay + az*az) > 11.5; // umbral simple
            if (listener != null) listener.onAccel(ax, ay, az, moving);
            System.arraycopy(event.values, 0, gravity, 0, 3);
            hasGravity = true;
        } else if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            System.arraycopy(event.values, 0, geomag, 0, 3);
            hasGeomag = true;
        }

        if (hasGravity && hasGeomag) {
            float R[] = new float[9];
            float I[] = new float[9];
            if (SensorManager.getRotationMatrix(R, I, gravity, geomag)) {
                float[] orient = new float[3];
                SensorManager.getOrientation(R, orient);
                float azimuth = (float) Math.toDegrees(orient[0]);
                if (azimuth < 0) azimuth += 360;
                if (listener != null) listener.onOrientation(azimuth);
            }
        }
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}
