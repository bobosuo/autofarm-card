package kr.autofarm.card; import java.nio.file.*;
/** 심층 버튼은 켜졌을 때만 누르는지, 펼쳐진 전투 기록을 알아보고 닫는지, 다른 화면을 전투 기록으로 착각하지 않는지 */
public class J { static int bad; static void t(boolean ok,String w){ if(!ok)bad++; System.out.println((ok?"ok   ":"FAIL ")+w); }
 static Flow.Act run(Scene s,int[] p,Flow f,long from,long len,long[] when){ s.set(p,720,1280); for(long i=from;i<from+len;i+=170){ Flow.Act a=f.step(s,s.read(),Flow.DEFAULT.clone(),i); if(a!=null&&a.tap){ when[0]=i; return a; } } return null; }
 static int[] img(String k) throws Exception { for(java.io.File x:new java.io.File("/home/claude/shots/m/").listFiles()) if(x.getName().contains(k)) return F.img(x.getPath()); throw new Exception(k); }
 public static void main(String[] z) throws Exception { Scene s=new Scene(Files.readAllBytes(Paths.get("assets/scenes.bin"))); s.stages=new Stages(Files.readAllBytes(Paths.get("assets/map.bin"))); int n=0; long[] w={0};
  for(String d:new String[]{"/home/claude/shots/m/","/home/claude/shots/autofarm_card_1224_183501/"}) for(java.io.File x:new java.io.File(d).listFiles()) if(x.getName().endsWith(".jpg")){ int[] p; try{p=F.img(x.getPath());}catch(Exception e){continue;} if(p==null||p.length!=720*1280)continue; s.set(p,720,1280); n++; boolean want=x.getName().contains("0h4pnv")||x.getName().contains("0dyqnw"); if(s.read().name.equals("log")!=want) t(false,x.getName()+" "+s.read().name); }
  t(n>100,"화면 "+n+"장에서 전투 기록 구별");
  for(String k:new String[]{"0h4pnv","0dyqnw"}){ Flow.Act a=run(s,img(k),new Flow(),5000,3000,w); t(a!=null&&a.x==682&&a.y==105,"전투 기록 "+k+" → "+(a==null?"없음":a.x+","+a.y+" "+a.why)); }
  for(String[] k:new String[][]{{"4r1a3y","228,870"},{"cnxh6v","228,870"},{"m3d3i1","226,870"},{"7od4bh","226,870"},{"bonla7","233,691"}}){ Flow.Act a=run(s,img(k[0]),new Flow(),5000,3000,w); t(a!=null&&(a.x+","+a.y).equals(k[1])&&w[0]<5600,"켜진 버튼 "+k[0]+" → "+(a==null?"없음":a.why+" "+(w[0]-5000)+"ms")); }
  for(String k:new String[]{"4pveeg","nau6rc","ahb18j"}){ Flow f=new Flow(); Flow.Act a=run(s,img(k),f,5000,3400,w); t(a==null,"꺼진 버튼 "+k+" → 안 누름"); a=run(s,img(k),f,8500,3000,w); t(a!=null,"4초 넘게 꺼져 있으면 → "+(a==null?"없음":a.why+" "+(w[0]-5000)+"ms")); }
  { Flow f=new Flow(); Flow.Act a=run(s,img("nau6rc"),f,5000,700,w); t(a==null,"창이 뜨는 중"); a=run(s,img("7od4bh"),f,5850,2000,w); t(a!=null&&w[0]<6100,"켜지자마자 누름 "+(w[0]-5850)+"ms"); a=run(s,img("nau6rc"),f,w[0]+170,3000,w); t(a==null,"사라지는 창은 다시 안 누름"); }
  System.out.println("실패 "+bad); } }
