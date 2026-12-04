package com.minorassistant;
import java.util.*;
/** Pure Java finite cycle planner, independently testable without Android. */
final class TapPlan {
    static final class Step {
        final long due; final int mask;
        Step(long due,int mask){this.due=due;this.mask=mask;}
    }
    final List<Step> steps; final long cycle;
    TapPlan(List<Step> s,long c){steps=Collections.unmodifiableList(s);cycle=c;}
    static TapPlan create(boolean dual,int pattern,int a,int b,int ia,int ib){
        if(a<1||a>100||b<1||b>100||ia<50||ib<50||ia>10000||ib>10000)throw new IllegalArgumentException("Invalid timing");
        TreeMap<Long,Integer> events=new TreeMap<>();long end;
        if(!dual||pattern==0||pattern==1){
            for(int i=0;i<a;i++)events.merge((long)i*ia,1,(x,y)->x|y);
            long offset=dual&&pattern==1?(long)a*ia:0;
            if(dual)for(int i=0;i<b;i++)events.merge(offset+(long)i*ib,2,(x,y)->x|y);
            end=Math.max((long)a*ia,dual?offset+(long)b*ib:0);
        }else{
            long t=0;for(int i=0;i<Math.max(a,b);i++){if(i<a){events.put(t,1);t+=ia;}if(i<b){events.put(t,2);t+=ib;}}end=t;
        }
        ArrayList<Step> s=new ArrayList<>();for(Map.Entry<Long,Integer> e:events.entrySet())s.add(new Step(e.getKey(),e.getValue()));
        return new TapPlan(s,end);
    }
}
