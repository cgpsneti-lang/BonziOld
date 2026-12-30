package com.bonziold.companion;

import android.app.*;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.*;
import android.provider.Settings;
import android.view.*;

public final class PetService extends Service {
    public static final String STOP="com.bonziold.companion.STOP";
    public static volatile boolean active=false;
    private WindowManager manager;
    private WindowManager.LayoutParams params;
    private BonziView pet;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private float direction=1;
    private boolean dragging=false;
    private long resumeAt=0;
    private float downX,downY;
    private int initialX,initialY;
    private boolean moved;
    private final Runnable roam=new Runnable(){
        @Override public void run(){
            if(pet==null) return;
            if (!dragging && SystemClock.uptimeMillis()>=resumeAt && !PetState.mode().equals("rest") && !PetState.speaking) {
                if (!PetState.mode().equals("wave") && !PetState.mode().equals("dance")) {
                    params.x += (int)(direction*dp(1.4f));
                    if(params.x<=0 || params.x>=maxX()){ direction=-direction; params.x=Math.max(0,Math.min(params.x,maxX())); }
                }
                params.y=Math.max(0,Math.min(params.y,maxY()));
                update();
            }
            handler.postDelayed(this,48);
        }
    };
    private int dp(float value){return Math.round(value*getResources().getDisplayMetrics().density);}
    private int maxX(){android.graphics.Point p=new android.graphics.Point();manager.getDefaultDisplay().getRealSize(p);return Math.max(0,p.x-params.width);}
    private int maxY(){android.graphics.Point p=new android.graphics.Point();manager.getDefaultDisplay().getRealSize(p);return Math.max(0,p.y-params.height);}
    private void update(){try{manager.updateViewLayout(pet,params);}catch(RuntimeException e){stopSelf();}}
    @Override public void onCreate(){
        super.onCreate();
        manager=(WindowManager)getSystemService(WINDOW_SERVICE);
        NotificationManager nm=getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("bonziold","BonziOld companion",NotificationManager.IMPORTANCE_LOW));
        Intent open=new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent control=PendingIntent.getActivity(this,10,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        PendingIntent stop=PendingIntent.getService(this,11,new Intent(this,PetService.class).setAction(STOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification n=new Notification.Builder(this,"bonziold")
            .setSmallIcon(android.R.drawable.ic_menu_myplaces)
            .setContentTitle("BonziOld is with you")
            .setContentText("Tap to open controls or hide your companion.")
            .setContentIntent(control)
            .addAction(new Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel,"Hide",stop).build())
            .setOngoing(true).build();
        startForeground(10,n);
    }
    @Override public int onStartCommand(Intent intent,int flags,int id){
        if(intent!=null && STOP.equals(intent.getAction())){stopSelf();return START_NOT_STICKY;}
        if(!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}
        if(pet!=null) return START_NOT_STICKY;
        pet=new BonziView(this);
        params=new WindowManager.LayoutParams(dp(160),dp(174),WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        params.gravity=Gravity.TOP|Gravity.LEFT;
        params.x=dp(12);params.y=Math.min(dp(180),maxY());
        pet.setOnTouchListener((v,event)->{
            switch(event.getActionMasked()){
                case MotionEvent.ACTION_DOWN:
                    dragging=true;moved=false;downX=event.getRawX();downY=event.getRawY();initialX=params.x;initialY=params.y;return true;
                case MotionEvent.ACTION_MOVE:
                    float dx=event.getRawX()-downX,dy=event.getRawY()-downY;
                    if(Math.abs(dx)>dp(6)||Math.abs(dy)>dp(6))moved=true;
                    if(moved){params.x=Math.max(0,Math.min(maxX(),initialX+(int)dx));params.y=Math.max(0,Math.min(maxY(),initialY+(int)dy));update();}
                    return true;
                case MotionEvent.ACTION_UP:
                    dragging=false;resumeAt=SystemClock.uptimeMillis()+3000;
                    if(!moved){v.performClick();try{startActivity(new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP));}catch(RuntimeException ignored){}}
                    return true;
                case MotionEvent.ACTION_CANCEL:dragging=false;return true;
                default:return true;
            }
        });
        try{manager.addView(pet,params);active=true;handler.post(roam);}catch(RuntimeException e){pet=null;stopSelf();}
        return START_NOT_STICKY;
    }
    @Override public void onDestroy(){
        handler.removeCallbacksAndMessages(null);
        if(pet!=null){pet.animate(false);try{manager.removeView(pet);}catch(RuntimeException ignored){}pet=null;}
        active=false;stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent){return null;}
}
