package com.bernzy;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class Floater {
    public static native String getObfuscatedString(int id);
    public static native int getObfuscatedColor(int id);
    private static MSGConnection conn;
    private static Messenger remoteMessenger;
    private static final Messenger myMessenger = new Messenger(new Handler(Looper.getMainLooper(), null));
    public static native void Functions();
    public static native void ChangesID(int ID, int Value);
    public static native void ChangesString(int ID, String text);
    public static native void approveLoginFromServer();
    public static native void ftKZXivSr(Context context);
    public static native String getBase64Icon();

    public static boolean serviceTestQueued;
    private java.util.Timer timer;
    public static int SCREEN_WIDTH = 0;
    public static int SCREEN_HEIGHT = 0;

    public static int Width() {
        return SCREEN_WIDTH;
    }

    public static int Height() {
        return SCREEN_HEIGHT;
    }
    private int buttonClick = 0;
    public static int PrimaryColor;
    public static Context context;
    private static Utils utils;
    private FrameLayout rootFrame;
    private RelativeLayout rootRelative;
    private RelativeLayout collapsedRelative;
    private LinearLayout menuLayout;
    private ImageView logoImagem;
    private LinearLayout tabCima;
    private RelativeLayout tabCimaRelative;
    private TextView tituloText;
    private static TextView loginLogText;
    public static FrameLayout pagesContainer;
    public static LinearLayout tabContainer;
    private static LinearLayout settingsFooter;
    private static boolean infoTabAdded = false;
    private static TextView licenseCountdownView;
    private static long licenseExpiryMillis = -1L;
    private static final Handler licenseCountdownHandler = new Handler(Looper.getMainLooper());
    private static Runnable licenseCountdownRunnable;
    private static LinearLayout settings_features;
    public static List<LinearLayout> tabPages = new ArrayList<>();
    public static List<LinearLayout> tabButtons = new ArrayList<>();

    private static int currentTabIndex = 0;
    private LinearLayout tabBaixo;
    private RelativeLayout tabBaixoRelative;
    private Button closeButton;
    private Interpolator fastOutSlowIn = new AccelerateDecelerateInterpolator();
    private boolean isMenuExpanded = false;
    private int expandedMenuWidth;
    private int expandedMenuHeight;
    private int collapsedX;
    private int collapsedY;

    public Bitmap getBitmapFromAssets(Context context, String fileName) {
        AssetManager assetManager = context.getAssets();
        InputStream istr;
        Bitmap bitmap = null;
        try {
            istr = assetManager.open(fileName);
            bitmap = BitmapFactory.decodeStream(istr);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return bitmap;
    }

    private Bitmap base64ToBitmap(String base64Str) {
        try {
            byte[] decodedBytes = Base64.decode(base64Str, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private WindowManager windowManager;
    private WindowManager.LayoutParams windowManagerParams;

    ESPView drawView;
    WindowManager.LayoutParams windowManagerDrawViewParams;

    public static native void PxbftKZXivSr(ESPView espView, Canvas canvas, int width, int height);

    public static void toggleKeyboardFocus(boolean focusable, EditText editText) {
        try {
            if (container_features == null || context == null) return;

            WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
            View rootView = container_features.getRootView();
            WindowManager.LayoutParams lp = (WindowManager.LayoutParams) rootView.getLayoutParams();

            if (focusable) {
                lp.flags &= ~WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
                lp.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
                wm.updateViewLayout(rootView, lp);

                if (editText != null) {
                    editText.requestFocus();
                    InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.showSoftInput(editText, InputMethodManager.SHOW_IMPLICIT);
                    }
                }
            } else {
                lp.flags |= WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
                lp.flags &= ~WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
                wm.updateViewLayout(rootView, lp);

                InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.hideSoftInputFromWindow(container_features.getWindowToken(), 0);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void DrawCanvas() {
        int LAYOUT_FLAG;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else {
            LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_PHONE;
        }

        drawView = new ESPView(context);

        windowManagerDrawViewParams = new WindowManager.LayoutParams(
                -1, -1,
                this.getLayoutType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE |
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);

        windowManagerDrawViewParams.gravity = Gravity.TOP | Gravity.START;
        windowManagerDrawViewParams.x = 0;
        windowManagerDrawViewParams.y = 0;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            windowManagerDrawViewParams.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }

        windowManager.addView(drawView, windowManagerDrawViewParams);
    }

    static LinearLayout container_features;

    private int getLayoutType() {
        if (Build.VERSION.SDK_INT >= 26) { return 2038; }
        if (Build.VERSION.SDK_INT >= 24) { return 2002; }
        if (Build.VERSION.SDK_INT >= 23) { return 2005; }
        return 2003;
    }

    private int convertDP(int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics());
    }

    private static int convertDPStatic(int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics());
    }

    public Floater(Context globContext) {
        PrimaryColor = getObfuscatedColor(200);
        context = globContext;
        utils = new Utils(context);
        onCreate();
    }

    public void onCreate() {
        onCreateSystemWindow();
        onCreateReferenceTemplate();
    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    private void onCreateReferenceTemplate() {
        tabPages.clear();
        tabButtons.clear();
        currentTabIndex = 0;
        settingsFooter = null;
        infoTabAdded = false;
        settings_features = null;

        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        final float panelAspect = 1.42f;
        final float menuWidthFactor = 0.54f;
        int longSide = Math.max(metrics.widthPixels, metrics.heightPixels);
        int availableWidth = Math.min((int) (longSide * menuWidthFactor), convertDP(900));
        int availableHeight = Math.min((int) (longSide * 0.70f), convertDP(700));
        expandedMenuWidth = Math.min(availableWidth, (int) (availableHeight * panelAspect));
        expandedMenuHeight = (int) (expandedMenuWidth / panelAspect);

        rootFrame = new FrameLayout(context);
        rootFrame.setClipChildren(false);
        rootRelative = new RelativeLayout(context);
        rootRelative.setClipChildren(false);
        rootRelative.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        collapsedRelative = new RelativeLayout(context);
        collapsedRelative.setLayoutParams(new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        collapsedRelative.setAlpha(1f);
        collapsedRelative.setVisibility(View.VISIBLE);

        logoImagem = new ImageView(context);
        logoImagem.setLayoutParams(new RelativeLayout.LayoutParams(convertDP(52), convertDP(52)));
        logoImagem.setScaleType(ImageView.ScaleType.CENTER_CROP);
        logoImagem.setImageResource(R.drawable.menu_avatar);
        collapsedRelative.addView(logoImagem);

        menuLayout = new LinearLayout(context);
        menuLayout.setOrientation(LinearLayout.VERTICAL);
        menuLayout.setPadding(convertDP(12), convertDP(7), convertDP(12), convertDP(8));
        menuLayout.setVisibility(View.GONE);
        menuLayout.setAlpha(1f);
        menuLayout.setElevation(convertDP(12));
        GradientDrawable menuBackground = new GradientDrawable();
        menuBackground.setShape(GradientDrawable.RECTANGLE);
        menuBackground.setColor(getObfuscatedColor(201));
        menuBackground.setCornerRadius(convertDP(16));
        menuBackground.setStroke(convertDP(1), getObfuscatedColor(218));
        menuLayout.setBackground(menuBackground);

        RelativeLayout.LayoutParams menuParams = new RelativeLayout.LayoutParams(
                expandedMenuWidth, expandedMenuHeight);
        menuParams.addRule(RelativeLayout.CENTER_IN_PARENT);
        rootRelative.addView(collapsedRelative);
        rootRelative.addView(menuLayout, menuParams);
        rootFrame.addView(rootRelative);

        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, convertDP(52));
        headerParams.bottomMargin = convertDP(3);
        header.setLayoutParams(headerParams);

        ImageView avatar = new ImageView(context);
        LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(
                convertDP(35), convertDP(35));
        avatarParams.setMargins(convertDP(5), 0, convertDP(8), 0);
        avatar.setLayoutParams(avatarParams);
        avatar.setImageResource(R.drawable.menu_avatar);
        avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
        header.addView(avatar);

        LinearLayout titleBlock = new LinearLayout(context);
        titleBlock.setOrientation(LinearLayout.VERTICAL);
        titleBlock.setGravity(Gravity.CENTER_VERTICAL);
        titleBlock.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView menuTitle = new TextView(context);
        android.text.SpannableString titleText = new android.text.SpannableString("BernzyModz");
        titleText.setSpan(new android.text.style.ForegroundColorSpan(PrimaryColor),
                0, 6, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        titleText.setSpan(new android.text.style.ForegroundColorSpan(0xFFFFFFFF),
                6, 10, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        menuTitle.setText(titleText);
        menuTitle.setTextColor(PrimaryColor);
        menuTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        menuTitle.setTypeface(null, Typeface.BOLD);
        TextView menuSubtitle = new TextView(context);
        menuSubtitle.setText("External Free Fire - Kernel");
        menuSubtitle.setTextColor(0xFF9A9BA4);
        menuSubtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = convertDP(3);
        menuSubtitle.setLayoutParams(subtitleParams);
        titleBlock.addView(menuTitle);
        titleBlock.addView(menuSubtitle);
        header.addView(titleBlock);

        FrameLayout exitButton = new FrameLayout(context);
        LinearLayout.LayoutParams exitParams = new LinearLayout.LayoutParams(
                convertDP(31), convertDP(31));
        exitParams.setMargins(convertDP(3), 0, convertDP(3), 0);
        exitButton.setLayoutParams(exitParams);
        GradientDrawable exitBackground = new GradientDrawable();
        exitBackground.setColor(PrimaryColor);
        exitBackground.setCornerRadius(convertDP(8));
        exitButton.setBackground(exitBackground);
        MenuGlyph exitGlyph = new MenuGlyph(context, "exit", false);
        exitGlyph.setTintColor(0xFFFFFFFF);
        FrameLayout.LayoutParams exitGlyphParams = new FrameLayout.LayoutParams(
                convertDP(16), convertDP(16), Gravity.CENTER);
        exitButton.addView(exitGlyph, exitGlyphParams);
        exitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                collapseMenu();
            }
        });
        header.addView(exitButton);
        menuLayout.addView(header);

        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.HORIZONTAL);
        body.setGravity(Gravity.CENTER_VERTICAL);
        body.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout rail = new LinearLayout(context);
        rail.setOrientation(LinearLayout.VERTICAL);
        rail.setGravity(Gravity.CENTER_HORIZONTAL);
        GradientDrawable railBackground = new GradientDrawable();
        railBackground.setColor(getObfuscatedColor(219));
        railBackground.setCornerRadius(convertDP(11));
        rail.setBackground(railBackground);
        LinearLayout.LayoutParams railParams = new LinearLayout.LayoutParams(
                convertDP(44), ViewGroup.LayoutParams.MATCH_PARENT);
        railParams.rightMargin = convertDP(6);
        rail.setLayoutParams(railParams);

        ScrollView tabScroll = new ScrollView(context);
        tabScroll.setFillViewport(true);
        tabScroll.setVerticalScrollBarEnabled(false);
        tabScroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        tabContainer = new LinearLayout(context);
        tabContainer.setOrientation(LinearLayout.VERTICAL);
        tabContainer.setPadding(convertDP(4), convertDP(7), convertDP(4), convertDP(7));
        tabScroll.addView(tabContainer);
        rail.addView(tabScroll);
        settingsFooter = new LinearLayout(context);
        settingsFooter.setOrientation(LinearLayout.VERTICAL);
        settingsFooter.setGravity(Gravity.CENTER_HORIZONTAL);
        settingsFooter.setPadding(0, convertDP(4), 0, convertDP(4));
        rail.addView(settingsFooter, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, convertDP(42)));
        body.addView(rail);

        pagesContainer = new FrameLayout(context);
        pagesContainer.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        body.addView(pagesContainer);
        menuLayout.addView(body);

        windowManager.addView(rootFrame, windowManagerParams);
        rootFrame.setOnTouchListener(createOnTouchListener());
        logoImagem.setOnTouchListener(createOnTouchListener());
        logoImagem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                expandMenu();
            }
        });

        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                Functions();
                addInfoTab();
                ftKZXivSr(context);
            }
        }, 5000);
    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    public void onCreateTemplate() {
        tabPages.clear();
        tabButtons.clear();

        rootFrame = new FrameLayout(context);
        rootFrame.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        rootRelative = new RelativeLayout(context);
        rootRelative.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        collapsedRelative = new RelativeLayout(context);
        collapsedRelative.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        collapsedRelative.setAlpha(1f);
        collapsedRelative.setVisibility(View.VISIBLE);

        String base64Icon = getBase64Icon();
        logoImagem = new ImageView(context);
        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams(
                convertDP(69), convertDP(59));
        logoImagem.setLayoutParams(logoParams);

        if (base64Icon != null && !base64Icon.isEmpty()) {
            Bitmap iconBitmap = base64ToBitmap(base64Icon);
            if (iconBitmap != null) {
                logoImagem.setImageBitmap(iconBitmap);
            } else {
                Bitmap defaultIcon = Bitmap.createBitmap(65, 55, Bitmap.Config.ARGB_8888);
                defaultIcon.eraseColor(PrimaryColor);
                logoImagem.setImageBitmap(defaultIcon);
            }
        } else {
            Bitmap defaultIcon = Bitmap.createBitmap(65, 55, Bitmap.Config.ARGB_8888);
            defaultIcon.eraseColor(PrimaryColor);
            logoImagem.setImageBitmap(defaultIcon);
        }

        menuLayout = new LinearLayout(context);
        menuLayout.setLayoutParams(new LinearLayout.LayoutParams(
                convertDP(310),
                ViewGroup.LayoutParams.WRAP_CONTENT));
        menuLayout.setVisibility(View.GONE);
        menuLayout.setAlpha(1f);
        menuLayout.setOrientation(LinearLayout.VERTICAL);
        menuLayout.setScaleX(0f);
        menuLayout.setScaleY(0f);

        GradientDrawable menuBackground = new GradientDrawable();
        menuBackground.setShape(GradientDrawable.RECTANGLE);
        menuBackground.setColor(getObfuscatedColor(201));
        menuBackground.setCornerRadius(convertDP(6));
        menuLayout.setBackground(menuBackground);

        tabCima = new LinearLayout(context);
        tabCima.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, convertDP(30)));

        tabCimaRelative = new RelativeLayout(context);
        tabCimaRelative.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, convertDP(30)));
        tabCimaRelative.setGravity(Gravity.LEFT);

        tituloText = new TextView(context);
        tituloText.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, convertDP(30)));
        tituloText.setText(getObfuscatedString(100));
        tituloText.setTextColor(PrimaryColor);
        tituloText.setTypeface(null, Typeface.BOLD);
        tituloText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        tituloText.setGravity(Gravity.CENTER);
        tituloText.setShadowLayer(convertDP(2), convertDP(2), convertDP(2), getObfuscatedColor(215));

        LinearLayout middleBody = new LinearLayout(context);
        middleBody.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, convertDP(200)));
        middleBody.setOrientation(LinearLayout.HORIZONTAL);

        ScrollView tabScroll = new ScrollView(context);
        tabScroll.setLayoutParams(new LinearLayout.LayoutParams(convertDP(115), ViewGroup.LayoutParams.MATCH_PARENT));

        tabContainer = new LinearLayout(context);
        tabContainer.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        tabContainer.setOrientation(LinearLayout.VERTICAL);
        tabContainer.setPadding(convertDP(5), convertDP(5), convertDP(5), convertDP(5));
        tabScroll.addView(tabContainer);

        View divider = new View(context);
        divider.setLayoutParams(new LinearLayout.LayoutParams(convertDP(1), ViewGroup.LayoutParams.MATCH_PARENT));
        divider.setBackgroundColor(getObfuscatedColor(202));

        ScrollView contentScroll = new ScrollView(context);
        contentScroll.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        pagesContainer = new FrameLayout(context);
        pagesContainer.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        contentScroll.addView(pagesContainer);

        middleBody.addView(tabScroll);
        middleBody.addView(divider);
        middleBody.addView(contentScroll);
        tabBaixo = new LinearLayout(context);
        tabBaixo.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, convertDP(30)));

        tabBaixoRelative = new RelativeLayout(context);
        tabBaixoRelative.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, convertDP(30)));
        tabBaixoRelative.setGravity(Gravity.CENTER);

        GradientDrawable closeButtonBackground = new GradientDrawable();
        closeButtonBackground.setShape(GradientDrawable.RECTANGLE);
        closeButtonBackground.setColor(getObfuscatedColor(216));
        closeButtonBackground.setStroke(convertDP(1), PrimaryColor);
        closeButtonBackground.setCornerRadius(convertDP(6));

        closeButton = new Button(context);
        closeButton.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, convertDP(30)));
        closeButton.setText(getObfuscatedString(101));
        closeButton.setTextColor(getObfuscatedColor(214));
        closeButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        closeButton.setAllCaps(false);
        closeButton.setTypeface(null, Typeface.BOLD);
        closeButton.setPadding(0, 0, 0, 0);
        closeButton.setBackground(closeButtonBackground);
        closeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                collapseMenu();
            }
        });

        tabBaixoRelative.addView(closeButton);
        tabBaixo.addView(tabBaixoRelative);
        rootFrame.addView(rootRelative);
        rootRelative.addView(collapsedRelative);
        collapsedRelative.addView(logoImagem);
        rootRelative.addView(menuLayout);

        menuLayout.addView(tabCima);
        tabCima.addView(tabCimaRelative);
        tabCimaRelative.addView(tituloText);

        menuLayout.addView(middleBody);

        menuLayout.addView(tabBaixo);

        windowManager.addView(rootFrame, windowManagerParams);

        rootFrame.setOnTouchListener(createOnTouchListener());
        logoImagem.setOnTouchListener(createOnTouchListener());
        logoImagem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                expandMenu();
            }
        });

        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                Functions();
                ftKZXivSr(context);
            }
        }, 5000);
    }

    private void expandMenu() {
        if (isMenuExpanded) return;
        isMenuExpanded = true;
        collapsedX = windowManagerParams.x;
        collapsedY = windowManagerParams.y;
        collapsedRelative.setVisibility(View.GONE);
        menuLayout.setVisibility(View.VISIBLE);
        menuLayout.bringToFront();
        rootRelative.setLayoutParams(new FrameLayout.LayoutParams(expandedMenuWidth, expandedMenuHeight));
        windowManagerParams.width = expandedMenuWidth;
        windowManagerParams.height = expandedMenuHeight;
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        windowManagerParams.gravity = Gravity.TOP | Gravity.LEFT;
        windowManagerParams.x = Math.max(0, (metrics.widthPixels - expandedMenuWidth) / 2);
        windowManagerParams.y = Math.max(0, (metrics.heightPixels - expandedMenuHeight) / 2);
        windowManager.updateViewLayout(rootFrame, windowManagerParams);

        AnimatorSet set = new AnimatorSet();
        set.playTogether(
                ObjectAnimator.ofFloat(menuLayout, View.SCALE_X, 0f, 1f),
                ObjectAnimator.ofFloat(menuLayout, View.SCALE_Y, 0f, 1f)
        );
        set.setDuration(350);
        set.setInterpolator(fastOutSlowIn);
        set.start();

    }

    private void collapseMenu() {
        if (!isMenuExpanded) return;
        isMenuExpanded = false;

        AnimatorSet set = new AnimatorSet();
        set.playTogether(
                ObjectAnimator.ofFloat(menuLayout, View.SCALE_X, 1f, 0f),
                ObjectAnimator.ofFloat(menuLayout, View.SCALE_Y, 1f, 0f)
        );
        set.setDuration(300);
        set.setInterpolator(fastOutSlowIn);
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                menuLayout.setVisibility(View.GONE);
                collapsedRelative.setVisibility(View.VISIBLE);
                rootRelative.setLayoutParams(new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                windowManagerParams.width = WindowManager.LayoutParams.WRAP_CONTENT;
                windowManagerParams.height = WindowManager.LayoutParams.WRAP_CONTENT;
                windowManagerParams.gravity = Gravity.TOP | Gravity.LEFT;
                windowManagerParams.x = collapsedX;
                windowManagerParams.y = collapsedY;
                windowManager.updateViewLayout(rootFrame, windowManagerParams);
            }
        });
        set.start();

    }

    private static final class MenuPanel {
        final LinearLayout card;
        final LinearLayout content;

        MenuPanel(LinearLayout card, LinearLayout content) {
            this.card = card;
            this.content = content;
        }
    }

    private static GradientDrawable roundedBackground(int color, int radiusDp) {
        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.RECTANGLE);
        background.setColor(color);
        background.setCornerRadius(convertDPStatic(radiusDp));
        return background;
    }

    private static MenuPanel createMenuPanel(String title, String headerGlyph) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(convertDPStatic(11), convertDPStatic(11),
                convertDPStatic(11), convertDPStatic(9));
        card.setBackground(roundedBackground(getObfuscatedColor(217), 10));

        LinearLayout heading = new LinearLayout(context);
        heading.setOrientation(LinearLayout.HORIZONTAL);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        MenuGlyph glyph = new MenuGlyph(context, headerGlyph, true);
        LinearLayout.LayoutParams glyphParams = new LinearLayout.LayoutParams(
                convertDPStatic(16), convertDPStatic(16));
        glyphParams.rightMargin = convertDPStatic(6);
        heading.addView(glyph, glyphParams);

        TextView headingText = new TextView(context);
        headingText.setText(title);
        headingText.setTextColor(getObfuscatedColor(214));
        headingText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        headingText.setTypeface(null, Typeface.BOLD);
        headingText.setSingleLine(true);
        heading.addView(headingText, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(heading);

        View accentLine = new View(context);
        LinearLayout.LayoutParams accentParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, convertDPStatic(2));
        accentParams.topMargin = convertDPStatic(7);
        accentParams.bottomMargin = convertDPStatic(7);
        accentLine.setLayoutParams(accentParams);
        accentLine.setBackground(roundedBackground(Floater.PrimaryColor, 3));
        card.addView(accentLine);

        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(false);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        card.addView(scroll);
        return new MenuPanel(card, content);
    }

    private static String getTabGlyph(String name) {
        if ("Aimbot".equalsIgnoreCase(name) || "Aim Helper".equalsIgnoreCase(name)) return "chip";
        if ("Visuals".equalsIgnoreCase(name)) return "skull";
        if ("Exploit".equalsIgnoreCase(name)) return "eyeoff";
        if ("Settings".equalsIgnoreCase(name)) return "user";
        if ("Shortcuts".equalsIgnoreCase(name)) return "gear";
        return "folder";
    }

    private static long parseLicenseExpiryMillis(String value) {
        if (value == null || value.trim().isEmpty()) return -1L;
        String raw = value.trim();
        try {
            long timestamp = Long.parseLong(raw);
            if (timestamp < 100000000000L) timestamp *= 1000L;
            return timestamp;
        } catch (NumberFormatException ignored) {}

        String normalized = raw;
        if (normalized.matches(".*[+-]\\d{2}:\\d{2}$")) {
            int colon = normalized.length() - 3;
            normalized = normalized.substring(0, colon) + normalized.substring(colon + 1);
        }
        String[] patterns = {
                "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
                "yyyy-MM-dd'T'HH:mm:ssZ",
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd"
        };
        for (String pattern : patterns) {
            try {
                java.text.SimpleDateFormat parser = new java.text.SimpleDateFormat(
                        pattern, java.util.Locale.US);
                parser.setLenient(false);
                if (pattern.endsWith("'Z'")) {
                    parser.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
                }
                java.util.Date parsed = parser.parse(normalized);
                if (parsed != null) return parsed.getTime();
            } catch (java.text.ParseException ignored) {}
        }
        return -1L;
    }

    private static String getPanelTitle(String name) {
        return name;
    }

    public static void addTab(final String name) {
        boolean isFirst = tabPages.isEmpty();
        final LinearLayout page = new LinearLayout(context);
        page.setOrientation(LinearLayout.HORIZONTAL);
        page.setPadding(0, convertDPStatic(2), 0, convertDPStatic(2));
        page.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        page.setVisibility(isFirst ? View.VISIBLE : View.GONE);
        page.setAlpha(isFirst ? 1f : 0f);

        MenuPanel leftPanel = createMenuPanel(getPanelTitle(name), "aim");
        MenuPanel rightPanel = createMenuPanel(
                "Settings".equalsIgnoreCase(name) ? "Shortcuts" : "Settings", "sliders");
        LinearLayout.LayoutParams leftParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        leftParams.rightMargin = convertDPStatic(10);
        page.addView(leftPanel.card, leftParams);
        LinearLayout.LayoutParams rightParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        rightParams.leftMargin = convertDPStatic(2);
        page.addView(rightPanel.card, rightParams);

        container_features = leftPanel.content;
        settings_features = rightPanel.content;
        tabPages.add(page);
        if (pagesContainer != null) pagesContainer.addView(page);

        final LinearLayout tabBtn = new LinearLayout(context);
        tabBtn.setOrientation(LinearLayout.HORIZONTAL);
        tabBtn.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, convertDPStatic(40));
        btnParams.setMargins(0, convertDPStatic(1), 0, convertDPStatic(4));
        tabBtn.setLayoutParams(btnParams);

        View indicator = new View(context);
        LinearLayout.LayoutParams indicatorParams = new LinearLayout.LayoutParams(
                convertDPStatic(3), convertDPStatic(16));
        indicator.setLayoutParams(indicatorParams);
        indicator.setBackground(roundedBackground(Floater.PrimaryColor, 3));
        indicator.setVisibility(isFirst ? View.VISIBLE : View.INVISIBLE);
        tabBtn.addView(indicator);

        FrameLayout iconHolder = new FrameLayout(context);
        iconHolder.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        MenuGlyph tabGlyph = new MenuGlyph(context, getTabGlyph(name), isFirst);
        iconHolder.addView(tabGlyph, new FrameLayout.LayoutParams(
                convertDPStatic(18), convertDPStatic(18), Gravity.CENTER));
        tabBtn.addView(iconHolder);
        tabBtn.setBackground(isFirst ? roundedBackground(getObfuscatedColor(218), 10) : null);

        final int tabIndex = tabPages.size() - 1;
        tabBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchTab(tabIndex);
            }
        });
        tabButtons.add(tabBtn);
        if (tabContainer != null) tabContainer.addView(tabBtn);

        if (!isFirst) {
            page.setTranslationY(convertDPStatic(24));
            page.animate().alpha(1f).translationY(0f).setDuration(250)
                    .setInterpolator(new DecelerateInterpolator()).start();
        }
    }

    public static void addInfoTab() {
        if (infoTabAdded || context == null || pagesContainer == null || settingsFooter == null) return;

        final LinearLayout page = new LinearLayout(context);
        page.setOrientation(LinearLayout.HORIZONTAL);
        page.setPadding(0, convertDPStatic(2), 0, convertDPStatic(2));
        page.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        page.setVisibility(View.GONE);
        page.setAlpha(0f);

        MenuPanel accountPanel = createMenuPanel("Conta", "user");
        page.addView(accountPanel.card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        android.content.SharedPreferences licensePrefs = context.getSharedPreferences(
                "BKL_PREFS", Context.MODE_PRIVATE);
        String displayKey = licensePrefs.getString("BERNZY_LICENSE_KEY", "");
        String expiresAt = licensePrefs.getString("BERNZY_LICENSE_EXPIRES_AT", "");
        if (displayKey == null || displayKey.trim().isEmpty()) displayKey = "—";
        addInfoLine(accountPanel.content, "Key", displayKey);
        licenseExpiryMillis = parseLicenseExpiryMillis(expiresAt);
        licenseCountdownView = addInfoLine(accountPanel.content, "Expira em", "Calculando...");
        updateLicenseCountdown();

        tabPages.add(page);
        pagesContainer.addView(page);

        LinearLayout tabBtn = new LinearLayout(context);
        tabBtn.setOrientation(LinearLayout.HORIZONTAL);
        tabBtn.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, convertDPStatic(40));
        btnParams.setMargins(0, convertDPStatic(1), 0, convertDPStatic(4));
        tabBtn.setLayoutParams(btnParams);

        View indicator = new View(context);
        LinearLayout.LayoutParams indicatorParams = new LinearLayout.LayoutParams(
                convertDPStatic(3), convertDPStatic(16));
        indicator.setLayoutParams(indicatorParams);
        indicator.setBackground(roundedBackground(Floater.PrimaryColor, 3));
        indicator.setVisibility(View.INVISIBLE);
        tabBtn.addView(indicator);

        FrameLayout iconHolder = new FrameLayout(context);
        iconHolder.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        MenuGlyph gearGlyph = new MenuGlyph(context, "gear", false);
        iconHolder.addView(gearGlyph, new FrameLayout.LayoutParams(
                convertDPStatic(18), convertDPStatic(18), Gravity.CENTER));
        tabBtn.addView(iconHolder);

        final int infoIndex = tabPages.size() - 1;
        tabBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchTab(infoIndex);
            }
        });
        tabButtons.add(tabBtn);
        settingsFooter.addView(tabBtn);
        infoTabAdded = true;
    }

    private static TextView addInfoLine(LinearLayout target, String label, String value) {
        TextView line = new TextView(context);
        line.setText(label + ": " + value);
        line.setTextColor(getObfuscatedColor(214));
        line.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        line.setPadding(convertDPStatic(2), convertDPStatic(5),
                convertDPStatic(2), convertDPStatic(5));
        target.addView(line, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return line;
    }

    private static void startLicenseCountdown() {
        stopLicenseCountdown();
        updateLicenseCountdown();
        if (licenseExpiryMillis <= System.currentTimeMillis()) return;

        licenseCountdownRunnable = new Runnable() {
            @Override
            public void run() {
                updateLicenseCountdown();
                if (licenseCountdownView != null && licenseExpiryMillis > System.currentTimeMillis()) {
                    licenseCountdownHandler.postDelayed(this, 1000L);
                }
            }
        };
        licenseCountdownHandler.postDelayed(licenseCountdownRunnable, 1000L);
    }

    private static void stopLicenseCountdown() {
        if (licenseCountdownRunnable != null) {
            licenseCountdownHandler.removeCallbacks(licenseCountdownRunnable);
            licenseCountdownRunnable = null;
        }
    }

    private static void updateLicenseCountdown() {
        if (licenseCountdownView == null) return;
        if (licenseExpiryMillis <= 0L) {
            licenseCountdownView.setText("Expira em: prazo não informado");
            return;
        }

        long remaining = licenseExpiryMillis - System.currentTimeMillis();
        if (remaining <= 0L) {
            licenseCountdownView.setText("Key expirada");
            return;
        }

        long totalSeconds = remaining / 1000L;
        long days = totalSeconds / 86400L;
        long hours = (totalSeconds % 86400L) / 3600L;
        long minutes = (totalSeconds % 3600L) / 60L;
        long seconds = totalSeconds % 60L;
        String countdown = days + "d "
                + String.format(java.util.Locale.getDefault(), "%02d", hours) + "h "
                + String.format(java.util.Locale.getDefault(), "%02d", minutes) + "m "
                + String.format(java.util.Locale.getDefault(), "%02d", seconds) + "s";
        licenseCountdownView.setText("Expira em: " + countdown);
    }

    public static void useSettingsColumn() {
        if (settings_features != null) container_features = settings_features;
    }

    private static void switchTab(int newIndex) {
        if (newIndex == currentTabIndex || newIndex < 0 || newIndex >= tabPages.size()) return;

        if (infoTabAdded && currentTabIndex == tabPages.size() - 1) {
            stopLicenseCountdown();
        }
        final int oldIndex = currentTabIndex;
        currentTabIndex = newIndex;
        LinearLayout oldPage = tabPages.get(oldIndex);
        oldPage.animate().alpha(0f).translationY(-convertDPStatic(18)).setDuration(160)
                .setInterpolator(new DecelerateInterpolator()).withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        oldPage.setVisibility(View.GONE);
                    }
                }).start();
        LinearLayout newPage = tabPages.get(newIndex);
        newPage.setVisibility(View.VISIBLE);
        newPage.setAlpha(0f);
        newPage.setTranslationY(convertDPStatic(18));
        newPage.animate().alpha(1f).translationY(0f).setDuration(220)
                .setInterpolator(new DecelerateInterpolator()).start();

        for (int i = 0; i < tabButtons.size(); i++) {
            boolean active = i == newIndex;
            LinearLayout button = tabButtons.get(i);
            button.getChildAt(0).setVisibility(active ? View.VISIBLE : View.INVISIBLE);
            FrameLayout iconHolder = (FrameLayout) button.getChildAt(1);
            ((MenuGlyph) iconHolder.getChildAt(0)).setActive(active);
            button.setBackground(active ? roundedBackground(getObfuscatedColor(218), 10) : null);
        }
        if (infoTabAdded && newIndex == tabPages.size() - 1) {
            startLicenseCountdown();
        }
    }
    @SuppressLint("ClickableViewAccessibility")
    public void onCreateSystemWindow() {
        int LAYOUT_FLAG;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else {
            LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_PHONE;
        }

        windowManagerParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                LAYOUT_FLAG,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT);
        windowManagerParams.gravity = Gravity.TOP | Gravity.LEFT;
        windowManagerParams.x = 0;
        windowManagerParams.y = 100;

        windowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        DrawCanvas();
    }

    private View.OnTouchListener createOnTouchListener() {
        return new View.OnTouchListener() {
            private int initialX;
            private int initialY;
            private float initialTouchX;
            private float initialTouchY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = windowManagerParams.x;
                        initialY = windowManagerParams.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        windowManagerParams.x = initialX + (int) (event.getRawX() - initialTouchX);
                        windowManagerParams.y = initialY + (int) (event.getRawY() - initialTouchY);
                        windowManager.updateViewLayout(rootFrame, windowManagerParams);
                        return true;

                    case MotionEvent.ACTION_UP:
                        int xDiff = (int) (event.getRawX() - initialTouchX);
                        int yDiff = (int) (event.getRawY() - initialTouchY);

                        if (Math.abs(xDiff) < 10 && Math.abs(yDiff) < 10) {
                            if (v == logoImagem) {
                                expandMenu();
                            }
                        }
                        return true;
                }
                return false;
            }
        };
    }

    public static void addCategory(String name) { addCategory(name, 22); }
    public static void addCategory(String name, int heightDp) {
        CustomFade textView = new CustomFade(context);
        textView.setText(name);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, convertDPStatic(Math.max(heightDp, 30)));
        params.setMargins(convertDPStatic(2), convertDPStatic(4), convertDPStatic(2), 0);
        textView.setLayoutParams(params);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        textView.setTypeface(null, Typeface.BOLD);
        textView.setTextColor(Floater.PrimaryColor);
        if(container_features != null) container_features.addView(textView);
    }

    public static void addSwitch(final String name, final int ID) { addSwitch(name, ID, 32); }
    public static void addSwitch(final String name, final int ID, int rowHeightDp) {
        int compactRowHeight = 34;

        LinearLayout row = new LinearLayout(context);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, convertDPStatic(compactRowHeight)));
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(convertDPStatic(3), 0, convertDPStatic(3), 0);

        TextView label = new TextView(context);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        label.setLayoutParams(textParams);
        label.setText(name);
        label.setTextColor(getObfuscatedColor(214));
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        label.setTypeface(null, Typeface.NORMAL);
        label.setSingleLine(true);

        CustomCheckbox checkbox = new CustomCheckbox(context);
        LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(convertDPStatic(36), convertDPStatic(20));
        checkbox.setLayoutParams(boxParams);

        checkbox.setOnCheckedChangeListener((view, isChecked) -> { ChangesID(ID, 0); });

        row.addView(label);
        row.addView(checkbox);
        if (container_features != null) container_features.addView(row);
    }

    public static void addButton(final String name, final int ID) {
        Button btn = new Button(context);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, convertDPStatic(35));
        params.setMargins(convertDPStatic(2), convertDPStatic(2), convertDPStatic(2), convertDPStatic(2));
        btn.setLayoutParams(params);
        btn.setText(name);
        btn.setTextColor(getObfuscatedColor(214));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setAllCaps(false);

        GradientDrawable bgShape = new GradientDrawable();
        bgShape.setShape(GradientDrawable.RECTANGLE);
        bgShape.setColor(getObfuscatedColor(205));
        bgShape.setStroke(convertDPStatic(1), PrimaryColor);
        bgShape.setCornerRadius(convertDPStatic(4));
        btn.setBackground(bgShape);

        btn.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).start();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                        break;
                }
                return false;
            }
        });

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ChangesID(ID, 1);
            }
        });

        if (container_features != null) {
            btn.setAlpha(0f);
            btn.setScaleX(0.8f);
            btn.setScaleY(0.8f);
            container_features.addView(btn);
            btn.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(250)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();

        }
    }

    public static void addTextBox(final String hint, final int ID) {
        final EditText editText = new EditText(context);
        LinearLayout.LayoutParams paramsTxt = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, convertDPStatic(31));
        paramsTxt.setMargins(convertDPStatic(4), convertDPStatic(4), convertDPStatic(4), convertDPStatic(4));
        editText.setLayoutParams(paramsTxt);
        editText.setHint(hint);
        editText.setHintTextColor(getObfuscatedColor(206));
        editText.setTextColor(getObfuscatedColor(214));
        editText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        editText.setSingleLine(true);
        editText.setPadding(convertDPStatic(10), 0, convertDPStatic(10), 0);

        GradientDrawable bgShape = new GradientDrawable();
        bgShape.setShape(GradientDrawable.RECTANGLE);
        bgShape.setColor(getObfuscatedColor(207));
        bgShape.setStroke(convertDPStatic(1), getObfuscatedColor(208));
        bgShape.setCornerRadius(convertDPStatic(4));
        editText.setBackground(bgShape);

        editText.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    toggleKeyboardFocus(true, editText);
                }
                return false;
            }
        });

        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                ChangesString(ID, s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        if (container_features != null) {
            container_features.addView(editText);
            editText.setAlpha(0f);
            editText.animate().alpha(1f).setDuration(300).start();
        }
    }
    public static void clearMenuLayout() {
        toggleKeyboardFocus(false, null);
        stopLicenseCountdown();
        licenseCountdownView = null;
        licenseExpiryMillis = -1L;
        if (container_features != null) {
            container_features.removeAllViews();
        }

        tabPages.clear();
        tabButtons.clear();
        settings_features = null;
        currentTabIndex = 0;
        if (tabContainer != null) {
            tabContainer.removeAllViews();
        }
        if (settingsFooter != null) {
            settingsFooter.removeAllViews();
        }
        infoTabAdded = false;
        if (pagesContainer != null) {
            pagesContainer.removeAllViews();
        }
    }
    public static void addSeekBar(final String name, int value, int max, final String type, final int ID) {
        LinearLayout container = new LinearLayout(context);
        container.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        container.setPadding(convertDPStatic(3), convertDPStatic(4), convertDPStatic(3), convertDPStatic(5));
        container.setOrientation(LinearLayout.VERTICAL);

        RelativeLayout textLayout = new RelativeLayout(context);
        textLayout.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView titleText = new TextView(context);
        titleText.setText(name);
        titleText.setTextColor(getObfuscatedColor(214));
        titleText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        titleText.setTypeface(null, Typeface.NORMAL);
        titleText.setSingleLine(true);

        TextView valueText = new TextView(context);
        valueText.setTextColor(getObfuscatedColor(209));
        valueText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        valueText.setTypeface(null, Typeface.BOLD);
        valueText.setSingleLine(true);
        RelativeLayout.LayoutParams valParams = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        valParams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        valueText.setLayoutParams(valParams);
        updateSliderText(valueText, value, type);

        textLayout.addView(titleText);
        textLayout.addView(valueText);

        SeekBar seekBar = new SeekBar(context);
        LinearLayout.LayoutParams sliderParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, convertDPStatic(14));
        sliderParams.setMargins(0, convertDPStatic(5), 0, 0);
        seekBar.setLayoutParams(sliderParams);
        seekBar.setPadding(convertDPStatic(7), 0, convertDPStatic(7), 0);
        GradientDrawable thumb = new GradientDrawable();
        thumb.setShape(GradientDrawable.OVAL);
        thumb.setColor(Floater.PrimaryColor);
        thumb.setSize(convertDPStatic(13), convertDPStatic(13));
        seekBar.setThumb(thumb);
        seekBar.setThumbOffset(convertDPStatic(7));

        GradientDrawable bgShape = new GradientDrawable();
        bgShape.setShape(GradientDrawable.RECTANGLE);
        bgShape.setColor(getObfuscatedColor(207));
        bgShape.setCornerRadius(convertDPStatic(3));

        GradientDrawable progressShape = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{getObfuscatedColor(210), getObfuscatedColor(211)}
        );
        progressShape.setCornerRadius(convertDPStatic(3));

        ClipDrawable progressClip = new ClipDrawable(progressShape, Gravity.LEFT, ClipDrawable.HORIZONTAL);
        Drawable[] layersList = { bgShape, progressClip };
        LayerDrawable layers = new LayerDrawable(layersList);
        layers.setId(0, android.R.id.background);
        layers.setId(1, android.R.id.progress);

        seekBar.setProgressDrawable(layers);
        seekBar.setMax(max);
        if (type.equals("Color")) seekBar.setMax(9);
        else if (type.equals("BoxType")) seekBar.setMax(3);
        else if (type.equals("LineType")) seekBar.setMax(1);
        seekBar.setProgress(value);

        // Scalare doar pe slider (nu și pe text)
        seekBar.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        v.animate().scaleY(1.3f).setDuration(150).start();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        v.animate().scaleY(1f).setDuration(150).start();
                        break;
                }
                return false;
            }
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    updateSliderText(valueText, progress, type);
                    ChangesID(ID, progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        container.addView(textLayout);
        container.addView(seekBar);

        if (container_features != null) {
            container_features.addView(container);
            container.setAlpha(0f);
            container.animate().alpha(1f).setDuration(300).start();
        }
    }

    private static void updateSliderText(TextView tv, int i, String type) {
        if (type.equals("Color")) {
            String colorName = getObfuscatedString(120 + i);
            String hexCode = getObfuscatedString(130 + i);
            tv.setText(Html.fromHtml("<font color='" + hexCode + "'>" + colorName + "</font>"));
        } else if (type.equals("BoxType")) {
            tv.setText(getObfuscatedString(140 + i));
        } else if (type.equals("LineType")) {
            tv.setText(getObfuscatedString(i == 0 ? 150 : 152));
        } else {
            tv.setText(String.valueOf(i) + type);
        }
    }

    public static void Funçoes(String pkg, String lib, String offset, String hex) {
        Message message = Message.obtain(null, RootServices.MSG_GETINFO);
        message.getData().putString("pkg", pkg);
        message.getData().putString("fileSo", lib);
        message.getData().putInt("offset", Integer.decode(offset).intValue());
        message.getData().putString("hexNumber", hex);
        message.replyTo = myMessenger;
        try {
            remoteMessenger.send(message);
        } catch (RemoteException e) {}
    }

    public static class MSGConnection implements ServiceConnection {
        public void onServiceConnected(ComponentName name, IBinder service) {
            setRemoteMessenger(new Messenger(service));
            if (serviceTestQueued) serviceTestQueued = false;
        }
        public void onServiceDisconnected(ComponentName name) {
            setRemoteMessenger((Messenger) null);
        }
    }

    public static final void setRemoteMessenger(Messenger messenger) {
        remoteMessenger = messenger;
    }

    public static void addLogMsg(final String msg) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                if (loginLogText != null) {
                    loginLogText.setText(msg);
                }
            }
        });
    }

    private static java.util.HashMap<Integer, View> shortcutButtons = new java.util.HashMap<>();

    private static void setShortcutIndicator(View indicator, int state) {
        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(state == 1 ? 0xFF39D66F : 0xFFE53935);
        indicator.setBackground(dot);
    }

    public static void manageShortcutButton(final int id, final String name, final int state) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);

                if (state == 0) {
                    if (shortcutButtons.containsKey(id)) {
                        View container = shortcutButtons.get(id);
                        try {
                            wm.removeView(container);
                        } catch (Exception e) {}
                        shortcutButtons.remove(id);
                    }
                    return;
                }
                if (shortcutButtons.containsKey(id)) {
                    LinearLayout container = (LinearLayout) shortcutButtons.get(id);
                    View indicator = container.getChildAt(1);
                    if (indicator != null) setShortcutIndicator(indicator, state);
                    return;
                }
                final LinearLayout container = new LinearLayout(context);
                container.setOrientation(LinearLayout.HORIZONTAL);
                container.setGravity(Gravity.CENTER_VERTICAL);
                container.setPadding(convertDPStatic(8), convertDPStatic(6), convertDPStatic(8), convertDPStatic(6));
                container.setAlpha(0.95f);
                GradientDrawable gd = new GradientDrawable();
                gd.setShape(GradientDrawable.RECTANGLE);
                gd.setColor(0xFF000000);
                gd.setCornerRadius(convertDPStatic(6));
                container.setBackground(gd);

                TextView label = new TextView(context);
                LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                textParams.rightMargin = convertDPStatic(7);
                label.setLayoutParams(textParams);
                label.setText(name);
                label.setTextColor(getObfuscatedColor(214));
                label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                label.setTypeface(null, Typeface.BOLD);
                label.setGravity(Gravity.CENTER_VERTICAL);
                container.addView(label);

                View indicator = new View(context);
                LinearLayout.LayoutParams indicatorParams = new LinearLayout.LayoutParams(
                        convertDPStatic(9), convertDPStatic(9));
                indicator.setLayoutParams(indicatorParams);
                setShortcutIndicator(indicator, state);
                container.addView(indicator);
                int LAYOUT_FLAG = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ?
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;

                final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                        WindowManager.LayoutParams.WRAP_CONTENT,
                        convertDPStatic(32),
                        LAYOUT_FLAG,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                        PixelFormat.TRANSLUCENT);

                params.gravity = Gravity.TOP | Gravity.LEFT;
                params.x = 100;
                params.y = 200;
                View.OnTouchListener widgetTouchListener = new View.OnTouchListener() {
                    private int initialX;
                    private int initialY;
                    private float initialTouchX;
                    private float initialTouchY;
                    private boolean isClick = true;

                    @Override
                    public boolean onTouch(View v, MotionEvent event) {
                        switch (event.getAction()) {
                            case MotionEvent.ACTION_DOWN:
                                initialX = params.x;
                                initialY = params.y;
                                initialTouchX = event.getRawX();
                                initialTouchY = event.getRawY();
                                isClick = true;
                                return true;

                            case MotionEvent.ACTION_MOVE:
                                int dX = (int) (event.getRawX() - initialTouchX);
                                int dY = (int) (event.getRawY() - initialTouchY);
                                if (Math.abs(dX) > 10 || Math.abs(dY) > 10) {
                                    isClick = false;
                                }
                                params.x = initialX + dX;
                                params.y = initialY + dY;
                                wm.updateViewLayout(container, params);
                                return true;

                            case MotionEvent.ACTION_UP:
                                if (isClick) {
                                    ChangesID(id, 0);
                                }
                                return true;
                        }
                        return false;
                    }
                };
                container.setOnTouchListener(widgetTouchListener);
                wm.addView(container, params);
                shortcutButtons.put(id, container);

                container.setScaleX(0f);
                container.setScaleY(0f);
                container.setAlpha(0f);
                container.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .alpha(1f)
                        .setDuration(350)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
            }
        });
    }

    public static void loginSuccessFromNative() {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                if (loginLogText != null) {
                    loginLogText.setText(getObfuscatedString(103));
                    loginLogText.setTextColor(getObfuscatedColor(212));
                }

                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        clearMenuLayout();
                        Functions();
                        addInfoTab();
                    }
                }, 600);
            }
        });
    }

    public static void loginFailedFromNative(final String msg) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                if (loginLogText != null) {
                    loginLogText.setText(msg);
                    loginLogText.setTextColor(getObfuscatedColor(213));
                }
            }
        });
    }
}
