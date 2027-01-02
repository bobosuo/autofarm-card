package kr.autofarm.card;
import java.nio.file.*; import java.util.*;
/** 장비 판매 흐름 시험: 실제 화면 사진을 게임처럼 바꿔 주며 누른 자리를 확인한다. */
public class G {
  static final String M="/home/claude/shots/m/"; static Map<String,int[]> im=new HashMap<>();
  static int[] img(String k) throws Exception { int[] c=im.get(k); if(c==null){ String f=null; for(java.io.File x:new java.io.File(M).listFiles()) if(x.getName().contains("blob-"+k)) f=x.getPath(); c=F.img(f); im.put(k,c);} return c.clone(); }
  static final String FULL="1798123907756",SHOP="1798124425845",SEL="1798124571481",OK="1798124589052",OK2="1798338267019",SOLD="1798124604759",TOWN="1798124626094",MAP="1798108573962";
  static void sw(int[] p,int x,int y,int w){ // 버튼 켜짐과 꺼짐을 바꾼다: 좌우로 뒤집기
    for(int j=y-14;j<=y+14;j++){ for(int a=x-w-6,b=x+w+6;a<b;a++,b--){ int t=p[j*720+a]; p[j*720+a]=p[j*720+b]; p[j*720+b]=t; } } }
  public static void main(String[] z) throws Exception { Scene s=new Scene(Files.readAllBytes(Paths.get("assets/scenes.bin"))); s.stages=new Stages(Files.readAllBytes(Paths.get("assets/map.bin"))); int bad=0; Random r=new Random(5);
    for(int n=0;n<40;n++){ Flow f=new Flow(); int[] o=Flow.DEFAULT.clone(); o[Flow.SELL]=1; if(n>0){ o[Flow.TIER]=r.nextInt(10); o[Flow.KEEP]=r.nextInt(4); o[Flow.STAR]=r.nextInt(2); for(int i=0;i<6;i++)o[Flow.GRADE+i]=r.nextInt(2); o[Flow.GRADE+r.nextInt(6)]=1; }
      boolean[] on={true,true,true,false,true,true,true,false,false,false,true,true,true,true,true,true,false,false,false,false}; if(n>1)for(int i=0;i<20;i++)on[i]=r.nextBoolean(); int keep=n>1?r.nextInt(4):3; String st="full"; StringBuilder log=new StringBuilder(); boolean confirmed=false; long t=0; String end="시간 초과"; int still=n%5==4?1:0; boolean rich=o[Flow.GRADE+3]+o[Flow.GRADE+4]+o[Flow.GRADE+5]>0; String prev=st; long moved=-9999; int drop=n%7==3?1:0;
      for(int i=0;i<700;i++,t+=Integer.getInteger("dt",380)){ int[] p;
        if(st.equals("bulk")){ p=img(keep==0?"1798124513864":keep==1?"1798124505884":keep==2?"1798124497543":"1798124443603"); for(int k=0;k<20;k++){ boolean base=k<3||k>=4&&k<7||k>=10&&k<16; if(on[k]!=base) sw(p,k<4?192:k<10?372:539,302+(int)Math.round(42.65*(k<4?k:k<10?k-4:k-10)),k<4?63:k<10?81:52); } }
        else p=img(st.equals("full")?FULL:st.equals("shop")?SHOP:st.equals("sel")?SEL:st.equals("ok")?(rich?OK2:OK):st.equals("sold")?SOLD:TOWN);
        // 누른 직후에는 확인 창이 아직 없고, 눌린 판매 버튼만 잠깐 어둡게 보인다 (v0.15.0이 이것을 '다 팔림'으로 잘못 봤다)
        if(!st.equals(prev)){ prev=st; moved=t; } if(t-moved<700&&st.equals("ok")){ p=img(SEL); for(int j=780;j<820;j++)for(int k=370;k<600;k++){ int c=p[j*720+k]; p[j*720+k]=0xff000000|(c>>16&255)/2<<16|(c>>8&255)/2<<8|(c&255)/2; } }
        s.set(p,720,1280); Scene.Hit h=s.read(); Flow.Act a=f.step(s,h,o,t); if(a==null)continue; if(a.stop){end="멈춤: "+a.why;break;} if(!a.tap)continue;
        String was=st; int x=a.x,y=a.y;
        if(st.equals("full")){ if(x==469)st="shop"; } else if(st.equals("shop")){ if(x==229)st="bulk"; else if(x==606)st="town"; }
        else if(st.equals("bulk")){ int hit=-1; for(int k=0;k<20;k++) if(Math.abs(x-(k<4?192:k<10?372:539))<5&&Math.abs(y-(302+42.65*(k<4?k:k<10?k-4:k-10)))<5)hit=k; if(hit>=0)on[hit]^=true; else if(y==535)keep+=x<190?-1:1; else if(y==811){ st="sel"; boolean g=keep==o[Flow.KEEP]; for(int k=0;k<20;k++){ boolean w=k<3||k==3&&o[Flow.STAR]==1||k>=4&&k<10&&o[Flow.GRADE+k-4]==1||k>=10&&k-10<=o[Flow.TIER]; g&=w==on[k]; } if(!g){log.append(" 조건 틀림!");bad++;} } }
        else if(st.equals("sel")){ if(x==485){ if(drop==1)drop=2; else st="ok"; } } else if(st.equals("ok")){ if(x==469&&Math.abs(y-(rich?541:531))<4){st="sold";confirmed=true;} else st="sel"; } else if(st.equals("sold")){ if(x==606)st="town"; } else if(st.equals("town")){ if(x==359&&y==1022){ if(still==1){st="full";still=2;continue;} end="지도로"; break; } }
        if(n<1) log.append("\n   ").append(was).append(" @").append(x).append(",").append(y).append(" ").append(a.why); }
      boolean good=confirmed&&(n%5==4?(end.startsWith("멈춤: 팔았는데도")||end.startsWith("멈춤: 팔 장비가")):end.equals("지도로")); if(!good)bad++; if(n<1||!good)System.out.println(n+" "+end+" 확인="+confirmed+log); }
    // 팔지 않기로 한 에픽 이상이 섞인 확인 창에서는 확인을 누르지 않는다
    { Flow f=new Flow(); int[] o=Flow.DEFAULT.clone(); o[Flow.SELL]=1; for(int i=0;i<6;i++) o[Flow.GRADE+i]=i<3?1:0; String st="full"; Flow.Act e=null; boolean pressed=false; int rare=0; for(int t=0;t<60000;t+=300){ int[] p=st.equals("full")?img(FULL):st.equals("shop")?img(SHOP):st.equals("bulk")?img("1798124513864"):st.equals("sel")?img(SEL):img(OK2); s.set(p,720,1280); e=f.step(s,s.read(),o,t); if(e==null||e.stop) break; if(!e.tap) continue; if(st.equals("full")) st="shop"; else if(st.equals("shop")) st="bulk"; else if(st.equals("bulk")&&e.y==811) st="sel"; else if(st.equals("sel")) st="ok"; else if(st.equals("ok")) pressed=true; }
      System.out.println("에픽이 섞임: "+st+" "+(e!=null&&e.stop)+" "+(e==null?"":e.why)+" 눌림="+pressed); if(!st.equals("ok")||e==null||!e.stop||pressed) bad++; }
    // 실제 화면: 별 칸이 꺼진 것과 켜진 것을 읽고, 설정과 다르면 그 칸만 누른다
    for(String k:new String[]{"umg8f5","fxf4bc"}) for(int st=0;st<2;st++){ String q=null; for(java.io.File x:new java.io.File("/home/claude/shots/icon").listFiles()) if(x.getName().contains(k)) q=x.getPath(); s.set(F.img(q),720,1280); int pr=s.pressed(192,430,63); Flow f=new Flow(); int[] o=Flow.DEFAULT.clone(); o[Flow.SELL]=1; o[Flow.TIER]=5; o[Flow.KEEP]=1; o[Flow.STAR]=st; for(int i=0;i<6;i++)o[Flow.GRADE+i]=1; java.lang.reflect.Field sf=Flow.class.getDeclaredField("sell"); sf.setAccessible(true); sf.setInt(f,1); Flow.Act a=null; for(int i=0;i<12&&(a==null||!a.tap);i++) a=f.step(s,s.read(),o,5000+i*300); boolean on=k.equals("fxf4bc"); boolean good=pr==(on?1:0)&&a!=null&&a.tap&&(on==(st==1)?a.y==811:a.x==192&&Math.abs(a.y-430)<4); if(!good)bad++; System.out.println("별 칸 "+(on?"켜짐":"꺼짐")+" 읽음="+pr+" 설정="+st+" → "+(a==null?"":a.x+","+a.y+" "+a.why)+(good?"":"  FAIL")); }
    // 판매를 꺼 두면 가득 찼을 때 멈춘다
    Flow f=new Flow(); s.set(img(FULL),720,1280); Flow.Act a=null; for(int i=0;i<3;i++)a=f.step(s,s.read(),Flow.DEFAULT.clone(),i*400); System.out.println("판매 꺼짐: "+a.stop+" "+a.why); if(!a.stop)bad++;
    System.out.println("판매 흐름 40번 중 문제 "+bad); } }
