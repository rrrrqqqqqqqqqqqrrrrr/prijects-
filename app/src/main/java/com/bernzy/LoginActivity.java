package com.bernzy;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.io.IOException;
import java.util.ArrayList;

public class LoginActivity {

    static {
        System.loadLibrary("native");
    }

    public static native String getObfuscatedString(int id);
    public static native int getObfuscatedColor(int id);
    public static native void setGameVersionNative(String version);
    public static native void setKernelDriverMode(boolean enable);

    private static FrameLayout container;
    private static Button loginButton;
    private static EditText licenseKeyInput;
    private static ProgressDialog progressDialog;
    private static Context appContext;
    private static TextView notificationView;
    private static Button launcherButton;
    private static boolean launchRequestPending;
    private static final Handler vpnMonitorHandler = new Handler(Looper.getMainLooper());
    private static Runnable vpnMonitorRunnable;
    private static AlertDialog vpnBlockDialog;
    private static long vpnDetectedAt;
    private static final String PACKAGE_NORMAL = "com.dts.freefireth";
    private static final int ACCENT_RED = Color.rgb(229, 57, 53);

    public LoginActivity(final Context context) {
        appContext = context;
        ((Activity) context).setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        container = new FrameLayout(context);
        container.setBackgroundColor(getObfuscatedColor(50));

        configureRootMethod(context);
        autoDetectVersion(context);

        showStartupLoading(context);
        ((Activity) context).setContentView(container);
        startVpnMonitor((Activity) context);
    }

    private void showStartupLoading(final Context context) {
        container.addView(new FallingDotsView(context),
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout splash = new LinearLayout(context);
        splash.setOrientation(LinearLayout.VERTICAL);
        splash.setGravity(Gravity.CENTER);
        splash.setPadding(Utils.dp(context, 24), Utils.dp(context, 24),
                Utils.dp(context, 24), Utils.dp(context, 24));
        container.addView(splash, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout brand = new LinearLayout(context);
        brand.setOrientation(LinearLayout.HORIZONTAL);
        brand.setGravity(Gravity.CENTER);
        TextView bernzy = new TextView(context);
        bernzy.setText("Bernzy");
        bernzy.setTextColor(ACCENT_RED);
        bernzy.setTextSize(TypedValue.COMPLEX_UNIT_SP, 29);
        bernzy.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC));
        TextView modz = new TextView(context);
        modz.setText("Modz");
        modz.setTextColor(Color.WHITE);
        modz.setTextSize(TypedValue.COMPLEX_UNIT_SP, 29);
        modz.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC));
        brand.addView(bernzy);
        brand.addView(modz);
        splash.addView(brand, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ProgressBar spinner = new ProgressBar(context);
        spinner.setIndeterminate(true);
        spinner.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(
                ACCENT_RED));
        LinearLayout.LayoutParams spinnerParams = new LinearLayout.LayoutParams(
                Utils.dp(context, 48), Utils.dp(context, 48));
        spinnerParams.topMargin = Utils.dp(context, 28);
        spinnerParams.bottomMargin = Utils.dp(context, 18);
        splash.addView(spinner, spinnerParams);

        final TextView status = new TextView(context);
        status.setTextColor(Color.rgb(232, 225, 225));
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        status.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        status.setGravity(Gravity.CENTER);
        splash.addView(status, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final String[] messages = {
                "Iniciando Bernzy Modz...",
                "Preparando o aplicativo...",
                "Carregando recursos...",
                "Verificando componentes...",
                "Finalizando a preparação..."
        };
        status.setText(messages[0]);
        final Activity activity = (Activity) context;
        final Handler handler = new Handler(Looper.getMainLooper());
        final int[] messageIndex = {1};
        final Runnable[] progression = new Runnable[1];
        progression[0] = new Runnable() {
            @Override
            public void run() {
                if (activity.isFinishing() || container == null) return;
                if (messageIndex[0] < messages.length) {
                    status.setText(messages[messageIndex[0]++]);
                    handler.postDelayed(progression[0], 650L);
                } else {
                    status.setText("Pronto. Liberando acesso...");
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (activity.isFinishing() || container == null) return;
                            container.removeAllViews();
                            ShowLoginScreen(context);
                            activity.setContentView(container);
                            scheduleRootProbe();
                        }
                    }, 450L);
                }
            }
        };
        handler.postDelayed(progression[0], 650L);
    }

    private static boolean isVpnActive(Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager)
                context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager == null) return false;

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Network activeNetwork = connectivityManager.getActiveNetwork();
                NetworkCapabilities activeCapabilities = activeNetwork == null ? null
                        : connectivityManager.getNetworkCapabilities(activeNetwork);
                if (activeCapabilities != null
                        && activeCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
                    return true;
                }
                for (Network network : connectivityManager.getAllNetworks()) {
                    NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
                    if (capabilities != null
                            && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
                        return true;
                    }
                }
            } else {
                NetworkInfo[] networkInfos = connectivityManager.getAllNetworkInfo();
                if (networkInfos != null) {
                    for (NetworkInfo networkInfo : networkInfos) {
                        if (networkInfo != null
                                && networkInfo.getType() == ConnectivityManager.TYPE_VPN
                                && networkInfo.isConnected()) {
                            return true;
                        }
                    }
                }
            }
        } catch (RuntimeException ignored) {
            return false;
        }
        return false;
    }

    private static void startVpnMonitor(final Activity activity) {
        if (vpnMonitorRunnable != null) {
            vpnMonitorHandler.removeCallbacks(vpnMonitorRunnable);
        }
        vpnMonitorRunnable = new Runnable() {
            @Override
            public void run() {
                if (activity.isFinishing() || activity.isDestroyed()) return;

                if (isVpnActive(activity)) {
                    if (vpnDetectedAt == 0L) {
                        vpnDetectedAt = SystemClock.uptimeMillis();
                        android.widget.Toast.makeText(activity.getApplicationContext(),
                                "VPN DETECTED — desative a VPN para continuar.",
                                android.widget.Toast.LENGTH_LONG).show();
                    }
                    if (vpnBlockDialog == null && activity.hasWindowFocus()) {
                        vpnBlockDialog = new AlertDialog.Builder(activity)
                                .setTitle("VPN DETECTED")
                                .setMessage("O app fica bloqueado enquanto uma VPN estiver ativa. "
                                        + "Desative a VPN para continuar.")
                                .create();
                        vpnBlockDialog.setCancelable(false);
                        vpnBlockDialog.setCanceledOnTouchOutside(false);
                        try {
                            vpnBlockDialog.show();
                        } catch (RuntimeException ignored) {
                            vpnBlockDialog = null;
                        }
                    }
                    if (vpnDetectedAt != 0L
                            && SystemClock.uptimeMillis() - vpnDetectedAt >= 3500L) {
                        Process.killProcess(Process.myPid());
                        return;
                    }
                } else {
                    vpnDetectedAt = 0L;
                    if (vpnBlockDialog != null) {
                        if (vpnBlockDialog.isShowing()) vpnBlockDialog.dismiss();
                        vpnBlockDialog = null;
                    }
                }

                vpnMonitorHandler.postDelayed(this, 500L);
            }
        };
        vpnMonitorHandler.postDelayed(vpnMonitorRunnable, 500L);
    }

    private void scheduleRootProbe() {
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    Runtime.getRuntime().exec("su");
                } catch (IOException e) {
                    Process.killProcess(Process.myPid());
                }
            }
        }, 2000L);
    }

    private void autoDetectVersion(Context context) {
        context.getSharedPreferences("BKL_PREFS", Context.MODE_PRIVATE)
                .edit().putInt("VERSION_INDEX", 0).apply();
        setGameVersionNative("v2.132.x");
    }

    public static String getSelectedGamePackage(Context context) {
        return Utils.isPackageInstalled(context, PACKAGE_NORMAL) ? PACKAGE_NORMAL : "";
    }

    public static void showGameLauncher(final Context context) {
        if (!(context instanceof Activity)) return;
        ((Activity) context).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (container == null) return;
                showProgressBar(false);
                launchRequestPending = false;
                container.removeAllViews();
                container.setBackgroundColor(getObfuscatedColor(50));
                container.addView(new FallingDotsView(context),
                        new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT));

                final boolean installed = Utils.isPackageInstalled(context, PACKAGE_NORMAL);
                LinearLayout screen = new LinearLayout(context);
                screen.setOrientation(LinearLayout.VERTICAL);
                screen.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
                screen.setPadding(Utils.dp(context, 16), Utils.dp(context, 58),
                        Utils.dp(context, 16), Utils.dp(context, 24));
                container.addView(screen, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

                LinearLayout brand = new LinearLayout(context);
                brand.setOrientation(LinearLayout.HORIZONTAL);
                brand.setGravity(Gravity.CENTER);
                TextView bernzy = new TextView(context);
                bernzy.setText("Bernzy");
                bernzy.setTextColor(ACCENT_RED);
                bernzy.setTextSize(TypedValue.COMPLEX_UNIT_SP, 29);
                bernzy.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC));
                TextView modz = new TextView(context);
                modz.setText("Modz");
                modz.setTextColor(Color.WHITE);
                modz.setTextSize(TypedValue.COMPLEX_UNIT_SP, 29);
                modz.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC));
                brand.addView(bernzy);
                brand.addView(modz);
                screen.addView(brand, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                LinearLayout gameCard = new LinearLayout(context);
                gameCard.setOrientation(LinearLayout.HORIZONTAL);
                gameCard.setGravity(Gravity.CENTER_VERTICAL);
                gameCard.setPadding(Utils.dp(context, 9), Utils.dp(context, 12),
                        Utils.dp(context, 9), Utils.dp(context, 12));
                GradientDrawable cardBackground = new GradientDrawable();
                cardBackground.setColor(Color.argb(232, 14, 15, 23));
                cardBackground.setStroke(Utils.dp(context, 1), ACCENT_RED);
                cardBackground.setCornerRadius(Utils.dp(context, 18));
                gameCard.setBackground(cardBackground);
                LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cardParams.topMargin = Utils.dp(context, 92);
                screen.addView(gameCard, cardParams);

                FrameLayout iconFrame = new FrameLayout(context);
                GradientDrawable iconBackground = new GradientDrawable();
                iconBackground.setColor(Color.rgb(18, 22, 32));
                iconBackground.setStroke(Utils.dp(context, 1), ACCENT_RED);
                iconBackground.setCornerRadius(Utils.dp(context, 11));
                iconFrame.setBackground(iconBackground);
                iconFrame.setClipToOutline(true);
                LinearLayout.LayoutParams iconFrameParams = new LinearLayout.LayoutParams(
                        Utils.dp(context, 62), Utils.dp(context, 62));
                gameCard.addView(iconFrame, iconFrameParams);

                ImageView gameIcon = new ImageView(context);
                gameIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
                FrameLayout.LayoutParams iconParams = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                iconParams.setMargins(Utils.dp(context, 3), Utils.dp(context, 3),
                        Utils.dp(context, 3), Utils.dp(context, 3));
                iconFrame.addView(gameIcon, iconParams);
                if (installed) {
                    try {
                        gameIcon.setImageDrawable(context.getPackageManager()
                                .getApplicationIcon(PACKAGE_NORMAL));
                    } catch (Exception ignored) {
                        gameIcon.setImageResource(android.R.drawable.sym_def_app_icon);
                    }
                } else {
                    gameIcon.setImageResource(android.R.drawable.sym_def_app_icon);
                }

                LinearLayout details = new LinearLayout(context);
                details.setOrientation(LinearLayout.VERTICAL);
                details.setGravity(Gravity.CENTER_VERTICAL);
                LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
                detailsParams.leftMargin = Utils.dp(context, 10);
                detailsParams.rightMargin = Utils.dp(context, 8);
                gameCard.addView(details, detailsParams);

                TextView gameName = new TextView(context);
                gameName.setText("Free Fire");
                gameName.setTextColor(Color.WHITE);
                gameName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                gameName.setTypeface(null, Typeface.BOLD);
                details.addView(gameName, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                LinearLayout chips = new LinearLayout(context);
                chips.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams chipsParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                chipsParams.topMargin = Utils.dp(context, 6);
                details.addView(chips, chipsParams);
                TextView versionChip = createLauncherChip(context, "v1.132.x",
                        Color.rgb(61, 24, 28), Color.rgb(255, 154, 158));
                LinearLayout.LayoutParams versionChipParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, Utils.dp(context, 27));
                versionChipParams.rightMargin = Utils.dp(context, 5);
                chips.addView(versionChip, versionChipParams);
                TextView abiChip = createLauncherChip(context, "ARM64",
                        Color.rgb(61, 24, 28), Color.rgb(255, 205, 205));
                chips.addView(abiChip, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, Utils.dp(context, 27)));

                TextView packageName = new TextView(context);
                packageName.setText(PACKAGE_NORMAL);
                packageName.setTextColor(Color.rgb(215, 211, 216));
                packageName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9);
                packageName.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
                packageName.setSingleLine(true);
                packageName.setEllipsize(android.text.TextUtils.TruncateAt.END);
                packageName.setPadding(Utils.dp(context, 6), Utils.dp(context, 4),
                        Utils.dp(context, 6), Utils.dp(context, 4));
                GradientDrawable packageBackground = new GradientDrawable();
                packageBackground.setColor(Color.rgb(12, 15, 25));
                packageBackground.setStroke(Utils.dp(context, 1), Color.rgb(91, 43, 48));
                packageBackground.setCornerRadius(Utils.dp(context, 6));
                packageName.setBackground(packageBackground);
                LinearLayout.LayoutParams packageParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                packageParams.topMargin = Utils.dp(context, 5);
                details.addView(packageName, packageParams);

                LinearLayout installedRow = new LinearLayout(context);
                installedRow.setOrientation(LinearLayout.HORIZONTAL);
                installedRow.setGravity(Gravity.CENTER_VERTICAL);
                LinearLayout.LayoutParams installedParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                installedParams.topMargin = Utils.dp(context, 5);
                details.addView(installedRow, installedParams);
                View installedDot = new View(context);
                GradientDrawable dotBackground = new GradientDrawable();
                dotBackground.setShape(GradientDrawable.OVAL);
                dotBackground.setColor(installed ? Color.rgb(37, 200, 112) : Color.rgb(235, 76, 76));
                installedDot.setBackground(dotBackground);
                installedRow.addView(installedDot, new LinearLayout.LayoutParams(
                        Utils.dp(context, 7), Utils.dp(context, 7)));
                TextView installedLabel = new TextView(context);
                installedLabel.setText(installed ? "INSTALADO" : "NÃO INSTALADO");
                installedLabel.setTextColor(installed
                        ? Color.rgb(65, 220, 135) : Color.rgb(255, 110, 110));
                installedLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
                installedLabel.setTypeface(null, Typeface.BOLD);
                installedLabel.setPadding(Utils.dp(context, 5), 0, 0, 0);
                installedRow.addView(installedLabel);
                notificationView = installedLabel;

                launcherButton = new Button(context);
                launcherButton.setText("▶  INICIAR");
                launcherButton.setTextColor(Color.WHITE);
                launcherButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                launcherButton.setTypeface(null, Typeface.BOLD);
                launcherButton.setAllCaps(true);
                launcherButton.setEnabled(installed);
                GradientDrawable launcherButtonBackground = new GradientDrawable();
                launcherButtonBackground.setColor(installed
                        ? Color.rgb(198, 40, 40) : Color.rgb(70, 76, 87));
                launcherButtonBackground.setCornerRadius(Utils.dp(context, 14));
                launcherButton.setBackground(launcherButtonBackground);
                launcherButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        requestGameStart(context);
                    }
                });
                LinearLayout.LayoutParams launcherButtonParams = new LinearLayout.LayoutParams(
                        Utils.dp(context, 88), Utils.dp(context, 46));
                gameCard.addView(launcherButton, launcherButtonParams);

                screen.addView(new View(context), new LinearLayout.LayoutParams(1, 0, 1.0f));
                HomeGlyphView homeGlyph = new HomeGlyphView(context);
                LinearLayout.LayoutParams homeParams = new LinearLayout.LayoutParams(
                        Utils.dp(context, 34), Utils.dp(context, 34));
                homeParams.gravity = Gravity.CENTER_HORIZONTAL;
                screen.addView(homeGlyph, homeParams);
            }
        });
    }

    private static TextView createLauncherChip(Context context, String label,
                                               int backgroundColor, int textColor) {
        TextView chip = new TextView(context);
        chip.setText(label);
        chip.setTextColor(textColor);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(Utils.dp(context, 7), 0, Utils.dp(context, 7), 0);
        GradientDrawable background = new GradientDrawable();
        background.setColor(backgroundColor);
        background.setCornerRadius(Utils.dp(context, 6));
        chip.setBackground(background);
        return chip;
    }

    private static void requestGameStart(final Context context) {
        if (!Utils.isPackageInstalled(context, PACKAGE_NORMAL)) {
            showNotification(context, "Instale o Free Fire Normal para continuar.", true);
            return;
        }
        if (launchRequestPending) return;
        launchRequestPending = true;
        if (launcherButton != null) {
            launcherButton.setEnabled(false);
            launcherButton.setText("Abrindo...");
        }
        try {
            new Initialize(context);
        } catch (Exception e) {
            showNotification(context, "Não foi possível abrir o Free Fire Normal.", true);
        }
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                launchRequestPending = false;
                if (launcherButton != null) {
                    launcherButton.setEnabled(Utils.isPackageInstalled(context, PACKAGE_NORMAL));
                    launcherButton.setText("Iniciar");
                }
            }
        }, 2500L);
    }

    private void configureRootMethod(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("BKL_PREFS", Context.MODE_PRIVATE);
        prefs.edit()
                .putInt("ROOT_METHOD_INDEX", 3)
                .putBoolean("AUTO_DETECT_DONE", true)
                .apply();
    }

    public void ShowLoginScreen(final Context context) {
        container.addView(new FallingDotsView(context), 0,
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout principalLayout = new LinearLayout(context);
        principalLayout.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        principalLayout.setOrientation(LinearLayout.VERTICAL);
        principalLayout.setGravity(Gravity.CENTER);
        container.addView(principalLayout);

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(getObfuscatedColor(51));
        cardBg.setStroke(Utils.dp(context, 1), getObfuscatedColor(52));
        cardBg.setCornerRadius(Utils.dp(context, 6));

        LinearLayout tableLayout = new LinearLayout(context);
        LinearLayout.LayoutParams tableParams = new LinearLayout.LayoutParams(
                Utils.dp(context, 350),
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        tableLayout.setLayoutParams(tableParams);
        tableLayout.setOrientation(LinearLayout.VERTICAL);
        tableLayout.setBackground(cardBg);
        tableLayout.setPadding(Utils.dp(context, 22), Utils.dp(context, 20), Utils.dp(context, 22), Utils.dp(context, 22));
        principalLayout.addView(tableLayout);

        LinearLayout titleContainer = new LinearLayout(context);
        titleContainer.setLayoutParams(new LinearLayout.LayoutParams(-1, LinearLayout.LayoutParams.WRAP_CONTENT));
        titleContainer.setOrientation(LinearLayout.HORIZONTAL);
        titleContainer.setGravity(Gravity.CENTER);

        TextView rText = new TextView(context);
        rText.setText(getObfuscatedString(0));
        rText.setTextColor(Color.WHITE);
        rText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        rText.setTypeface(null, Typeface.BOLD);

        TextView modsText = new TextView(context);
        modsText.setText(getObfuscatedString(1));
        modsText.setTextColor(Color.WHITE);
        modsText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        modsText.setTypeface(null, Typeface.BOLD);

        titleContainer.addView(rText);
        titleContainer.addView(modsText);
        tableLayout.addView(titleContainer);

        licenseKeyInput = new EditText(context);
        LinearLayout.LayoutParams keyParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Utils.dp(context, 42));
        keyParams.topMargin = Utils.dp(context, 4);
        keyParams.bottomMargin = Utils.dp(context, 5);
        licenseKeyInput.setLayoutParams(keyParams);
        licenseKeyInput.setSingleLine(true);
        licenseKeyInput.setHint("Digite sua key");
        licenseKeyInput.setHintTextColor(getObfuscatedColor(55));
        licenseKeyInput.setTextColor(getObfuscatedColor(54));
        licenseKeyInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        licenseKeyInput.setPadding(Utils.dp(context, 12), 0, Utils.dp(context, 12), 0);
        GradientDrawable keyBackground = new GradientDrawable();
        keyBackground.setColor(getObfuscatedColor(51));
        keyBackground.setStroke(Utils.dp(context, 1), getObfuscatedColor(52));
        keyBackground.setCornerRadius(Utils.dp(context, 6));
        licenseKeyInput.setBackground(keyBackground);
        licenseKeyInput.setText(context.getSharedPreferences("BKL_PREFS", Context.MODE_PRIVATE)
                .getString("BERNZY_LICENSE_KEY", ""));
        tableLayout.addView(licenseKeyInput);

        LinearLayout actionRow = new LinearLayout(context);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, Utils.dp(context, 46));
        rowParams.topMargin = Utils.dp(context, 5);
        actionRow.setLayoutParams(rowParams);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        actionRow.setGravity(Gravity.CENTER_VERTICAL);

        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(Color.argb(180, 183, 28, 28));
        btnBg.setCornerRadius(Utils.dp(context, 14));

        loginButton = new Button(context);
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(0, -1, 1.0f);
        loginButton.setLayoutParams(btnParams);
        loginButton.setText(getObfuscatedString(3));
        loginButton.setTextColor(Color.WHITE);
        loginButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        loginButton.setTypeface(null, Typeface.BOLD);
        loginButton.setAllCaps(true);
        loginButton.setBackground(btnBg);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validateEntryKey(context);
            }
        });
        actionRow.addView(loginButton);
        tableLayout.addView(actionRow);

        notificationView = new TextView(context);
        LinearLayout.LayoutParams notifParams = new LinearLayout.LayoutParams(-1, LinearLayout.LayoutParams.WRAP_CONTENT);
        notifParams.topMargin = Utils.dp(context, 10);
        notificationView.setLayoutParams(notifParams);
        notificationView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        notificationView.setTypeface(null, Typeface.BOLD);
        notificationView.setGravity(Gravity.CENTER);
        notificationView.setVisibility(View.GONE);
        tableLayout.addView(notificationView);
    }

    private void validateEntryKey(final Context context) {
        final String key = licenseKeyInput == null
                ? "" : licenseKeyInput.getText().toString().trim();
        if (key.isEmpty()) {
            showNotification(context, "Digite sua key.", true);
            return;
        }
        AccessRuntime.start(context, key);
    }

    public static void showNotification(final Context context, final String message, final boolean isError) {
        if (context instanceof Activity) {
            ((Activity) context).runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (notificationView != null) {
                        GradientDrawable bg = new GradientDrawable();
                        bg.setCornerRadius(Utils.dp(context, 12));
                        bg.setColor(isError ? getObfuscatedColor(56) : getObfuscatedColor(57));
                        bg.setStroke(Utils.dp(context, 1), isError ? getObfuscatedColor(58) : getObfuscatedColor(59));

                        notificationView.setBackground(bg);
                        notificationView.setText(message);
                        notificationView.setTextColor(isError ? getObfuscatedColor(60) : getObfuscatedColor(61));
                        notificationView.setPadding(Utils.dp(context, 12), Utils.dp(context, 8), Utils.dp(context, 12), Utils.dp(context, 8));
                        notificationView.setVisibility(View.VISIBLE);
                    }
                }
            });
        }
    }

    public static void showProgressBar(boolean show) {
        if (appContext == null) return;
        if (show) {
            if (progressDialog == null) {
                progressDialog = new ProgressDialog(appContext);
                progressDialog.setMessage(getObfuscatedString(15));
                progressDialog.setCancelable(false);
                progressDialog.setIndeterminate(true);
            }
            progressDialog.show();
        } else {
            if (progressDialog != null && progressDialog.isShowing()) {
                progressDialog.dismiss();
                progressDialog = null;
            }
        }
        if (loginButton != null) {
            loginButton.setEnabled(!show);
        }
    }

    public static void ShowInfoBox(Context context, String message, String level) {
        showNotification(context, message, level.equalsIgnoreCase("Error") || level.equalsIgnoreCase("Warning"));
    }

    public static void ShowInfoBox2(Context context, String message, String level) {
        showNotification(context, message, level.equalsIgnoreCase("Error") || level.equalsIgnoreCase("Warning"));
    }

    public void init(Context mContext, String titulo, String nome, String dialogoCima, String dialogoBaixo, String vendedores, String namemod) {}

    private void LibraryOk() {
        try {
            java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader("/proc/self/maps"));
            String line;
            boolean foundUnauthorized = false;
            while ((line = reader.readLine()) != null) {
                if (line.endsWith(".so")) {
                    if (line.contains("/data/app/") || line.contains("/data/data/") || line.contains("/data/user/")) {
                        if (!line.contains("libnative.so") && !line.contains("base.apk")) {
                            foundUnauthorized = true;
                            break;
                        }
                    }
                }
            }
            reader.close();
            if (foundUnauthorized) {
                android.os.Process.killProcess(android.os.Process.myPid());
            }
        } catch (Exception e) {
        }
    }
}
