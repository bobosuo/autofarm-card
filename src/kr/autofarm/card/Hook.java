package kr.autofarm.card;

import java.io.*;
import java.net.*;
import java.util.regex.Pattern;

/** 디스코드 채널로 알림을 보낸다. 주소를 아는 사람은 누구나 글을 쓸 수 있으므로 기록이나 저장 파일에 남기지 않는다. */
final class Hook {
    private static final Pattern OK = Pattern.compile("https://(?:(?:ptb|canary)\\.)?discord(?:app)?\\.com/api/(?:v\\d+/)?webhooks/\\d{5,25}/[\\w-]{20,120}");
    static String clean(String s) { s = s == null ? "" : s.trim(); return OK.matcher(s).matches() ? s : null; }
    static String json(String t) {
        StringBuilder b = new StringBuilder("{\"username\":\"오토팜 카드\",\"allowed_mentions\":{\"parse\":[]},\"content\":\"");
        for (int i = 0; i < t.length() && i < 1500; i++) { char c = t.charAt(i); if (c == '"' || c == '\\') b.append('\\').append(c); else if (c == '\n') b.append("\\n"); else if (c < 32) b.append(' '); else b.append(c); }
        return b.append("\"}").toString();
    }
    /** 한 번 보낸다. 성공이면 null, 아니면 사람이 읽을 이유. */
    static String send(String url, String text) {
        HttpURLConnection u = null;
        try {
            u = (HttpURLConnection) new URL(url).openConnection(); u.setConnectTimeout(15000); u.setReadTimeout(20000); u.setRequestMethod("POST"); u.setDoOutput(true); u.setInstanceFollowRedirects(false);
            u.setRequestProperty("Content-Type", "application/json; charset=utf-8"); u.setRequestProperty("User-Agent", "AutoFarmCard/1.0");
            try (OutputStream o = u.getOutputStream()) { o.write(json(text).getBytes("UTF-8")); }
            int c = u.getResponseCode(); return c / 100 == 2 ? null : c == 401 || c == 404 ? "주소가 지워졌거나 틀렸어요" : c == 429 ? "너무 자주 보냈어요" : "디스코드 응답 " + c;
        } catch (IOException e) { return "인터넷 연결 실패"; } finally { if (u != null) u.disconnect(); }
    }
    /** 안 되면 30초 간격으로 세 번까지 보낸다. */
    static void later(String url, String text, java.util.function.Consumer<String> done) {
        Thread t = new Thread(() -> { String r = null; for (int i = 0; i < 3; i++) { r = send(url, text); if (r == null || r.startsWith("주소")) break; try { Thread.sleep(30000); } catch (InterruptedException e) { break; } } done.accept(r); }, "hook"); t.setDaemon(true); t.start();
    }
}
