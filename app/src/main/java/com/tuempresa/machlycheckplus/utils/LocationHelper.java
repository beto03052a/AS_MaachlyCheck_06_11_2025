package com.tuempresa.machlycheckplus.utils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.location.Location;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.function.Consumer;

public class LocationHelper {
    private final FusedLocationProviderClient client;

    public LocationHelper(Context ctx) {
        client = LocationServices.getFusedLocationProviderClient(ctx);
    }

    @SuppressLint("MissingPermission")
    public void getLastLocation(Consumer<Location> callback) {
        client.getLastLocation().addOnSuccessListener(callback::accept)
                .addOnFailureListener(e -> callback.accept(null));
    }
}
