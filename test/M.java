package kr.autofarm.card;
import java.nio.file.*; import java.util.*;
/** 지도에서 6-1 찾기 시험: 안 보이는 지도를 밀다가, 보이면 누른다. */
public class M { public static void main(String[] z) throws Exception { Scene s=new Scene(Files.readAllBytes(Paths.get("assets/scenes.bin"))); int[] no=G.img("1798163682137"),yes=G.img("1798163708414"); int bad=0;
  for(int need:new int[]{0,1,3,9,99}){ Flow f=new Flow(); int up=0,down=0; long last=-9999; boolean gap=true; String end="못 찾음"; for(long t=0;t<90000;t+=380){ s.set(up+down>=need?yes.clone():no.clone(),720,1280); Scene.Hit h=s.read(); Flow.Act a=f.step(s,h,Flow.DEFAULT.clone(),t); if(a==null){end="지도 아님";break;} if(a.drag){ if(t-last<2500)gap=false; last=t; if(a.y2<a.y)up++; else down++; } if(a.tap){end=a.why+" "+a.x+","+a.y;break;} }
    boolean ok=gap&&(need<99?end.startsWith("6-1 열기")&&up+down==need:up+down==20); if(!ok)bad++; System.out.println((ok?"ok   ":"FAIL ")+need+"번 밀면 보임 → 내리기 "+up+" 올리기 "+down+" "+end); } System.out.println("실패 "+bad); } }
