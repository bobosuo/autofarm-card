package kr.autofarm.card;

import android.app.Service;
import android.content.Intent;
import android.os.*;
import java.util.*;

/**
 * 안드로이드가 접근성 연결을 넘겨주는 자리. 실제 일은 Core가 한다.
 * 앱을 업데이트하면 옛 연결이 남아 여러 겹으로 붙고, 그중 하나가 끊길 때 안드로이드 기본 코드는
 * 번호를 보지 않고 지금 쓰는 연결까지 지운다. 여기서 번호를 보고 걸러 살아 있는 연결을 지킨다.
 */
public class Svc extends Service {
    private static final String DESC = "android.accessibilityservice.IAccessibilityServiceClient";
    private static final int INIT = 1;
    private Core core; private IBinder real;
    private final LinkedHashMap<Integer, IBinder[]> links = new LinkedHashMap<>(); private int cur = -1, tries;

    @Override public void onCreate() { super.onCreate(); core = new Core(); core.attach(this); core.onCreate(); }
    @Override public IBinder onBind(Intent i) {
        real = core.onBind(i);
        return new Binder() {
            @Override protected boolean onTransact(int code, Parcel d, Parcel r, int flags) throws RemoteException {
                if (code == INIT && !pass(d)) return true;
                d.setDataPosition(0); return real.transact(code, d, r, flags);
            }
        };
    }
    /** 연결·끊김 신호를 본다. 그대로 넘길 것이면 true. */
    private synchronized boolean pass(Parcel d) {
        IBinder c, t; int id;
        try { d.setDataPosition(0); d.enforceInterface(DESC); c = d.readStrongBinder(); id = d.readInt(); t = d.readStrongBinder(); }
        catch (RuntimeException e) { Store.log(this, "연결 신호를 읽지 못함 " + e); return true; }
        if (c != null) { links.remove(id); links.put(id, new IBinder[]{c, t}); cur = id; tries = 0; Store.log(this, "연결 " + id + "번 들어옴 · " + links.size() + "겹"); return true; }
        links.remove(id);
        if (id != cur) { Store.log(this, "옛 연결 " + id + "번 끊김 · " + cur + "번 그대로 사용"); return false; }
        if (links.isEmpty()) { cur = -1; Store.log(this, "연결 " + id + "번 끊김 · 남은 연결 없음"); return true; }
        int n = 0; for (int k : links.keySet()) n = k; Store.log(this, "연결 " + id + "번 끊김 · " + n + "번으로 바꿈"); use(n); return false;
    }
    /** 지금 연결로 화면을 못 받을 때 남은 다른 연결로 바꾼다. 다 써 봤으면 false. */
    synchronized boolean rotate() {
        if (links.isEmpty() || tries >= links.size()) return false; tries++;
        List<Integer> k = new ArrayList<>(links.keySet()); int at = k.indexOf(cur), n = k.get(at <= 0 ? k.size() - 1 : at - 1);
        Store.log(this, "연결을 " + n + "번으로 바꿔 봄 · " + tries + "/" + links.size()); use(n); return true;
    }
    synchronized void good() { tries = 0; }
    private void use(int id) {
        IBinder[] b = links.get(id); cur = id; Parcel p = Parcel.obtain();
        try { p.writeInterfaceToken(DESC); p.writeStrongBinder(b[0]); p.writeInt(id); p.writeStrongBinder(b[1]); real.transact(INIT, p, null, IBinder.FLAG_ONEWAY); }
        catch (RemoteException | RuntimeException e) { Store.log(this, "연결 바꾸기 실패 " + e); } finally { p.recycle(); }
    }
    @Override public boolean onUnbind(Intent i) { synchronized (this) { links.clear(); cur = -1; } core.onUnbind(i); return false; }
    @Override public void onDestroy() { core.onDestroy(); super.onDestroy(); }
}
