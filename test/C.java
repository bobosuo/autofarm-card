package kr.autofarm.card; import java.nio.file.*;
/** 마지막 카드 한 장 화면을 알아보고 누르는지, 다른 화면에서 헷갈리지 않는지, 막혔을 때 쓰는 한 장 찾기가 맞는 높이를 주는지 */
public class C { static int bad; static void t(boolean ok,String w){ if(!ok)bad++; System.out.println((ok?"ok   ":"FAIL ")+w); }
 public static void main(String[] z) throws Exception { Scene s=new Scene(Files.readAllBytes(Paths.get("assets/scenes.bin"))); s.stages=new Stages(Files.readAllBytes(Paths.get("assets/map.bin"))); int n=0,one=0; StringBuilder w=new StringBuilder();
  for(String d:new String[]{"/home/claude/shots/m/","/home/claude/shots/autofarm_card_1224_183501/","/home/claude/shots/"}) for(java.io.File x:new java.io.File(d).listFiles()) if(x.getName().endsWith(".jpg")){ int[] p; try{p=F.img(x.getPath());}catch(Exception e){continue;} if(p==null||p.length!=720*1280)continue; s.set(p,720,1280); n++; String k=s.read().name; boolean want=x.getName().contains("cpkvgv")||x.getName().contains("s8yf9h"); if(k.equals("final")!=want) t(false,x.getName()+" "+k);
   if(want){ Flow f=new Flow(); Flow.Act a=null; for(int i=0;i<10&&(a==null||!a.tap);i++) a=f.step(s,s.read(),Flow.DEFAULT.clone(),5000+i*170); t(a!=null&&a.tap&&a.x==360&&a.y>450&&a.y<600,"누름 "+(a==null?"없음":a.x+","+a.y+" "+a.why)); int y=Reader.loneY(p,720,1280); t(y>470&&y<600,"한 장 찾기 "+y); }
   else { int y=Reader.loneY(p,720,1280); if(y>=0){ one++; w.append("\n     ").append(x.getName().replaceAll(".*blob-","")).append(" ").append(y).append(" ").append(k); } } }
  System.out.println("화면 "+n+"장, 그 밖에 한 장으로 본 화면 "+one+w); System.out.println("실패 "+bad); } }
