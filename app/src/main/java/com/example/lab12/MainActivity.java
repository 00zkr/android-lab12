package com.example.lab12;

import android.Manifest;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {
    private static final int LOCATION_PERMISSION_REQUEST = 200;

    private GoogleMap map;
    private Marker currentMarker;
    private LocationManager locationManager;
    private TextView status;

    private final LocationListener locationListener = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location location) {
            showPosition(new LatLng(location.getLatitude(), location.getLongitude()), "Current position");
        }

        @Override
        public void onProviderDisabled(@NonNull String provider) {
            buildAlertMessageNoGps();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        status = findViewById(R.id.status);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        findViewById(R.id.demoMarker).setOnClickListener(v -> showPosition(new LatLng(33.5731, -7.5898), "Casablanca demo"));
        findViewById(R.id.requestPermission).setOnClickListener(v -> enableLocationUpdates());

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        map = googleMap;
        status.setText("Map ready: waiting for location permission");

        LatLng sydney = new LatLng(-34, 151);
        map.addMarker(new MarkerOptions().position(sydney).title("Marker in Sydney"));
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(sydney, 10f));
        Toast.makeText(this, "Map Ready", Toast.LENGTH_SHORT).show();

        enableLocationUpdates();
    }

    private void enableLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST
            );
            return;
        }

        if (map != null) {
            map.setMyLocationEnabled(true);
        }

        boolean gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        boolean networkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        if (!gpsEnabled && !networkEnabled) {
            buildAlertMessageNoGps();
            status.setText("Location provider disabled");
            return;
        }

        try {
            String provider = networkEnabled ? LocationManager.NETWORK_PROVIDER : LocationManager.GPS_PROVIDER;
            locationManager.requestLocationUpdates(provider, 1000, 50, locationListener);
            Location lastLocation = locationManager.getLastKnownLocation(provider);
            if (lastLocation != null) {
                showPosition(new LatLng(lastLocation.getLatitude(), lastLocation.getLongitude()), "Last known position");
            } else {
                status.setText("Location enabled: tap demo marker while waiting for GPS");
            }
        } catch (SecurityException exception) {
            status.setText("Location permission is required");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Permission granted", Toast.LENGTH_SHORT).show();
            enableLocationUpdates();
        } else {
            Toast.makeText(this, "Permission denied", Toast.LENGTH_LONG).show();
            status.setText("Permission denied: map remains in demo mode");
        }
    }

    private void showPosition(LatLng position, String title) {
        if (map == null) {
            status.setText("Map is still loading");
            return;
        }

        if (currentMarker == null) {
            currentMarker = map.addMarker(new MarkerOptions().position(position).title(title));
        } else {
            currentMarker.setPosition(position);
            currentMarker.setTitle(title);
        }

        map.animateCamera(CameraUpdateFactory.newLatLngZoom(position, 15f));
        status.setText(title + "\nLatitude: " + position.latitude + "\nLongitude: " + position.longitude + "\nZoom: 15");
    }

    private void buildAlertMessageNoGps() {
        final AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Your GPS seems to be disabled, do you want to enable it?")
                .setCancelable(false)
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    public void onClick(final DialogInterface dialog, final int id) {
                        startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    public void onClick(final DialogInterface dialog, final int id) {
                        dialog.cancel();
                    }
                });
        final AlertDialog alert = builder.create();
        alert.show();
    }
}
