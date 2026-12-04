package com.minorassistant;
import android.content.Context;import android.graphics.Color;import android.graphics.Typeface;import android.graphics.drawable.GradientDrawable;import android.view.*;import android.widget.*;
final class Ui {
 static final int BG=0xff0c1220,CARD=0xff182235,LINE=0xff34435c,WHITE=0xfff1f5ff,MUTED=0xffa4b2ca,BLUE=0xff5369ed,GREEN=0xff12846d,RED=0xffb83b57;
 final Context c;Ui(Context c){this.c=c;}int dp(float n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
 GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 GradientDrawable border(int color,int radius,int stroke){GradientDrawable d=shape(color,radius);d.setStroke(dp(1),stroke);return d;}
 LinearLayout col(){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.VERTICAL);return l;}
 LinearLayout row(){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 void pad(View v,int d){v.setPadding(dp(d),dp(d),dp(d),dp(d));}
 TextView text(String s,int sp,int color,boolean bold){TextView t=new TextView(c);t.setText(s);t.setTextSize(sp);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
 void label(LinearLayout p,String s){TextView t=text(s,12,MUTED,true);t.setPadding(0,dp(10),0,dp(4));p.addView(t);}
 Button button(String s,int color,Runnable r){Button b=new Button(c);b.setAllCaps(false);b.setText(s);b.setTextSize(13);b.setTextColor(WHITE);b.setBackground(shape(color,12));b.setMinHeight(0);b.setMinimumHeight(0);b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(dp(10),dp(10),dp(10),dp(10));b.setOnClickListener(v->r.run());return b;}
 void add(LinearLayout p,View v){LinearLayout.LayoutParams a=new LinearLayout.LayoutParams(-1,-2);a.topMargin=dp(8);p.addView(v,a);}
 void half(LinearLayout r,View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(3),0,dp(3),0);r.addView(v,p);}
 LinearLayout card(){LinearLayout p=col();pad(p,14);p.setBackground(border(CARD,16,LINE));return p;}
 EditText edit(String s,boolean number){EditText e=new EditText(c);e.setSingleLine(true);e.setText(s);e.setTextColor(WHITE);e.setHintTextColor(MUTED);e.setTextSize(15);e.setBackground(shape(0xff101a2b,9));pad(e,10);if(number)e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);return e;}
 Spinner spinner(String[] items,int selected){Spinner s=new Spinner(c);ArrayAdapter<String> a=new ArrayAdapter<>(c,android.R.layout.simple_spinner_item,items);a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);s.setAdapter(a);s.setSelection(Math.max(0,Math.min(selected,items.length-1)));return s;}
}
