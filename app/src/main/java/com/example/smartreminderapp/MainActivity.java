package com.example.smartreminderapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private EditText etTitle, etDescription, etTime;
    private TextView tvLocation;
    private Spinner spinnerStatus;
    private Button btnGetLocation, btnAddReminder, btnViewReminders;

    private FusedLocationProviderClient fusedLocationClient;
    private double latitude = 0.0, longitude = 0.0;
    private static final int LOCATION_PERMISSION_CODE = 100;
    private static final int NOTIFICATION_PERMISSION_CODE = 101;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Link views
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etTime = findViewById(R.id.etTime);
        tvLocation = findViewById(R.id.tvLocation);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        btnGetLocation = findViewById(R.id.btnGetLocation);
        btnAddReminder = findViewById(R.id.btnAddReminder);
        btnViewReminders = findViewById(R.id.btnViewReminders);

        // Status spinner (65 % 3 = 2 → status)
        String[] statusOptions = {"Pending", "Completed", "Cancelled", "In Progress"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, statusOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapter);

        // Request notification permission (Android 13+)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_CODE);
            }
        }

        // Start WorkManager — 65 % 4 = 1 → 10 minutes
        scheduleReminderWorker();

        // Get Location button
        btnGetLocation.setOnClickListener(v -> getLocation());

        // Add Reminder button
        btnAddReminder.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String desc = etDescription.getText().toString().trim();
            String time = etTime.getText().toString().trim();
            String status = spinnerStatus.getSelectedItem().toString();
            String location = (latitude == 0.0 && longitude == 0.0)
                    ? "Not Set"
                    : "Lat: " + latitude + ", Lon: " + longitude;

            if (title.isEmpty() || desc.isEmpty() || time.isEmpty()) {
                Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean inserted = dbHelper.insertReminder(title, desc, time, location, status);
            if (inserted) {
                Toast.makeText(this, "Reminder added successfully!", Toast.LENGTH_SHORT).show();
                etTitle.setText("");
                etDescription.setText("");
                etTime.setText("");
                tvLocation.setText("Location: Not set");
                latitude = 0.0;
                longitude = 0.0;
            } else {
                Toast.makeText(this, "Failed to add reminder.", Toast.LENGTH_SHORT).show();
            }
        });

        // View Reminders button
        btnViewReminders.setOnClickListener(v ->
                startActivity(new Intent(this, ViewRemindersActivity.class)));
    }

    private void getLocation() {
        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE);
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        latitude = location.getLatitude();
                        longitude = location.getLongitude();
                        tvLocation.setText("Lat: " + latitude + "\nLon: " + longitude);
                    } else {
                        Toast.makeText(this,
                                "Location unavailable. Try again.",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void scheduleReminderWorker() {
        // 65 % 4 = 1 → 10 minutes
        PeriodicWorkRequest workRequest =
                new PeriodicWorkRequest.Builder(ReminderWorker.class, 10, TimeUnit.MINUTES)
                        .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "ReminderWork_65",
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
        );
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_CODE
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getLocation();
        }
    }
}