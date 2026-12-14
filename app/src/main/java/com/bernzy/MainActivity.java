package com.bernzy;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.TextView;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import org.jetbrains.annotations.Nullable;

public class MainActivity extends Activity {

    private static final int REQUEST_CODE_RUNTIME_PERMISSION = 1000;
    private static final int REQUEST_CODE_OVERLAY_PERMISSION = 1234;
    private int startupPermissionIndex = 0;
    private boolean permissionFlowStarted = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            System.loadLibrary("native");
        } catch (LinkageError error) {
            showStartupError(error);
            return;
        }

        try {
            new LoginActivity(MainActivity.this);
        } catch (RuntimeException | LinkageError error) {
            showStartupError(error);
            return;
        }

        // Deixa o primeiro frame do app aparecer antes de abrir qualquer tela do sistema.
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!isFinishing()) startStartupPermissionFlow();
            }
        }, 4200L);
    }

    private void showStartupError(Throwable error) {
        String detail = error.getMessage();
        if (detail == null || detail.trim().isEmpty()) {
            detail = error.getClass().getSimpleName();
        }
        TextView message = new TextView(this);
        message.setGravity(Gravity.CENTER);
        message.setTextColor(Color.WHITE);
        message.setBackgroundColor(Color.rgb(18, 18, 22));
        message.setPadding(32, 32, 32, 32);
        message.setText("Falha ao iniciar um componente do app.\n\n"
                + detail + "\n\nEnvie esta mensagem para ajudar a identificar o erro.");
        setContentView(message);
    }

    private void startStartupPermissionFlow() {
        if (permissionFlowStarted) return;
        permissionFlowStarted = true;
        startupPermissionIndex = 0;
        requestNextStartupPermission();
    }

    private void requestNextStartupPermission() {
        if (isFinishing()) return;

        String[] permissions;
        if (Build.VERSION.SDK_INT >= 33) {
            permissions = new String[]{Manifest.permission.ACCESS_FINE_LOCATION};
        } else {
            permissions = new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.READ_EXTERNAL_STORAGE
            };
        }

        while (startupPermissionIndex < permissions.length) {
            String permission = permissions[startupPermissionIndex++];
            if (ContextCompat.checkSelfPermission(this, permission)
                    == PackageManager.PERMISSION_GRANTED) {
                continue;
            }
            ActivityCompat.requestPermissions(this,
                    new String[]{permission}, REQUEST_CODE_RUNTIME_PERMISSION);
            return;
        }

        requestOverlayPermission();
    }

    private void requestOverlayPermission() {
        if (Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this)) return;
        try {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, REQUEST_CODE_OVERLAY_PERMISSION);
        } catch (ActivityNotFoundException ignored) {
            // Em algumas ROMs o painel de sobreposição do sistema não está disponível.
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                          int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_RUNTIME_PERMISSION) {
            requestNextStartupPermission();
        }
    }
}
