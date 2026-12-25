package kr.autofarm.card;
import android.accessibilityservice.*; import android.os.*; import android.view.accessibility.*;
import org.junit.*; import org.junit.runner.*; import org.robolectric.*; import org.robolectric.annotation.*; import org.robolectric.shadows.*;
import java.lang.reflect.*; import java.util.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk={33})
public class LinkTest {
  static final String D="android.accessibilityservice.IAccessibilityServiceClient";
  static void init(IBinder b,IBinder c,int id) throws Exception { Parcel p=Parcel.obtain(); p.writeInterfaceToken(D); p.writeStrongBinder(c); p.writeInt(id); p.writeStrongBinder(c==null?null:new Binder()); b.transact(1,p,null,IBinder.FLAG_ONEWAY); p.recycle(); }
  static int id(AccessibilityService s) throws Exception { Field f=AccessibilityService.class.getDeclaredField("mConnectionId"); f.setAccessible(true); return f.getInt(s); }
  static IBinder conn(){ return new Binder(){ @Override protected boolean onTransact(int c,Parcel d,Parcel r,int f){ if(r!=null) r.writeNoException(); return true; } }; }
  @Test public void 연결이겹쳐도유지() throws Exception {
    // 고치기 전 구조: 옛 연결이 끊기면 지금 연결 번호까지 사라진다
    Core raw=new Core(); Method ab=android.content.ContextWrapper.class.getDeclaredMethod("attachBaseContext",android.content.Context.class); ab.setAccessible(true); ab.invoke(raw,RuntimeEnvironment.getApplication());
    IBinder rb=raw.onBind(null); init(rb,conn(),1); init(rb,conn(),2); init(rb,null,1); ShadowLooper.idleMainLooper(); int bad=id(raw);
    Svc v=Robolectric.buildService(Svc.class).create().get(); IBinder b=v.onBind(null); Field cf=Svc.class.getDeclaredField("core"); cf.setAccessible(true); Core k=(Core)cf.get(v);
    for(int i=1;i<=5;i++) init(b,conn(),i); init(b,null,2); init(b,null,1); ShadowLooper.idleMainLooper(); Assert.assertEquals("옛 연결이 끊겨도 유지",5,id(k));
    init(b,null,5); ShadowLooper.idleMainLooper(); Assert.assertEquals("쓰던 연결이 끊기면 남은 것으로",4,id(k));
    Assert.assertTrue(v.rotate()); ShadowLooper.idleMainLooper(); Assert.assertEquals(3,id(k)); Assert.assertTrue(v.rotate()); Assert.assertFalse("끝없이 돌지 않음",v.rotate()); ShadowLooper.idleMainLooper(); Assert.assertEquals(4,id(k));
    init(b,null,3); init(b,null,4); ShadowLooper.idleMainLooper(); Assert.assertEquals("모두 끊기면 끊김",-1,id(k)); Assert.assertFalse(v.rotate());
    init(b,conn(),9); ShadowLooper.idleMainLooper(); Assert.assertEquals(9,id(k));
    System.out.println("연결시험 SDK"+Build.VERSION.SDK_INT+" 고치기 전 번호 "+bad+" · 고친 뒤 유지 확인"); Assert.assertEquals(-1,bad);
  }
}
