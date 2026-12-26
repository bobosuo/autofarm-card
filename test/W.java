package kr.autofarm.card; import java.nio.file.*; import java.util.*;
/** 던전에서 만나는 창 일곱 가지: 사진 24장을 모두 제목으로 알아보는지, 선택지마다 맞는 버튼을 누르는지 */
public class W {
  static final String[][] P={{"mutate","532560-00wjrd","659343-4qj8ii","659343-ww5dln"},{"box","532561-ugjrdu","532561-d9cnb4","532562-8xnzzc","659341-kpypg2","659341-cttb4c","659341-1hxlbm","659342-b4tf92","659342-428oeh","659342-g6527z","659342-9r5ef5","659342-q3utug","659343-74qzd3","659343-phasx9"},{"dash","532561-l4zs6y","659343-i147og"},{"blood","532561-fubkcf"},{"fate","532561-qbijv3","659343-5o1yyj"},{"pact","532562-cm9zl1","659342-avpur6"},{"ash","659342-u5ztgq"}};
  static final Map<String,Integer> K=new HashMap<>(); static { K.put("fate",Flow.FATE); K.put("pact",Flow.PACT); K.put("dash",Flow.DASH); K.put("blood",Flow.BLOOD); K.put("ash",Flow.ASH); K.put("mutate",Flow.MUTATE); K.put("box",Flow.BOX); }
  public static void main(String[] z) throws Exception { Scene s=new Scene(Files.readAllBytes(Paths.get("assets/scenes.bin"))); String m="/home/claude/shots/m/"; int bad=0,seen=0; int dt=Integer.getInteger("dt",380);
    for(String[] w:P) for(int j=1;j<w.length;j++){ String f=null; for(String x:new java.io.File(m).list()) if(x.contains(w[j])) f=m+x; s.set(F.img(f),720,1280); long t0=System.nanoTime(); Scene.Hit h=s.read(); double ms=(System.nanoTime()-t0)/1e6; seen++;
      float second=0; String sn=""; for(String n:Scene.EVENT) if(!n.equals(w[0])){ float v=s.find(n,2,n.equals("box")?56:24,n.equals("box")?36:24).score; if(v>second){second=v;sn=n;} }
      if(!h.name.equals(w[0])){ bad++; System.out.println("FAIL "+w[0]+" "+w[j]+" → "+h.name+" "+h.score); continue; }
      StringBuilder b=new StringBuilder(); int k=K.get(w[0]);
      for(int c=0;c<Flow.CHOICES[k].length;c++){ Flow fl=new Flow(); int[] o=Flow.DEFAULT.clone(); o[k]=c; Flow.Act a=null; for(int i=0;i<30;i++){ Flow.Act q=fl.step(s,s.read(),o,i*(long)dt); if(q!=null&&q.tap){a=q;break;} }
        boolean off=w[j].contains("4qj8ii"), no=a!=null&&(a.why.contains("거절")||a.why.contains("닫기")), wantNo=Flow.CHOICES[k][c].contains("거절")||w[0].equals("box")||off; // 사진 속 HP 포션은 가득 차 버튼이 꺼져 있다
        boolean ok=a!=null&&no==wantNo; if(ok){ int[] q=s.color(a.x-(no?70:38),a.y); ok=no?q[0]>60&&q[0]<140&&Math.abs(q[0]-q[1])<30:w[0].equals("blood")?q[0]>120&&q[1]<80:s.green(a.x-38,a.y); // 버튼 위아래 가장자리도 같은 색이어야 가운데다
          int[] u=s.color(a.x-(no?70:38),a.y-12),d=s.color(a.x-(no?70:38),a.y+12); if(Math.abs(u[1]-q[1])>25||Math.abs(d[1]-q[1])>25) ok=false; }
        // 눌러도 창이 그대로면 결국 거절로 빠져나온다
        boolean out=false; for(int i=0;i<200&&!out;i++){ Flow.Act q=fl.step(s,s.read(),o,20000+i*(long)dt); if(q!=null&&q.tap&&(q.why.contains("거절")||q.why.contains("닫기"))) out=true; } if(!out) ok=false;
        if(!ok) bad++; b.append(" [").append(c).append("] ").append(a==null?"없음":a.x+","+a.y).append(ok?"":" 틀림"); }
      System.out.printf("ok   %s %s %.3f 제목 %d · 다음 %s %.2f · %.1fms ·%s%n",w[0],w[j],h.score,h.y,sn,second,ms,b); }
    System.out.println("창 사진 "+seen+"장"); System.out.println("실패 "+bad); } }
