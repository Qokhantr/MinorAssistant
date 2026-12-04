package com.minorassistant;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.*;
import java.util.*;

/** Local-only configuration. All coordinates are normalized to the current display. */
final class PointStore {
    static final int SINGLE=1, DOUBLE=2, Z=3, COUNT=0, LOOP=1, HOLD=2;
    static final int PARALLEL=0, SEQUENCE=1, ALTERNATE=2;
    static final class Group {
        int id, type=SINGLE, countA=15, countB=1, intervalA=100, intervalB=500;
        int pattern=PARALLEL, run=COUNT, size=48, opacity=75, color=0xff537af5;
        String name="";
        float ax=-1, ay=-1, bx=-1, by=-1, zx=-1, zy=-1;
        String label(){return type==Z?"Z":String.valueOf(id);}
        String title(){return name.trim().isEmpty()? (type==Z?"Z tuşu":"Nokta "+id):name;}
        boolean ready(){return ax>=0&&ay>=0&&(type!=DOUBLE||(bx>=0&&by>=0))&&(type!=Z||(zx>=0&&zy>=0));}
        JSONObject json() throws JSONException {
            return new JSONObject().put("id",id).put("type",type).put("name",name).put("countA",countA).put("countB",countB).put("intervalA",intervalA).put("intervalB",intervalB).put("pattern",pattern).put("run",run).put("size",size).put("opacity",opacity).put("color",color).put("ax",ax).put("ay",ay).put("bx",bx).put("by",by).put("zx",zx).put("zy",zy);
        }
        static Group read(JSONObject j){Group g=new Group();g.id=j.optInt("id",1);g.type=clamp(j.optInt("type",1),1,3);g.name=j.optString("name","");g.countA=clamp(j.optInt("countA",15),1,100);g.countB=clamp(j.optInt("countB",1),1,100);g.intervalA=clamp(j.optInt("intervalA",100),50,10000);g.intervalB=clamp(j.optInt("intervalB",500),50,10000);g.pattern=clamp(j.optInt("pattern",0),0,2);g.run=clamp(j.optInt("run",0),0,2);g.size=clamp(j.optInt("size",48),28,84);g.opacity=clamp(j.optInt("opacity",75),20,100);g.color=j.optInt("color",g.type==Z?0xffa855f7:g.type==DOUBLE?0xff16a38b:0xff537af5);g.ax=coord(j,"ax");g.ay=coord(j,"ay");g.bx=coord(j,"bx");g.by=coord(j,"by");g.zx=coord(j,"zx");g.zy=coord(j,"zy");if(g.type==Z){g.countA=1;g.run=COUNT;}return g;}
    }
    static int clamp(int n,int lo,int hi){return Math.max(lo,Math.min(hi,n));}
    static float coord(JSONObject j,String k){double d=j.optDouble(k,-1);return d>=0&&d<=1?(float)d:-1;}
    static final class Profile {
        String name="Varsayılan"; int orientation=0, stopSize=112; float stopX=-1,stopY=-1;
        final ArrayList<Group> groups=new ArrayList<>();
        Group add(int type){int max=0;for(Group g:groups){if(type==Z&&g.type==Z)return g;max=Math.max(max,g.id);}Group g=new Group();g.id=max+1;g.type=type;if(type==DOUBLE)g.color=0xff16a38b;if(type==Z){g.color=0xffa855f7;g.name="Z";g.countA=1;}groups.add(g);return g;}
        JSONObject json() throws JSONException {JSONArray a=new JSONArray();for(Group g:groups)a.put(g.json());return new JSONObject().put("name",name).put("orientation",orientation).put("stopX",stopX).put("stopY",stopY).put("stopSize",stopSize).put("groups",a);}
        static Profile read(JSONObject j) throws JSONException {Profile p=new Profile();p.name=j.optString("name","Profil");p.orientation=j.optInt("orientation",0);p.stopX=coord(j,"stopX");p.stopY=coord(j,"stopY");p.stopSize=clamp(j.optInt("stopSize",112),64,220);JSONArray a=j.optJSONArray("groups");boolean z=false;if(a!=null)for(int i=0;i<a.length();i++){Group g=Group.read(a.getJSONObject(i));if(g.type==Z){if(z)continue;z=true;}p.groups.add(g);}return p;}
    }
    final ArrayList<Profile> profiles=new ArrayList<>(); int selected=0;
    Profile current(){return profiles.get(selected);}
    static SharedPreferences prefs(Context c){return c.getSharedPreferences("touch_pro_21",0);}
    static PointStore load(Context c){PointStore s=new PointStore();try{JSONArray a=new JSONArray(prefs(c).getString("profiles","[]"));for(int i=0;i<a.length();i++)s.profiles.add(Profile.read(a.getJSONObject(i)));}catch(JSONException e){android.util.Log.e("TouchPro","Profil okunamadı",e);}if(s.profiles.isEmpty())s.profiles.add(new Profile());s.selected=clamp(prefs(c).getInt("selected",0),0,s.profiles.size()-1);return s;}
    void save(Context c){try{JSONArray a=new JSONArray();for(Profile p:profiles)a.put(p.json());prefs(c).edit().putString("profiles",a.toString()).putInt("selected",selected).apply();}catch(JSONException e){android.util.Log.e("TouchPro","Profil kaydedilemedi",e);}}
}
