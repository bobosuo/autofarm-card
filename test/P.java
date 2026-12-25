package kr.autofarm.card;
import java.nio.file.*;
/** 물약 실험실 창: 알아보는지, 다섯 선택지가 맞는 버튼을 누르는지 */
public class P { public static void main(String[] z) throws Exception { Scene s=new Scene(Files.readAllBytes(Paths.get("assets/scenes.bin"))); int bad=0; s.set(F.img("/home/claude/shots/lab.png"),720,1280);
  Scene.Hit h=s.read(); System.out.println("창 "+h.name+" 점수 "+s.find("lab",4,4,4).score+" 거절틀 "+s.find("no",5,200,120).score); if(!h.name.equals("lab"))bad++;
  for(int c=0;c<5;c++){ Flow f=new Flow(); int[] o=Flow.DEFAULT.clone(); o[Flow.LAB]=c; Flow.Act a=null; for(int i=0;i<5;i++){ Flow.Act b=f.step(s,s.read(),o,i*400L); if(b!=null&&b.tap){a=b;break;} } int[] q=a==null?null:s.color(a.x-60,a.y); boolean ok=a!=null&&(c==4?Math.abs(q[0]-q[1])<22:s.green(a.x-60,a.y)); System.out.println(Flow.CHOICES[Flow.LAB][c]+" → "+(a==null?"없음":a.x+","+a.y)+" "+(ok?"맞음":"틀림")); if(!ok)bad++; }
  System.out.println("실패 "+bad); } }
