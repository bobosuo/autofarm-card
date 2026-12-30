package kr.autofarm.card;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.graphics.PixelFormat;
import android.hardware.display.*;
import android.media.*;
import android.media.projection.*;
import android.os.*;
import android.util.DisplayMetrics;
import android.view.*;
import java.nio.*;

/** 화면 공유로 화면을 받는다. 화면이 바뀔 때만 새 그림이 오므로 마지막 그림을 보관한다. */
public class Cap extends Service {
    static volatile Cap live;
    private volatile MediaProjection mp; private VirtualDisplay vd; private ImageReader ir; private HandlerThread th; private Handler h;
    private int W, H; private byte[] row;

    static boolean on() { Cap c = live; return c != null && c.mp != null; }

    @Override public int onStartCommand(Intent in, int f, int id) {
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("cap", "화면 읽기", NotificationManager.IMPORTANCE_LOW));
        Notification n = new Notification.Builder(this, "cap").setSmallIcon(R.drawable.ic).setContentTitle("오토팜 카드가 화면을 읽고 있어요")
            .setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, Main.class), PendingIntent.FLAG_IMMUTABLE)).build();
        if (Build.VERSION.SDK_INT >= 29) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION); else startForeground(1, n);
        Intent data = in == null ? null : (Intent) in.getParcelableExtra("data");
        if (data == null) { stopSelf(); return START_NOT_STICKY; }
        release();
        try {
            th = new HandlerThread("cap"); th.start(); h = new Handler(th.getLooper());
            mp = getSystemService(MediaProjectionManager.class).getMediaProjection(in.getIntExtra("code", 0), data);
            final MediaProjection mine = mp;
            mp.registerCallback(new MediaProjection.Callback() { @Override public void onStop() { if (mp != mine) return; Store.log(Cap.this, "화면 공유 종료"); live = null; stopSelf(); } }, h);
            DisplayMetrics m = new DisplayMetrics(); ((WindowManager) getSystemService(WINDOW_SERVICE)).getDefaultDisplay().getRealMetrics(m);
            W = m.widthPixels; H = m.heightPixels;
            ir = ImageReader.newInstance(W, H, PixelFormat.RGBA_8888, 3);
            ir.setOnImageAvailableListener(r -> take(r), h);
            vd = mp.createVirtualDisplay("card", W, H, m.densityDpi, DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, ir.getSurface(), null, h);
            live = this; Store.prefs(this).edit().putBoolean("cap", true).apply(); Store.log(this, "화면 공유 시작 " + W + "x" + H);
        } catch (RuntimeException e) { Store.log(this, "화면 공유 실패 " + e); release(); stopSelf(); }
        return START_NOT_STICKY;
    }
    /** 새 그림이 올 때마다 이전 것을 닫고 최신 것만 쥐고 있는다. 복사는 판독할 때만 한다. */
    private void take(ImageReader r) {
        synchronized (this) {
            if (r != ir) return;
            try { Image n = r.acquireLatestImage(); if (n != null) { if (held != null) held.close(); held = n; } } catch (RuntimeException ignored) { }
        }
    }
    private Image held;
    synchronized Core.Frame frame() {
        if (held == null) return null;
        Image.Plane p = held.getPlanes()[0]; ByteBuffer b = p.getBuffer().duplicate(); int rs = p.getRowStride();
        if (row == null || row.length < W * 4) row = new byte[W * 4];
        int[] px = new int[W * H];
        for (int y = 0, o = 0; y < H; y++) {
            b.position(y * rs); b.get(row, 0, W * 4);
            for (int x = 0, k = 0; x < W; x++, k += 4) px[o++] = 0xff000000 | (row[k] & 255) << 16 | (row[k + 1] & 255) << 8 | row[k + 2] & 255;
        }
        return new Core.Frame(px, W, H);
    }
    private void release() {
        if (vd != null) vd.release(); vd = null;
        synchronized (this) { if (held != null) held.close(); held = null; if (ir != null) ir.close(); ir = null; }
        MediaProjection m = mp; mp = null; if (m != null) try { m.stop(); } catch (RuntimeException ignored) { }
        if (th != null) th.quitSafely(); th = null;
    }
    @Override public void onDestroy() { if (live == this) live = null; release(); super.onDestroy(); }
    @Override public IBinder onBind(Intent i) { return null; }
}
