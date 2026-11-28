package com.notifica.notification;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class MainActivity extends AppCompatActivity {

    public static final String CHANNEL_ID = "temp_channel";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ১. চ্যানেল তৈরি
        createChannel();

        // ২. বাটন ক্লিক
        Button btnNotify = findViewById(R.id.btnShowNotification);
        btnNotify.setOnClickListener(v -> checkAndSendNotification(this, 42.5f));
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Alerts", NotificationManager.IMPORTANCE_HIGH
            );
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    public void checkAndSendNotification(Context context, float currentTemp) {
        // Android 13+ পারমিশন না থাকলে চাওয়া হবে
        if (Build.VERSION.SDK_INT >= 33 && ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            return;
        }

        // তাপমাত্রা ৪০°C বা বেশি হলে নোটিফিকেশন শো করবে
        if (currentTemp >= 40.0f) {
            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle("⚠️ Alert: High Temperature!")
                    .setContentText("ESP32 Sensor-এ তাপমাত্রা " + currentTemp + "°C পাওয়া গেছে!")
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true);

            NotificationManagerCompat.from(context).notify(1001, builder.build());
        }
    }
}
