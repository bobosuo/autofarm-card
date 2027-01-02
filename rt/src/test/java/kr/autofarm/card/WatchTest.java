package kr.autofarm.card;
import android.app.*; import android.content.*; import android.os.*; import android.view.*; import android.widget.*;
import org.junit.*; import org.junit.runner.*; import org.robolectric.*; import org.robolectric.annotation.*; import org.robolectric.shadows.*;
import java.lang.reflect.*; import java.util.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk={30,33},qualifiers="w360dp-h640dp-xhdpi")
public class WatchTest {
  static Object get(Object o,String n) throws Exception { Field f=o.getClass().getDeclaredField(n); f.setAccessible(true); return f.get(o); }
  static void set(Object o,String n,Object v) throws Exception { Field f=o.getClass().getDeclaredField(n); f.setAccessible(true); f.set(o,v); }
  static Method m(Object o,String n,Class<?>... c) throws Exception { Method f=o.getClass().getDeclaredMethod(n,c); f.setAccessible(true); return f; }
  static int[] img(String f) throws Exception { java.awt.image.BufferedImage b=javax.imageio.ImageIO.read(new java.io.File(f)),q=new java.awt.image.BufferedImage(720,1280,1); java.awt.Graphics2D g=q.createGraphics(); g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR); g.drawImage(b,0,0,720,1280,null); int[] p=q.getRGB(0,0,720,1280,null,0,720); return p; }
  static Notification note(Context c,int id){ return Shadows.shadowOf(c.getSystemService(NotificationManager.class)).getNotification(id); }
  @Test public void 알림과재시도와기록() throws Exception {
    Svc v=Robolectric.buildService(Svc.class).create().get(); Core s=(Core)get(v,"core"); Store.load(s); Store.clearRuns(s); Store.auto=Store.touch=true; Store.shuffle=false; Store.collect=false; Store.decks.get(0).clear(); Store.decks.get(0).add(64); Store.cur=0; Store.save(s);
    SharedPreferences sp=Store.prefs(s); m(s,"setup").invoke(s); ShadowLooper.idleMainLooper(); Assert.assertNotNull(Core.live);
    s.begin(); Assert.assertTrue(Core.running);
    // 연결이 끊기면 기다렸다 다시 시도하고, 알림을 띄운다
    m(s,"cut").invoke(s); Assert.assertFalse(Core.running); Assert.assertTrue(Core.active()); Assert.assertTrue(sp.getBoolean("wait",false)); Notification n=note(s,3); Assert.assertNotNull("끊김 알림",n); System.out.println("알림 "+n.extras.getString("android.title")+" / "+n.extras.getCharSequence("android.text")+" / "+Core.status);
    // 정지를 누르면 재시도도 취소된다
    s.toggle(); Assert.assertFalse(Core.active()); Assert.assertFalse(sp.getBoolean("wait",true)); Assert.assertNull("정지하면 알림도 치움",note(s,3));
    // 스스로 멈춘 경우에는 이유를 알린다
    s.begin(); s.halt("맥주가 무한이 아니라 출정하지 않고 멈춤"); Assert.assertTrue(note(s,3).extras.getCharSequence("android.text").toString().contains("맥주")); s.begin(); Assert.assertNull("다시 시작하면 치움",note(s,3));
    // 5분 넘게 진행이 없으면 한 번만 알린다
    long g=(Long)get(s,"gen"); HandlerThread th=(HandlerThread)get(s,"th"); Shadows.shadowOf(th.getLooper()).idle(); set(s,"progress",SystemClock.uptimeMillis()-301000); m(s,"loop",long.class).invoke(s,g); Assert.assertTrue(note(s,3).extras.getString("android.title").contains("진행이 없어요")); Assert.assertTrue((Boolean)get(s,"told"));
    Method hd=m(s,"handle",Core.Frame.class,long.class); set(s,"doubt",false);
    // 승리 화면: 숫자를 읽고 기록한 뒤에 다음 판을 누른다
    java.io.File w=null; for(java.io.File x:new java.io.File("/home/claude/shots/m").listFiles()) if(x.getName().contains("1798164909725")) w=x; int[] win=img(w.getPath()); ShadowAccessibilityService sh=Shadows.shadowOf((android.accessibilityservice.AccessibilityService)s); int t0=sh.getGesturesDispatched().size();
    for(int i=0;i<10;i++){ hd.invoke(s,new Core.Frame(win.clone(),720,1280),g); SystemClock.sleep(400); ShadowLooper.idleMainLooper(); }
    List<Tally.Run> l=Store.runs(s); Assert.assertEquals("한 판에 한 번만",1,l.size()); Assert.assertEquals(247222,l.get(0).exp); Assert.assertEquals(155553,l.get(0).gold); Assert.assertEquals(281,l.get(0).sec); Assert.assertTrue("다음 판을 누름",sh.getGesturesDispatched().size()>t0); Assert.assertNull("진행하면 알림을 치움",note(s,3)); System.out.println("기록 "+l.get(0).line());
    // 눌러도 그대로면 남은 연결로 바꾼다
    set(s,"idle",0); int before=(Integer)get(v,"tries"); Map<Integer,IBinder[]> lk=(Map<Integer,IBinder[]>)get(v,"links"); IBinder rb=v.onBind(null); for(int i=1;i<=3;i++) LinkTest.init(rb,LinkTest.conn(),i); ShadowLooper.idleMainLooper(); Method pr=m(s,"pressed",int.class,int.class,boolean.class,String.class); boolean run=Core.running; Core.running=true; for(int i=0;i<9;i++) pr.invoke(s,360,560,true,""); Assert.assertEquals("누른 것이 끝날 때까지는 그대로",3,get(v,"cur")); for(int i=0;i<20&&!Integer.valueOf(2).equals(get(v,"cur"));i++){ SystemClock.sleep(100); Thread.sleep(50); ShadowLooper.idleMainLooper(); } Assert.assertEquals("다른 연결로",2,get(v,"cur")); System.out.println("연결 3 → "+get(v,"cur"));
    s.halt("멈춤");
    Main a=Robolectric.buildActivity(Main.class).setup().get(); TextView[] fh=(TextView[])get(a,"fh"); fh[4].performClick(); ShadowLooper.idleMainLooper(); System.out.println(fh[4].getText()+"\n"+((TextView)get(a,"recs")).getText()+"\n"+((TextView)get(a,"bell")).getText());
    Assert.assertTrue(((TextView)get(a,"recs")).getText().toString().contains("24.7만")); ((TextView)get(a,"bell")).performClick();
  }
  @Test public void 모르는창빠져나오기() throws Exception {
    Svc v=Robolectric.buildService(Svc.class).create().get(); Core s=(Core)get(v,"core"); Store.load(s); Store.auto=Store.touch=true; Store.collect=false; Store.shuffle=false; Store.decks.get(0).clear(); Store.decks.get(0).add(64); Store.cur=0; Store.save(s); m(s,"setup").invoke(s); ShadowLooper.idleMainLooper(); s.begin(); Assert.assertTrue(Core.running); long g=(Long)get(s,"gen"); Shadows.shadowOf(((HandlerThread)get(s,"th")).getLooper()).idle();
    java.io.File w=null; for(java.io.File x:new java.io.File("/home/claude/shots/m").listFiles()) if(x.getName().contains("1798253185295")) w=x; int[] p=img(w.getPath()); for(int y=555;y<600;y++) for(int x=290;x<430;x++) p[y*720+x]=0xFF0A1440; // 제목을 지워 모르는 창으로 만든다
    Method hd=m(s,"handle",Core.Frame.class,long.class); ShadowAccessibilityService sh=Shadows.shadowOf((android.accessibilityservice.AccessibilityService)s); int t0=sh.getGesturesDispatched().size(), at90=-1; long st=SystemClock.uptimeMillis();
    java.util.Random r=new java.util.Random(1); for(int i=0;i<240;i++){ int[] q=p.clone(); for(int k=0;k<20000;k++){ int o=r.nextInt(60*720); q[o]=r.nextInt(); } hd.invoke(s,new Core.Frame(q,720,1280),g); set(s,"lost",0); SystemClock.sleep(1000); ShadowLooper.idleMainLooper(); int n=sh.getGesturesDispatched().size()-t0; if(n>0&&at90<0) at90=(int)((SystemClock.uptimeMillis()-st)/1000); }
    int n=sh.getGesturesDispatched().size()-t0; System.out.println("X 첫 누름 "+at90+"초 뒤, 모두 "+n+"번, 알림 "+(note(s,3)==null?"없음":note(s,3).extras.getString("android.title"))); Assert.assertTrue(at90>=90&&at90<=110); Assert.assertEquals(5,n); System.out.println("상태 "+Core.running+" / "+Core.status+" / 실패 "+get(s,"shotFails")); Assert.assertNotNull(note(s,3)); Assert.assertTrue(Core.running);
    s.halt("멈춤");
    Main a=Robolectric.buildActivity(Main.class).setup().get(); TextView dc=(TextView)get(a,"disc"); System.out.println(dc.getText()); dc.performClick(); android.app.AlertDialog dl=(android.app.AlertDialog)ShadowDialog.getLatestDialog(); Assert.assertTrue(dl.isShowing()); ((TextView)dl.getWindow().getDecorView().findViewWithTag("hook")).setText("https://evil.kr/api/webhooks/1/2"); dl.getButton(-1).performClick(); ShadowLooper.idleMainLooper(); Assert.assertEquals("",Store.prefs(a).getString("hook","")); 
  }
  @Test public void 모르는창사진() throws Exception {
    Svc v=Robolectric.buildService(Svc.class).create().get(); Core s=(Core)get(v,"core"); Store.load(s); for(java.io.File f:Store.unknown(s)) f.delete(); Method u=m(s,"unknown",Core.Frame.class,int.class); java.util.Random r=new java.util.Random(2);
    String[] k={"1798290981548","1798293603861","1798253185295"}; int[] by={1055,889,692}; for(int t=0;t<3;t++) for(int i=0;i<3;i++){ java.io.File w=null; for(java.io.File x:new java.io.File("/home/claude/shots/m").listFiles()) if(x.getName().contains(k[i])) w=x; int[] p=img(w.getPath()); for(int q=0;q<60000;q++){ int o=r.nextInt(150*720); p[o]=r.nextInt(); } u.invoke(s,new Core.Frame(p,720,1280),by[i]); SystemClock.sleep(1500); }
    int n=Store.unknown(s).length; System.out.println("모르는 창 사진 "+n+"장"); Assert.assertEquals("같은 창은 한 장만",3,((List<?>)get(s,"met")).size()); Assert.assertTrue(n>=1&&n<=3);
    Store.prefs(s).edit().putLong("tidied",Up.code(s)).commit(); // 아래 창을 볼 동안에는 자동 정리를 끈다
    Main a=Robolectric.buildActivity(Main.class).setup().get(); TextView b=(TextView)get(a,"unk"); Assert.assertTrue(b.getText().toString().contains("장")); b.performClick(); Assert.assertTrue(((android.app.AlertDialog)ShadowDialog.getLatestDialog()).isShowing());
    Assert.assertEquals("이제 아는 창의 사진은 정리",n,Store.tidy(s)); Assert.assertEquals(0,Store.unknown(s).length);
  }
}
