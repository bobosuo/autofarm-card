package kr.autofarm.card;
/** 게임을 다시 켤 때: 꺼짐, 굳음, 정상 진행, 다른 앱 쓰는 중, 계속 실패 */
public class A { static int bad; static void t(boolean ok,String w){ if(!ok)bad++; System.out.println((ok?"ok   ":"FAIL ")+w); }
 public static void main(String[] z){ int S=1000; Guard g=new Guard(); int n=0; long p=0,gn=0;
  for(long t=0;t<4*3600*S;t+=S){ if(t%(20*S)==0)p=t; if(t%(25*S)==0)gn=t; if(g.step(t,true,"game",false,p,gn)!=0)n++; } t(n==0,"정상 진행 4시간: 다시 켬 "+n);
  g=new Guard(); long at=-1; for(long t=0;t<600*S&&at<0;t+=S){ boolean on=t<100*S; if(g.step(t,on,on?"game":"home",!on,100*S,100*S)==Guard.OPEN) at=t; } t(at>=160*S&&at<=165*S,"게임이 꺼지고 "+(at-100*S)/S+"초 뒤 엶");
  g=new Guard(); at=-1; for(long t=0;t<3600*S&&at<0;t+=S) if(g.step(t,false,"youtube",false,0,0)==Guard.OPEN) at=t; t(at==1200*S,"다른 앱을 쓰는 중이면 "+at/S+"초 뒤");
  g=new Guard(); n=0; for(long t=0;t<3600*S;t+=S) if(g.step(t,false,t/(600*S)%2==0?"youtube":"chrome",false,0,0)!=0) n++; t(n==0,"앱을 바꿔 가며 쓰면 안 엶");
  g=new Guard(); StringBuilder b=new StringBuilder(); for(long t=0;t<2*3600*S;t+=S){ int r=g.step(t,true,"game",false,0,0); if(r!=0) b.append(t/S).append(r==2?"재시작 ":r==3?"포기알림 ":"? "); } System.out.println("계속 굳어 있음: "+b); t(b.toString().startsWith("240재시작 480재시작 720재시작")&&b.indexOf("포기알림")>0&&b.toString().split("재시작").length-1<=7,"세 번 해 보고 알린 뒤 30분마다");
  g=new Guard(); int r1=0,k=0; for(long t=0;t<1200*S;t+=S){ int r=g.step(t,true,"game",false,t-t%(5*S),0); if(r==2&&r1==0) r1=(int)(t/S); } t(r1==480,"창은 바뀌는데 카드가 8분째 없으면 "+r1+"초");
  g=new Guard(); g.step(0,true,"game",false,0,0); for(long t=0;t<=240*S;t+=S) k=Math.max(k,g.step(t,true,"game",false,0,0)); t(g.tries==1,"한 번 켬"); g.step(400*S,true,"game",false,400*S,400*S); t(g.tries==0,"풀리면 처음부터 셈");
  t(Flow.NAMES.length==Flow.DEFAULT.length&&Flow.CHOICES.length==Flow.DEFAULT.length&&Flow.CHOICES[Flow.REOPEN].length==2,"설정 표 길이 "+Flow.NAMES.length+"/"+Flow.CHOICES.length+"/"+Flow.DEFAULT.length);
  System.out.println("실패 "+bad); } }
