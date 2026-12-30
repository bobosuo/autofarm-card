package kr.autofarm.card; import java.util.*;
/** 카드 학습: 진짜 차이는 찾고, 차이가 없으면 지어내지 않고, 나쁘면 끄는지. 만든 자료로 확인한다. */
public class Z { static int bad; static void t(boolean ok,String w){ if(!ok)bad++; System.out.println((ok?"ok   ":"FAIL ")+w); }
 static double[] eff=new double[227];
 static List<Tally.Run> make(int n,double sd,long seed,double learnBad){ Random r=new Random(seed); List<Tally.Run> l=new ArrayList<>(); double[] w=new double[227]; for(int c=1;c<227;c++) w[c]=.02+.3*Math.pow(r.nextDouble(),2);
  for(int i=0;i<n;i++){ Tally.Run x=new Tally.Run(); x.at=1000L*i; x.stage=34; x.deep=10; StringBuilder b=new StringBuilder(); double e=0; int k=0; for(int c=1;c<227;c++) if(r.nextDouble()<w[c]){ b.append(b.length()>0?";":"").append(c); e+=eff[c]; k++; }
   x.learn=r.nextInt(4)==0?0:1; if(x.learn==1) e-=learnBad; double base=i<n/2?290:320; // 도중에 전체가 느려진다
   x.wall=(int)Math.max(120,base*(1+k*.002)/Math.max(.4,1+e+sd*r.nextGaussian())); if(r.nextInt(25)==0) x.wall+=95; x.exp=250000+i*40; x.picks=k; x.cards=b.toString(); l.add(x); } return l; }
 public static void main(String[] z){
  int f=0; for(int s=0;s<20;s++){ Learn a=Learn.from(make(800,.12,s,0)); f+=a.active; if(a.worse) t(false,"차이 없는데 껐음 "+s); } t(f/20.<25,"차이가 없는 자료 스무 벌: 점수가 붙은 카드 평균 "+f/20.+"장 (약 "+226+"장 중)");
  int[] good={10,50,90,130,170}, badc={20,60,100}; for(int c:good) eff[c]=.07; for(int c:badc) eff[c]=-.07; int hit=0,wrong=0,all=0; double err=0;
  for(int s=0;s<20;s++){ Learn a=Learn.from(make(800,.12,100+s,0)); for(int c:good){ if(a.seen[c]<60) continue; all++; if(a.bonus[c]>0)hit++; if(a.bonus[c]<0)wrong++; } for(int c:badc){ if(a.seen[c]<60) continue; all++; if(a.bonus[c]<0)hit++; if(a.bonus[c]>0)wrong++; } }
  t(hit>all*.7&&wrong==0,"7% 차이 나는 카드 "+all+"번 중 "+hit+"번 찾음, 거꾸로 "+wrong); Arrays.fill(eff,0);
  int off=0; for(int s=0;s<20;s++) if(Learn.from(make(800,.12,200+s,.06)).worse) off++; t(off>=17,"점수를 쓴 판이 6% 나쁘면 끔 "+off+"/20");
  t(Learn.from(make(100,.12,1,0)).active==0,"판이 적으면 안 씀"); t(Learn.from(new ArrayList<>()).active==0,"기록 없음");
  List<Tally.Run> l=make(3,.1,5,0); String s=""; for(Tally.Run r:l) s+=r.line()+"\n"; List<Tally.Run> q=Tally.parse(s+"1,34,10,300,290,1,2,3,4;5\n"); t(q.size()==4&&q.get(0).learn==l.get(0).learn&&q.get(0).cards.equals(l.get(0).cards)&&q.get(3).learn==-1,"기록 저장과 옛 기록 읽기");
  long t0=System.nanoTime(); Learn.from(make(2000,.12,9,0)); System.out.println("2000판 계산 "+(System.nanoTime()-t0)/1000000+"ms");
  System.out.println("실패 "+bad); } }
