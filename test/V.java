package kr.autofarm.card;
import java.nio.file.*; import java.util.*;
/** 포션 부족 창과 구매 창: 고른 만큼만 사고, 값이 다르면 사지 않는지 */
public class V { static int bad=0; static String m="/home/claude/shots/m/"; static int[] im(String k) throws Exception { for(String x:new java.io.File(m).list()) if(x.contains(k)) return F.img(m+x); throw new Exception(k); }
  static String run(int opt,int[] shop,boolean still) throws Exception { return run(opt,shop,still,null,99); }
  static String run(int opt,int[] shop,boolean still,int[] full,int cap) throws Exception { Scene s=new Scene(Files.readAllBytes(Paths.get("assets/scenes.bin"))); s.stages=new Stages(Files.readAllBytes(Paths.get("assets/map.bin"))); int[] less=im("1798253185295"),prep=im("1798253259009"); Flow f=new Flow(); int[] o=Flow.DEFAULT.clone(); o[Flow.POTION]=opt; o[Flow.STAGE]=39; int at=0,buys=0,trips=0; StringBuilder b=new StringBuilder(); long t=0;
    for(int i=0;i<400;i++){ t+=Integer.getInteger("dt",400); s.set(at==0?less:at==1?(buys>=cap?full:shop):prep,720,1280); Flow.Act a=f.step(s,s.read(),o,t); if(a==null||!a.tap) { if(a!=null&&a.stop) return b+" 멈춤:"+a.why; continue; }
      if(at==0){ if(a.x<360){ at=1; trips++; } else return "사러감 "+trips+" 구매 "+buys+" → "+a.why; }
      else if(at==1){ if(a.x==505) buys++; else if(a.x==573&&a.y==488) at=2; else return "엉뚱한 곳 "+a.x+","+a.y; }
      else { if(a.y<1100) return "출정 아님 "+a.why; if(still) at=0; else return "사러감 "+trips+" 구매 "+buys+" → "+a.why; } } return "끝나지 않음 "+b; }
  static void ck(String n,String got,String want){ boolean ok=got.startsWith(want); if(!ok)bad++; System.out.println((ok?"ok   ":"FAIL ")+n+": "+got); }
  public static void main(String[] z) throws Exception { int[] shop=im("1798253227515"),after=im("1798253242714"); Scene s=new Scene(Files.readAllBytes(Paths.get("assets/scenes.bin")));
    for(String[] k:new String[][]{{"1798253185295","pless"},{"1798253209661","pless"},{"1798253227515","pbuy"},{"1798253242714","pbuy"},{"1798253259009","prep"}}){ s.set(im(k[0]),720,1280); ck("창 "+k[0],s.read().name,k[1]); }
    int[] q={0,1,2,3,5}; for(int i=0;i<5;i++) ck(Flow.CHOICES[Flow.POTION][i],run(i,after,false),i==0?"사러감 0 구매 0":"사러감 1 구매 "+q[i]+" ");
    int[] full=im("1798328858072"); s.set(full,720,1280); ck("가득 찬 구매 창",s.read().name,"pbuy"); // 가득 차면 구매 버튼 셋이 모두 어두워진다
    for(int cap=0;cap<=3;cap++) ck(cap+"번 사고 가득 참",run(3,shop,false,full,cap),"사러감 1 구매 "+cap+" → "); ck("50개를 고르고 3번 만에 가득 참",run(4,shop,false,full,3),"사러감 1 구매 3 ");
    ck("계속 부족하면 세 번까지만",run(1,shop,true),"사러감 3 구매 3 ");
    int[] pricey=shop.clone(); for(int y=668;y<694;y++) for(int x=466;x<542;x++) pricey[y*720+x]=shop[y*720+x-146]; // 1000G 자리에 다른 값(500G)
    ck("값이 다르면 사지 않음",run(3,pricey,false),"사러감 1 구매 0 "); int[] grey=shop.clone(); for(int y=636;y<718;y++) for(int x=436;x<574;x++){ int c=shop[y*720+x],v=((c>>16&255)+(c>>8&255)+(c&255))/3; grey[y*720+x]=v<<16|v<<8|v; } ck("버튼이 회색이면 사지 않음",run(3,grey,false),"사러감 1 구매 0 ");
    System.out.println("실패 "+bad); } }
