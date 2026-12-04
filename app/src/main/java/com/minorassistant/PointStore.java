package com.minorassistant;
import android.content.*;
import org.json.*;
import java.util.*;

final class PointStore {
 static final class Group {
  int id, type=1, countA=15, countB=1, intervalA=70, intervalB=500, mode=0, size=48, opacity=75;
  float ax=.72f, ay=.65f, bx=.85f, by=.75f, zx=-1, zy=-1;
  String label(){return type==3?"Z":String.valueOf(id);}
  JSONObject json() throws JSONException {return new JSONObject().put("id",id).put("type",type).put("a",countA).put("b",countB).put("ia",intervalA).put("ib",intervalB).put("mode",mode).put("size",size).put("opacity",opacity).put("ax",ax).put("ay",ay).put("bx",bx).put("by",by).put("zx",zx).put("zy",zy);}
  static Group read(JSONObject j){Group g=new Group();g.id=j.optInt("id");g.type=j.optInt("type",1);g.countA=j.optInt("a",15);g.countB=j.optInt("b",1);g.intervalA=j.optInt("ia",70);g.intervalB=j.optInt("ib",500);g.mode=j.optInt("mode");g.size=j.optInt("size",48);g.opacity=j.optInt("opacity",75);g.ax=(float)j.optDouble("ax",.72);g.ay=(float)j.optDouble("ay",.65);g.bx=(float)j.optDouble("bx",.85);g.by=(float)j.optDouble("by",.75);g.zx=(float)j.optDouble("zx",-1);g.zy=(float)j.optDouble("zy",-1);return g;}
 }
 static android.content.SharedPreferences prefs(Context c){return c.getSharedPreferences("points_v2",0);}
 static ArrayList<Group> load(Context c){ArrayList<Group> a=new ArrayList<>();try{JSONArray j=new JSONArray(prefs(c).getString("groups","[]"));for(int i=0;i<j.length();i++)a.add(Group.read(j.getJSONObject(i)));}catch(JSONException ignored){}return a;}
 static void save(Context c,List<Group> groups){JSONArray j=new JSONArray();try{for(Group g:groups)j.put(g.json());prefs(c).edit().putString("groups",j.toString()).apply();}catch(JSONException e){throw new IllegalStateException(e);}}
 static Group add(Context c,int type){ArrayList<Group> a=load(c);int max=0;for(Group g:a){if(type==3&&g.type==3)return g;max=Math.max(max,g.id);}Group g=new Group();g.id=max+1;g.type=type;g.ax=.25f+.14f*(a.size()%5);g.ay=.35f+.12f*((a.size()/5)%4);g.bx=Math.min(.95f,g.ax+.16f);g.by=Math.min(.95f,g.ay+.12f);if(type==3){g.countA=1;g.ax=.12f;g.ay=.7f;}a.add(g);save(c,a);return g;}
}
