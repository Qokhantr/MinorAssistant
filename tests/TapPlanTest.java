package com.minorassistant;
import java.util.*;
public class TapPlanTest {
 static void check(boolean v,String m){if(!v)throw new AssertionError(m);}
 static int count(TapPlan p,int bit){int n=0;for(TapPlan.Step s:p.steps)if((s.mask&bit)!=0)n++;return n;}
 public static void main(String[] args){
  TapPlan a=TapPlan.create(false,0,15,1,70,500);check(a.steps.size()==15,"single count");check(a.steps.get(14).due==980,"single interval");check(a.cycle==1050,"single cycle");
  TapPlan b=TapPlan.create(true,0,4,2,100,200);check(b.steps.size()==4,"parallel merge");check(b.steps.get(0).mask==3&&b.steps.get(2).mask==3,"parallel strokes");check(count(b,1)==4&&count(b,2)==2,"parallel counts");check(b.cycle==400,"parallel cycle");
  TapPlan c=TapPlan.create(true,1,3,2,100,500);check(c.steps.get(3).mask==2&&c.steps.get(3).due==300,"sequential offset");check(c.cycle==1300,"sequence cycle");
  TapPlan d=TapPlan.create(true,2,3,2,70,100);int[] masks={1,2,1,2,1};long[] times={0,70,170,240,340};for(int i=0;i<5;i++){check(d.steps.get(i).mask==masks[i],"alternate mask");check(d.steps.get(i).due==times[i],"alternate timing");}check(d.cycle==410,"alternate cycle");
  int tested=0;for(int mode=0;mode<3;mode++)for(int na:new int[]{1,2,15,100})for(int nb:new int[]{1,5,100})for(int ia:new int[]{50,70,10000})for(int ib:new int[]{50,500,10000}){TapPlan p=TapPlan.create(true,mode,na,nb,ia,ib);check(count(p,1)==na&&count(p,2)==nb,"counts preserved");long prev=-1;for(TapPlan.Step s:p.steps){check(s.due>prev,"ordered");check(s.mask>=1&&s.mask<=3,"valid mask");prev=s.due;}check(p.cycle>prev,"finite cycle");tested++;}
  try{TapPlan.create(false,0,0,1,50,50);throw new AssertionError("invalid count accepted");}catch(IllegalArgumentException expected){}
  try{TapPlan.create(false,0,1,1,49,50);throw new AssertionError("invalid interval accepted");}catch(IllegalArgumentException expected){}
  System.out.println("PASS: single, parallel, sequential, alternate, validation; "+tested+" timing combinations.");
 }
}
