package kr.autofarm.card;

import android.app.PendingIntent;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.function.Consumer;
import org.json.JSONObject;

/** 공개 저장소의 latest.json을 보고 새 버전을 받아 설치한다. 누를 때만 움직인다. 서명이 다르면 안드로이드가 설치를 거부한다. */
public final class Up extends BroadcastReceiver {
    static final String BASE = "https://raw.githubusercontent.com/bobosuo/autofarm-card/main/";
    private static volatile boolean busy; private static Consumer<String> out = m -> { };
    static String name(Context c) { try { return "v" + c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName; } catch (PackageManager.NameNotFoundException e) { return "?"; } }
    static long code(Context c) { try { PackageInfo i = c.getPackageManager().getPackageInfo(c.getPackageName(), 0); return Build.VERSION.SDK_INT >= 28 ? i.getLongVersionCode() : i.versionCode; } catch (PackageManager.NameNotFoundException e) { return 0; } }
    private static void say(Context c, String m) { Store.log(c, "업데이트: " + m); new Handler(Looper.getMainLooper()).post(() -> out.accept(m)); }

    static void check(Context act, Consumer<String> show) {
        out = show; if (busy) return; Context c = act.getApplicationContext();
        if (!c.getPackageManager().canRequestPackageInstalls()) {
            say(c, "이 앱의 설치를 허용한 뒤 다시 눌러 주세요");
            act.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + c.getPackageName()))); return;
        }
        busy = true; say(c, "새 버전 확인 중");
        new Thread(() -> {
            try {
                JSONObject j = new JSONObject(new String(get(BASE + "latest.json?t=" + System.currentTimeMillis(), 65536), "UTF-8"));
                if (j.getLong("code") <= code(c)) { say(c, "최신 버전이에요 · " + name(c)); return; }
                String file = j.getString("file"); if (!file.matches("[A-Za-z0-9._-]+\\.apk")) throw new IOException("파일 이름");
                say(c, "v" + j.getString("name") + " 받는 중"); byte[] b = get(BASE + "apk/" + file, 20 << 20);
                StringBuilder h = new StringBuilder(); for (byte x : MessageDigest.getInstance("SHA-256").digest(b)) h.append(String.format("%02x", x));
                if (!h.toString().equalsIgnoreCase(j.getString("sha256"))) throw new IOException("받은 파일이 달라요");
                install(c, b); say(c, "v" + j.getString("name") + " 설치 중");
            } catch (Exception e) { say(c, "실패 · " + e.getMessage()); } finally { busy = false; }
        }).start();
    }
    private static byte[] get(String url, int max) throws IOException {
        HttpURLConnection u = (HttpURLConnection) new URL(url).openConnection(); u.setConnectTimeout(15000); u.setReadTimeout(30000); u.setUseCaches(false);
        try {
            if (u.getResponseCode() != 200) throw new IOException("서버 응답 " + u.getResponseCode());
            try (InputStream in = u.getInputStream()) { ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] b = new byte[16384]; int n; while ((n = in.read(b)) > 0) { o.write(b, 0, n); if (o.size() > max) throw new IOException("파일이 너무 커요"); } return o.toByteArray(); }
        } finally { u.disconnect(); }
    }
    private static void install(Context c, byte[] b) throws IOException {
        PackageInstaller pi = c.getPackageManager().getPackageInstaller(); PackageInstaller.SessionParams p = new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        p.setAppPackageName(c.getPackageName()); if (Build.VERSION.SDK_INT >= 31) p.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED);
        int id = pi.createSession(p);
        try (PackageInstaller.Session s = pi.openSession(id)) {
            try (OutputStream o = s.openWrite("app", 0, b.length)) { o.write(b); s.fsync(o); }
            s.commit(PendingIntent.getBroadcast(c, 7, new Intent(c, Up.class), PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0)).getIntentSender());
        }
    }
    @Override public void onReceive(Context c, Intent i) {
        int s = i.getIntExtra(PackageInstaller.EXTRA_STATUS, -99);
        if (s == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            Intent q = i.getParcelableExtra(Intent.EXTRA_INTENT); say(c, "설치 창에서 확인을 눌러 주세요"); if (q != null) c.startActivity(q.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } else if (s == PackageInstaller.STATUS_SUCCESS) say(c, "설치 완료"); else say(c, "설치 실패 " + s + " " + i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE));
    }
}
