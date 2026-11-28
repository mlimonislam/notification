 public static final String CHANNEL_ID = "temp_channel";

    private boolean isWarned30 = false;
    private boolean isWarned40 = false;

    
 private void createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Alerts", NotificationManager.IMPORTANCE_HIGH
            );
            Context context = getContext();
            if (context != null) {
                NotificationManager manager = context.getSystemService(NotificationManager.class);
                if (manager != null) {
                    manager.createNotificationChannel(channel);
                }
            }
        }
    }


    public void checkAndSendNotification(Context context, float currentTemp) {
        // Android 13+ পারমিশন না থাকলে চাওয়া হবে
        if (Build.VERSION.SDK_INT >= 33 && ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            if (getActivity() != null) {
                ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
            return;
        }

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);

        // ৪০°C বা তার বেশি হলে Danger Alert (একবার)
        if (currentTemp >= 40.0f) {
            if (!isWarned40) {
                NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle("🚨 Danger: Extreme High Temp!")
                        .setContentText("ESP32 Sensor-এ তাপমাত্রা " + currentTemp + "°C এ পৌঁছেছে!")
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true);

                if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED || Build.VERSION.SDK_INT < 33) {
                    notificationManager.notify(1002, builder.build());
                    isWarned40 = true;
                    isWarned30 = true;
                }
            }
        }
        // ৩০°C থেকে ৩৯.৯°C হলে Warning Alert (একবার)
        else if (currentTemp >= 30.0f) {
            isWarned40 = false; // ৪০-এর নিচে নামলে রিসেট
            if (!isWarned30) {
                NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle("⚠️ Warning: High Temperature!")
                        .setContentText("ESP32 Sensor-এ তাপমাত্রা " + currentTemp + "°C পাওয়া গেছে!")
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true);

                if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED || Build.VERSION.SDK_INT < 33) {
                    notificationManager.notify(1001, builder.build());
                    isWarned30 = true;
                }
            }
        }
        // ৩০°C এর নিচে নামলে সব রিসেট
        else {
            isWarned30 = false;
            isWarned40 = false;
        }
    }
    
