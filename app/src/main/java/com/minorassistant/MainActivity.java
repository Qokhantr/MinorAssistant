package com.minorassistant;
import android.app.Activity;import android.os.Bundle;import android.content.Intent;import android.provider.Settings;import android.view.View;import android.widget.*;
public class MainActivity extends Activity {
 Ui u;LinearLayout root;TextView status;Button start;final android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper());
 final Runnable refresh=new Runnable(){public void run(){update();handler.postDelayed(this,600);}};
 @Override public void onCreate(Bundle b){super.onCreate(b);u=new Ui(this);getWindow().setStatusBarColor(Ui.BG);getWindow().setNavigationBarColor(Ui.BG);render();}
 void render(){ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackgroundColor(Ui.BG);root=u.col();u.pad(root,20);sc.addView(root);setContentView(sc);
  root.addView(u.text("TOUCH PRO",13,0xff91a5ff,true));u.add(root,u.text("Dokunma kontrolü",30,Ui.WHITE,true));u.add(root,u.text("Kişisel dokunma noktalarını oluştur, konumlarını kilitle ve tek dokunuşla çalıştır.",15,Ui.MUTED,false));
  LinearLayout c=u.card();status=u.text("",17,Ui.WHITE,true);c.addView(status);u.add(c,u.text("Yalnızca erişilebilirlik izni kullanılır. Root, Shizuku ve ağ bağlantısı gerekmez.",13,Ui.MUTED,false));u.add(c,u.button("Erişilebilirlik ayarları",Ui.CARD,()->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))));start=u.button("Yüzen menüyü aç",Ui.BLUE,()->{MinorService s=MinorService.instance;if(s==null){Toast.makeText(this,"Önce Touch Pro servisini aç",0).show();return;}s.show();finish();});u.add(c,start);u.add(c,u.button("Yüzen menüyü kapat",Ui.RED,()->{if(MinorService.instance!=null)MinorService.instance.hide();}));u.add(root,c);
  LinearLayout help=u.card();help.addView(u.text("İlk kullanım",19,Ui.WHITE,true));u.add(help,u.text("1  Erişilebilirlik servisini etkinleştir.\n2  Yüzen menüyü aç ve hedef uygulamaya geç.\n3  ⚙ → Nokta ekle → Konum seç.\n4  Konumları kaydet, menüyü kapat ve noktaya bas.\n5  Sürekli mod için joystick durdurma alanını ayarla.",15,Ui.WHITE,false));u.add(root,help);
  LinearLayout note=u.card();note.addView(u.text("Kontrol sende",17,Ui.WHITE,true));u.add(note,u.text("Otomasyon iptal edilirse tekrar başlamaz. Durdurma alanı ilk dokunuşu alır; oyunda hareket etmek için tekrar dokun. Basılı tutma Android'de deneysel çalışır. Z, gerçek klavye tuşu değil, seçtiğin ekran hedefine tek basıştır.",13,Ui.MUTED,false));u.add(root,note);u.add(root,u.text("v2.1 • Ayarlar yalnızca cihazda saklanır",12,Ui.MUTED,false));update();}
 void update(){if(status==null)return;boolean ok=MinorService.instance!=null;status.setText(ok?"●  Servis hazır":"○  Erişilebilirlik izni bekleniyor");status.setTextColor(ok?0xff51d6ae:0xfff5c47c);start.setEnabled(ok);start.setAlpha(ok?1f:.55f);}
 @Override protected void onResume(){super.onResume();handler.removeCallbacks(refresh);handler.post(refresh);}
 @Override protected void onPause(){handler.removeCallbacks(refresh);super.onPause();}
}
