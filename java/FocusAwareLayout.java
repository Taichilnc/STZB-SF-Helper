package com.stzbmumu.helper;

import android.content.Context;
import android.widget.FrameLayout;

/* loaded from: classes.dex */
public class FocusAwareLayout extends FrameLayout {
    private OnWindowFocusLost cb;

    public interface OnWindowFocusLost {
        void onWindowFocusLost();
    }

    public FocusAwareLayout(Context context) {
        super(context);
    }

    public void setOnWindowFocusLost(OnWindowFocusLost onWindowFocusLost) {
        this.cb = onWindowFocusLost;
    }

    @Override // android.view.View
    public void onWindowFocusChanged(boolean z) {
        OnWindowFocusLost onWindowFocusLost;
        super.onWindowFocusChanged(z);
        if (z || (onWindowFocusLost = this.cb) == null) {
            return;
        }
        try {
            onWindowFocusLost.onWindowFocusLost();
        } catch (Throwable unused) {
        }
    }
}
