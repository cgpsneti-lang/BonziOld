package com.bonziold.companion;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;

public final class MainActivity extends Activity {
    private LinearLayout root;
    private TextView state;
    private Button show,hide;
    private boolean pending;
    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private GradientDrawable shape(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(16));return d;}
    private Button button(String s,int color){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackground(shape(color));return b;}
    @Override public void onCreate(Bundle b){super.onCreate(b);build();}
    private void build(){
        root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(22),dp(28),dp(22),dp(22));root.setBackgroundColor(0xffe9f1e8);
        TextView title=new TextView(this);title.setText("BonziOld");title.setTextSize(30);title.setTextColor(0xff163c27);title.setTypeface(null,1);root.addView(title);
        TextView subtitle=new TextView(this);subtitle.setText("Your little desktop companion");subtitle.setTextSize(15);subtitle.setTextColor(0xff53695b);root.addView(subtitle);
        Space gap=new Space(this);root.addView(gap,new LinearLayout.LayoutParams(1,dp(28)));
        state=new TextView(this);state.setTextColor(0xff294b35);state.setTextSize(15);root.addView(state);
        show=button("Show Pet",0xff23834e);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(56));p.topMargin=dp(14);root.addView(show,p);
        hide=button("Hide Pet",0xff52685a);p=new LinearLayout.LayoutParams(-1,dp(56));p.topMargin=dp(10);root.addView(hide,p);
        show.setOnClickListener(v->showPet());hide.setOnClickListener(v->hidePet());
        setContentView(root);refresh();
    }
    private void showPet(){
        if(!Settings.canDrawOverlays(this)){
            new AlertDialog.Builder(this).setTitle("Allow floating Bonzi").setMessage("Bonzi needs permission to display over other apps.").setNegativeButton("Cancel",null).setPositiveButton("Open settings",(d,w)->{pending=true;startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));}).show();return;
        }
        startForegroundService(new Intent(this,PetService.class));new Handler().postDelayed(this::refresh,350);
    }
    private void hidePet(){stopService(new Intent(this,PetService.class));new Handler().postDelayed(this::refresh,250);}
    private void refresh(){if(state!=null){boolean active=PetService.active;state.setText(active?"Bonzi is visible on top of your apps.":"Bonzi is currently hidden.");show.setEnabled(!active);hide.setEnabled(active);}}
    @Override protected void onResume(){super.onResume();if(pending){pending=false;if(Settings.canDrawOverlays(this))showPet();}refresh();}
}
