package com.example.heartrateble;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.OutputStream;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class MainActivity extends Activity implements SensorEventListener {

    private static final int PORT = 10000;

    private SensorManager sensorManager;
    private Sensor heartRateSensor;
    private volatile int currentHeartRate = 0;

    private volatile boolean serverRunning = false;
    private ServerSocket serverSocket;
    private Thread acceptThread;
    private Thread sendThread;
    private final CopyOnWriteArrayList<Socket> clients = new CopyOnWriteArrayList<>();

    private TextView tvHeartRate;
    private TextView tvStatus;
    private TextView tvIp;
    private Button btnToggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        float d = getResources().getDisplayMetrics().density;
        int padH = (int) (36 * d);
        int padV = (int) (16 * d);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF000000);
        root.setGravity(Gravity.CENTER);
        root.setPadding(padH, padV, padH, padV);

        tvHeartRate = new TextView(this);
        tvHeartRate.setText("--");
        tvHeartRate.setTextSize(56);
        tvHeartRate.setTextColor(0xFFFF4444);
        tvHeartRate.setGravity(Gravity.CENTER);
        root.addView(tvHeartRate);

        TextView tvUnit = new TextView(this);
        tvUnit.setText("BPM");
        tvUnit.setTextSize(13);
        tvUnit.setTextColor(0xFF888888);
        tvUnit.setGravity(Gravity.CENTER);
        root.addView(tvUnit);

        tvStatus = new TextView(this);
        tvStatus.setText("服务：已停止");
        tvStatus.setTextSize(11);
        tvStatus.setTextColor(0xFFAAAAAA);
        tvStatus.setGravity(Gravity.CENTER);
        tvStatus.setPadding(0, (int)(12*d), 0, 0);
        root.addView(tvStatus);

        tvIp = new TextView(this);
        tvIp.setText("");
        tvIp.setTextSize(10);
        tvIp.setTextColor(0xFF666666);
        tvIp.setGravity(Gravity.CENTER);
        tvIp.setPadding(0, (int)(4*d), 0, 0);
        root.addView(tvIp);

        btnToggle = new Button(this);
        btnToggle.setText("开始广播");
        btnToggle.setTextSize(14);
        btnToggle.setTextColor(0xFFFFFFFF);
        btnToggle.setBackgroundColor(0xFF4CAF50);
        btnToggle.setPadding((int)(20*d), (int)(8*d), (int)(20*d), (int)(8*d));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        bp.topMargin = (int)(16*d);
        btnToggle.setLayoutParams(bp);
        btnToggle.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { toggleServer(); }
        });
        root.addView(btnToggle);

        setContentView(root);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requestPermissions(new String[]{Manifest.permission.BODY_SENSORS}, 1);
        } else {
            initSensor();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        initSensor();
    }

    private void initSensor() {
        try {
            sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
            heartRateSensor = sensorManager.getDefaultSensor(Sensor.TYPE_HEART_RATE);
            if (heartRateSensor != null) {
                sensorManager.registerListener(this, heartRateSensor, SensorManager.SENSOR_DELAY_NORMAL);
            }
        } catch (Exception ignored) {}
    }

    private void toggleServer() {
        if (serverRunning) {
            stopServer();
        } else {
            startServer();
        }
    }

    private void startServer() {
        serverRunning = true;
        btnToggle.setText("停止广播");
        btnToggle.setBackgroundColor(0xFFE53935);
        tvStatus.setText("服务：启动中...");
        tvIp.setText(getIPAddress());

        acceptThread = new Thread(new Runnable() {
            @Override public void run() {
                try {
                    serverSocket = new ServerSocket(PORT);
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            tvStatus.setText("服务：监听 :" + PORT + "  连接:" + clients.size());
                        }
                    });
                    while (serverRunning) {
                        try {
                            Socket client = serverSocket.accept();
                            clients.add(client);
                            runOnUiThread(new Runnable() {
                                @Override public void run() {
                                    tvStatus.setText("服务：监听 :" + PORT + "  连接:" + clients.size());
                                }
                            });
                        } catch (Exception e) {
                            if (serverRunning) {
                                runOnUiThread(new Runnable() {
                                    @Override public void run() { tvStatus.setText("服务：接受连接失败"); }
                                });
                            }
                            break;
                        }
                    }
                } catch (Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override public void run() { tvStatus.setText("服务：端口被占用"); }
                    });
                    serverRunning = false;
                }
            }
        });
        acceptThread.start();

        sendThread = new Thread(new Runnable() {
            @Override public void run() {
                while (serverRunning) {
                    try {
                        String msg = currentHeartRate + "\n";
                        byte[] data = msg.getBytes("UTF-8");
                        for (Socket s : clients) {
                            try {
                                if (s.isConnected()) {
                                    OutputStream os = s.getOutputStream();
                                    os.write(data);
                                    os.flush();
                                }
                            } catch (Exception e) {
                                clients.remove(s);
                                try { s.close(); } catch (Exception ignored) {}
                                runOnUiThread(new Runnable() {
                                    @Override public void run() {
                                        tvStatus.setText("服务：监听 :" + PORT + "  连接:" + clients.size());
                                    }
                                });
                            }
                        }
                    } catch (Exception ignored) {}
                    try { Thread.sleep(1000); } catch (InterruptedException e) { break; }
                }
            }
        });
        sendThread.start();
    }

    private void stopServer() {
        serverRunning = false;
        btnToggle.setText("开始广播");
        btnToggle.setBackgroundColor(0xFF4CAF50);
        tvStatus.setText("服务：已停止");
        tvIp.setText("");

        try { if (serverSocket != null) serverSocket.close(); } catch (Exception ignored) {}
        for (Socket s : clients) {
            try { s.close(); } catch (Exception ignored) {}
        }
        clients.clear();
        if (acceptThread != null) acceptThread.interrupt();
        if (sendThread != null) sendThread.interrupt();
    }

    private String getIPAddress() {
        try {
            List<NetworkInterface> ifaces = Collections.list(NetworkInterface.getNetworkInterfaces());
            for (NetworkInterface iface : ifaces) {
                for (InetAddress addr : Collections.list(iface.getInetAddresses())) {
                    if (!addr.isLoopbackAddress() && addr.getAddress().length == 4) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (Exception ignored) {}
        return "获取IP失败";
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_HEART_RATE) {
            int hr = (int) event.values[0];
            if (hr > 0) {
                currentHeartRate = hr;
                final int finalHr = hr;
                runOnUiThread(new Runnable() {
                    @Override public void run() { tvHeartRate.setText(String.valueOf(finalHr)); }
                });
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopServer();
        try { if (sensorManager != null) sensorManager.unregisterListener(this); } catch (Exception ignored) {}
    }
}
