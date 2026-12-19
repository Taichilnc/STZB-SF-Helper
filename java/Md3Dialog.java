package com.stzbmumu.helper;

import android.R;
import android.app.Activity;
import android.app.Dialog;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/* loaded from: classes.dex */
public final class Md3Dialog {
    private static final int ON_SURFACE = -15066082;
    private static final int ON_SURFACE_VARIANT = -12368050;
    private static final int PRIMARY = -13733960;
    private static final int PRIMARY_12PCT = 523136952;
    private static final int PRIMARY_8PCT = 338587576;
    private static final int SURFACE_CONTAINER_HIGH = -1512718;

    public interface OnPick {
        void onPick(int i);
    }

    private static int dp(Activity activity, float f) {
        return (int) ((f * activity.getResources().getDisplayMetrics().density) + 0.5f);
    }

    public static void choose(final Activity activity, String str, String[] strArr, final OnPick onPick) {
        String str2;
        if (activity == null || activity.isFinishing()) {
            return;
        }
        final Dialog dialog = new Dialog(activity);
        int i = 1;
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(activity, 24.0f), dp(activity, 24.0f), dp(activity, 24.0f), dp(activity, 16.0f));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(SURFACE_CONTAINER_HIGH);
        gradientDrawable.setCornerRadius(dp(activity, 28.0f));
        linearLayout.setBackground(gradientDrawable);
        TextView textView = new TextView(activity);
        textView.setText(str);
        textView.setTextSize(2, 24.0f);
        textView.setTextColor(ON_SURFACE);
        int i2 = 0;
        textView.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView.setIncludeFontPadding(false);
        int i3 = -1;
        int i4 = -2;
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(activity, 16.0f);
        linearLayout.addView(textView, layoutParams);
        ScrollView scrollView = new ScrollView(activity);
        scrollView.setVerticalScrollBarEnabled(false);
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(1);
        scrollView.addView(linearLayout2, new ViewGroup.LayoutParams(-1, -2));
        final int i5 = 0;
        while (i5 < strArr.length) {
            String str3 = strArr[i5];
            int indexOf = str3.indexOf(10);
            if (indexOf > 0) {
                String substring = str3.substring(i2, indexOf);
                str2 = str3.substring(indexOf + 1);
                str3 = substring;
            } else {
                str2 = null;
            }
            LinearLayout linearLayout3 = new LinearLayout(activity);
            linearLayout3.setOrientation(i);
            linearLayout3.setGravity(16);
            linearLayout3.setPadding(dp(activity, 16.0f), dp(activity, 12.0f), dp(activity, 16.0f), dp(activity, 12.0f));
            linearLayout3.setMinimumHeight(dp(activity, 56.0f));
            linearLayout3.setClickable(true);
            linearLayout3.setFocusable(true);
            TextView textView2 = new TextView(activity);
            textView2.setText(str3);
            textView2.setTextSize(2, 16.0f);
            textView2.setTextColor(ON_SURFACE);
            linearLayout3.addView(textView2);
            if (str2 != null) {
                TextView textView3 = new TextView(activity);
                textView3.setText(str2);
                textView3.setTextSize(2, 13.0f);
                textView3.setTextColor(ON_SURFACE_VARIANT);
                LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
                layoutParams2.topMargin = dp(activity, 2.0f);
                linearLayout3.addView(textView3, layoutParams2);
            }
            linearLayout3.setBackground(rowBg(activity, false));
            linearLayout3.setOnTouchListener(new View.OnTouchListener() { // from class: com.stzbmumu.helper.Md3Dialog.1
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    int actionMasked = motionEvent.getActionMasked();
                    if (actionMasked == 0) {
                        view.setBackground(Md3Dialog.rowBg(activity, true));
                    } else if (actionMasked == 1 || actionMasked == 3) {
                        view.setBackground(Md3Dialog.rowBg(activity, false));
                    }
                    return false;
                }
            });
            linearLayout3.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.Md3Dialog.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    dialog.dismiss();
                    OnPick onPick2 = onPick;
                    if (onPick2 != null) {
                        onPick2.onPick(i5);
                    }
                }
            });
            LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams3.bottomMargin = dp(activity, 4.0f);
            linearLayout2.addView(linearLayout3, layoutParams3);
            i5++;
            i4 = -2;
            i = 1;
            i2 = 0;
            i3 = -1;
        }
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(i3, i4);
        layoutParams4.bottomMargin = dp(activity, 16.0f);
        linearLayout.addView(scrollView, layoutParams4);
        LinearLayout linearLayout4 = new LinearLayout(activity);
        linearLayout4.setOrientation(0);
        linearLayout4.setGravity(8388613);
        TextView textView4 = new TextView(activity);
        textView4.setText("取消");
        textView4.setTextSize(2, 14.0f);
        textView4.setTextColor(PRIMARY);
        textView4.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView4.setGravity(17);
        textView4.setPadding(dp(activity, 24.0f), dp(activity, 10.0f), dp(activity, 24.0f), dp(activity, 10.0f));
        textView4.setMinWidth(dp(activity, 64.0f));
        textView4.setClickable(true);
        textView4.setBackground(btnBg(activity, false));
        textView4.setOnTouchListener(new View.OnTouchListener() { // from class: com.stzbmumu.helper.Md3Dialog.3
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                int actionMasked = motionEvent.getActionMasked();
                if (actionMasked == 0) {
                    view.setBackground(Md3Dialog.btnBg(activity, true));
                } else if (actionMasked == 1 || actionMasked == 3) {
                    view.setBackground(Md3Dialog.btnBg(activity, false));
                }
                return false;
            }
        });
        textView4.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.Md3Dialog.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        linearLayout4.addView(textView4, new LinearLayout.LayoutParams(-2, dp(activity, 40.0f)));
        linearLayout.addView(linearLayout4, new LinearLayout.LayoutParams(-1, -2));
        dialog.setContentView(linearLayout);
        applyWindow(activity, dialog);
        dialog.show();
    }

    public static void scroll(final Activity activity, String str, View view, String str2, final Runnable runnable, String str3, final Runnable runnable2) {
        int i;
        if (activity == null || activity.isFinishing()) {
            return;
        }
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(activity, 24.0f), dp(activity, 24.0f), dp(activity, 24.0f), dp(activity, 16.0f));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(SURFACE_CONTAINER_HIGH);
        gradientDrawable.setCornerRadius(dp(activity, 28.0f));
        linearLayout.setBackground(gradientDrawable);
        TextView textView = new TextView(activity);
        textView.setText(str);
        textView.setTextSize(2, 24.0f);
        textView.setTextColor(ON_SURFACE);
        textView.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView.setIncludeFontPadding(false);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(activity, 16.0f);
        linearLayout.addView(textView, layoutParams);
        ScrollView scrollView = new ScrollView(activity);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.addView(view, new ViewGroup.LayoutParams(-1, -2));
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.bottomMargin = dp(activity, 16.0f);
        linearLayout.addView(scrollView, layoutParams2);
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(8388613);
        if (str2 != null) {
            TextView textView2 = new TextView(activity);
            textView2.setText(str2);
            textView2.setTextSize(2, 14.0f);
            textView2.setTextColor(ON_SURFACE_VARIANT);
            textView2.setTypeface(Typeface.create("sans-serif-medium", 0));
            textView2.setGravity(17);
            textView2.setPadding(dp(activity, 24.0f), dp(activity, 10.0f), dp(activity, 24.0f), dp(activity, 10.0f));
            textView2.setMinWidth(dp(activity, 64.0f));
            textView2.setClickable(true);
            textView2.setBackground(btnBg(activity, false));
            textView2.setOnTouchListener(new View.OnTouchListener() { // from class: com.stzbmumu.helper.Md3Dialog.5
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view2, MotionEvent motionEvent) {
                    int actionMasked = motionEvent.getActionMasked();
                    if (actionMasked == 0) {
                        view2.setBackground(Md3Dialog.btnBg(activity, true));
                    } else if (actionMasked == 1 || actionMasked == 3) {
                        view2.setBackground(Md3Dialog.btnBg(activity, false));
                    }
                    return false;
                }
            });
            textView2.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.Md3Dialog.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    dialog.dismiss();
                    Runnable runnable3 = runnable;
                    if (runnable3 != null) {
                        runnable3.run();
                    }
                }
            });
            LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-2, dp(activity, 40.0f));
            layoutParams3.rightMargin = dp(activity, 8.0f);
            linearLayout2.addView(textView2, layoutParams3);
        }
        if (str3 != null) {
            TextView textView3 = new TextView(activity);
            textView3.setText(str3);
            textView3.setTextSize(2, 14.0f);
            textView3.setTextColor(PRIMARY);
            textView3.setTypeface(Typeface.create("sans-serif-medium", 0));
            textView3.setGravity(17);
            textView3.setPadding(dp(activity, 24.0f), dp(activity, 10.0f), dp(activity, 24.0f), dp(activity, 10.0f));
            textView3.setMinWidth(dp(activity, 64.0f));
            textView3.setClickable(true);
            textView3.setBackground(btnBg(activity, false));
            textView3.setOnTouchListener(new View.OnTouchListener() { // from class: com.stzbmumu.helper.Md3Dialog.7
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view2, MotionEvent motionEvent) {
                    int actionMasked = motionEvent.getActionMasked();
                    if (actionMasked == 0) {
                        view2.setBackground(Md3Dialog.btnBg(activity, true));
                    } else if (actionMasked == 1 || actionMasked == 3) {
                        view2.setBackground(Md3Dialog.btnBg(activity, false));
                    }
                    return false;
                }
            });
            textView3.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.Md3Dialog.8
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    dialog.dismiss();
                    Runnable runnable3 = runnable2;
                    if (runnable3 != null) {
                        runnable3.run();
                    }
                }
            });
            i = -2;
            linearLayout2.addView(textView3, new LinearLayout.LayoutParams(-2, dp(activity, 40.0f)));
        } else {
            i = -2;
        }
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, i));
        dialog.setContentView(linearLayout);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawableResource(R.color.transparent);
            DisplayMetrics displayMetrics = activity.getResources().getDisplayMetrics();
            window.setLayout(Math.min((int) (displayMetrics.widthPixels * 0.9f), dp(activity, 560.0f)), (int) (displayMetrics.heightPixels * 0.75d));
            window.addFlags(2);
            WindowManager.LayoutParams attributes = window.getAttributes();
            attributes.dimAmount = 0.32f;
            window.setAttributes(attributes);
        }
        dialog.show();
    }

    public static void alert(Activity activity, String str, String str2) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(activity, 24.0f), dp(activity, 24.0f), dp(activity, 24.0f), dp(activity, 16.0f));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(SURFACE_CONTAINER_HIGH);
        gradientDrawable.setCornerRadius(dp(activity, 28.0f));
        linearLayout.setBackground(gradientDrawable);
        TextView textView = new TextView(activity);
        textView.setText(str);
        textView.setTextSize(2, 24.0f);
        textView.setTextColor(ON_SURFACE);
        textView.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView.setIncludeFontPadding(false);
        linearLayout.addView(textView, new LinearLayout.LayoutParams(-1, -2));
        if (str2 != null && str2.length() > 0) {
            TextView textView2 = new TextView(activity);
            textView2.setText(str2);
            textView2.setTextSize(2, 14.0f);
            textView2.setTextColor(ON_SURFACE_VARIANT);
            textView2.setLineSpacing(dp(activity, 4.0f), 1.0f);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
            layoutParams.topMargin = dp(activity, 16.0f);
            linearLayout.addView(textView2, layoutParams);
        }
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(8388613);
        TextView textView3 = new TextView(activity);
        textView3.setText("知道了");
        textView3.setTextSize(2, 14.0f);
        textView3.setTextColor(PRIMARY);
        textView3.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView3.setGravity(17);
        textView3.setPadding(dp(activity, 24.0f), dp(activity, 10.0f), dp(activity, 24.0f), dp(activity, 10.0f));
        textView3.setMinWidth(dp(activity, 64.0f));
        textView3.setClickable(true);
        textView3.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.Md3Dialog.9
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, dp(activity, 40.0f));
        layoutParams2.topMargin = dp(activity, 8.0f);
        linearLayout2.addView(textView3, layoutParams2);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        dialog.setContentView(linearLayout);
        applyWindow(activity, dialog);
        dialog.show();
    }

    private static void applyWindow(Activity activity, Dialog dialog) {
        Window window = dialog.getWindow();
        if (window == null) {
            return;
        }
        window.setBackgroundDrawableResource(R.color.transparent);
        window.setLayout(Math.min((int) (activity.getResources().getDisplayMetrics().widthPixels * 0.9f), dp(activity, 560.0f)), -2);
        window.addFlags(2);
        WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.dimAmount = 0.32f;
        window.setAttributes(attributes);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static GradientDrawable rowBg(Activity activity, boolean z) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(dp(activity, 12.0f));
        gradientDrawable.setColor(z ? PRIMARY_8PCT : 0);
        return gradientDrawable;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static GradientDrawable btnBg(Activity activity, boolean z) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(dp(activity, 20.0f));
        gradientDrawable.setColor(z ? PRIMARY_12PCT : 0);
        return gradientDrawable;
    }
}
