package com.chaiproductions.shemotkodesh;

import android.app.Activity;
import android.app.Instrumentation;
import android.appwidget.*;
import android.content.*;
import android.graphics.Color;
import android.os.*;
import android.util.Log;
import android.view.*;
import android.widget.*;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import java.io.*;

public class WidgetShots {
    static final int[][] SIZES = {{330,88},{330,115},{330,190},{330,290},{330,400},{245,190},{160,190},{160,290},{160,88},{245,115},{330,155},{160,130}};
    Instrumentation ins = InstrumentationRegistry.getInstrumentation();

    void sh(String c) throws Exception {
        ParcelFileDescriptor p = ins.getUiAutomation().executeShellCommand(c);
        InputStream in = new ParcelFileDescriptor.AutoCloseInputStream(p);
        byte[] b = new byte[4096]; while (in.read(b) > 0) {} in.close();
    }
    int idx(Context c) { return c.getSharedPreferences("ShemotWidgetPrefs", 0).getInt("idx", 0); }

    @Test public void shots() throws Exception {
        final Context ctx = ins.getTargetContext();
        Intent i = new Intent(ctx, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        final Activity act = ins.startActivitySync(i);
        Thread.sleep(3000);
        ins.getUiAutomation().adoptShellPermissionIdentity("android.permission.BIND_APPWIDGET");
        final AppWidgetManager awm = AppWidgetManager.getInstance(ctx);
        final AppWidgetHost host = new AppWidgetHost(ctx, 77);
        final float d = ctx.getResources().getDisplayMetrics().density;
        final ComponentName cn = new ComponentName(ctx, ShemotWidget.class);
        final int[] names = {0, 41, 50, 11, 71, 6, 26, 60, 33, 21, 41, 51};
        for (int k = 0; k < SIZES.length; k++) {
            final int w = SIZES[k][0], h = SIZES[k][1];
            ctx.getSharedPreferences("ShemotWidgetPrefs", 0).edit().putInt("idx", names[k]).commit();
            final int id = host.allocateAppWidgetId();
            final Bundle o = new Bundle();
            o.putInt("appWidgetMinWidth", w); o.putInt("appWidgetMaxWidth", w);
            o.putInt("appWidgetMinHeight", h); o.putInt("appWidgetMaxHeight", h);
            Log.i("WSHOT", "bind " + awm.bindAppWidgetIdIfAllowed(id, cn, o));
            final AppWidgetHostView[] hv = new AppWidgetHostView[1];
            ins.runOnMainSync(new Runnable() { public void run() {
                host.startListening();
                FrameLayout f = new FrameLayout(act);
                f.setBackgroundColor(0xFF56708A);
                hv[0] = host.createView(ctx, id, awm.getAppWidgetInfo(id));
                hv[0].setPadding(0, 0, 0, 0);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams((int)(w*d), (int)(h*d), Gravity.TOP | Gravity.CENTER_HORIZONTAL);
                lp.topMargin = (int)(60*d);
                f.addView(hv[0], lp);
                act.setContentView(f);
            }});
            awm.updateAppWidgetOptions(id, o);
            Thread.sleep(2500);
            sh("screencap -p /data/local/tmp/w_" + w + "x" + h + ".png");
            if (k == 2 || k == 0 || k == 1 || k == 6) {
                int[] btn = {R.id.b_next, R.id.b_prev, R.id.w_wheel, R.id.w_tap, R.id.b_auto};
                String[] nm = {"next", "prev", "wheel", "tap", "auto"};
                for (int q = 0; q < btn.length; q++) {
                    final View v = hv[0].findViewById(btn[q]);
                    if (v == null || !v.isShown()) { Log.i("WSHOT", w+"x"+h+" " + nm[q] + " none"); continue; }
                    int b = idx(ctx); int[] loc = new int[2]; v.getLocationOnScreen(loc);
                    long t0 = SystemClock.uptimeMillis();
                    sh("input tap " + (loc[0] + v.getWidth()/2) + " " + (loc[1] + v.getHeight()/2));
                    long t = -1;
                    for (int z = 0; z < 60; z++) { if (idx(ctx) != b) { t = SystemClock.uptimeMillis() - t0; break; } Thread.sleep(50); }
                    Thread.sleep(2500);
                    Log.i("WSHOT", w+"x"+h+" " + nm[q] + " " + b + "->" + idx(ctx) + " ms=" + t + " size=" + (int)(v.getWidth()/d) + "x" + (int)(v.getHeight()/d));
                    if (q == 2) sh("screencap -p /data/local/tmp/w_" + w + "x" + h + "_spun.png");
                }
            }
        }
    }
}
