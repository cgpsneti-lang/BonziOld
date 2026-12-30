package com.bonziold.companion;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.hardware.camera2.CameraManager;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;

public final class ModMenuActivity extends Activity {
    private final int bg=0xff111b16, panel=0xff203329, green=0xff35c879, white=0xfff4fff7;
    private CameraManager camera;
    private String cameraId;
    private Handler handler=new Handler(Looper.getMainLooper());
    private boolean scary=false, torch=false;
    private int flashes=0;
    private Runnable flashTask;
    private LinearLayout list;
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    @Override public void onCreate(Bundle b){super.onCreate(b);camera=(CameraManager)getSystemService(CAMERA_SERVICE);try{for(String id:camera.getCameraIdList())if(camera.getCameraCharacteristics(id).get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE)){cameraId=id;break;}}catch(Exception ignored){} build();}
    private TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextColor(white);t.setTextSize(size);return t;}
    private void build(){
        ScrollView sc=new ScrollView(this);sc.setBackgroundColor(bg);list=new LinearLayout(this);list.setOrientation(1);list.setPadding(dp(18),dp(22),dp(18),dp(28));sc.addView(list);setContentView(sc);
        list.addView(text("BONZIOLD  /  MOD MENU",25));list.addView(text("Your companion control centre",14));space(18);
        section("APPS");item("TikTok","Open TikTok on this device",this::openTikTok);item("Internet search","Search the web with Bonzi",this::searchWeb);
        section("GAMES");item("Games","Carrom Board • Tic-Tac-Toe • Memory Match • Scary Game",this::games);
        section("ACTIONS");item("Make Bonzi dance","Play a dance animation",()->{PetState.act("dance",8000);toast("Bonzi is dancing!");});
        item("Flap wings","Make Bonzi flap",()->{PetState.act("wave",5000);toast("Flap flap!");});
        item("Scary game flashlight","Ask before starting; Stop switches the torch off",this::scaryIntro);
        section("VOICE");item("Test Bonzi's voice","Hear a spoken greeting",()->{final android.speech.tts.TextToSpeech[] holder=new android.speech.tts.TextToSpeech[1];holder[0]=new android.speech.tts.TextToSpeech(this,r->{if(r==android.speech.tts.TextToSpeech.SUCCESS){tSpeak(holder[0]);}});});
        item("Voice settings","Choose your phone's speech voice and engine",()->{try{startActivity(new Intent("com.android.settings.TTS_SETTINGS"));}catch(Exception e){toast("Open Android Settings → Text-to-speech output.");}});
        section("SUPPORT");item("Support BonziOld","Open the BonziOld HTML support page",()->startActivity(new Intent(this,SupportActivity.class)));
        item("Back to BonziOld","Return to the companion",()->finish());
    }
    private void tSpeak(android.speech.tts.TextToSpeech t){t.setPitch(1.0f);t.setSpeechRate(.88f);t.speak("Hello! I'm BonziOld. I'm right here with you!",android.speech.tts.TextToSpeech.QUEUE_FLUSH,null,"bonzi-test");}
    private void space(int h){View v=new View(this);list.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    private void section(String s){space(14);TextView t=text(s,13);t.setTextColor(0xff8fe3ae);list.addView(t);space(7);}
    private void item(String title,String sub,Runnable action){LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dp(15),dp(12),dp(15),dp(12));GradientDrawable d=new GradientDrawable();d.setColor(panel);d.setCornerRadius(dp(15));card.setBackground(d);TextView a=text(title,17);a.setTypeface(null,1);card.addView(a);TextView b=text(sub,12);b.setTextColor(0xffb8cbbd);card.addView(b);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(8);list.addView(card,p);card.setOnClickListener(v->action.run());}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private void openTikTok(){Intent i=getPackageManager().getLaunchIntentForPackage("com.zhiliaoapp.musically");if(i==null)i=getPackageManager().getLaunchIntentForPackage("com.ss.android.ugc.trill");if(i==null)i=new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.tiktok.com/"));try{startActivity(i);}catch(Exception e){toast("TikTok could not be opened.");}}
    private void searchWeb(){EditText q=new EditText(this);q.setSingleLine(true);q.setHint("What should Bonzi search for?");new AlertDialog.Builder(this).setTitle("Search the internet").setView(q).setNegativeButton("Cancel",null).setPositiveButton("Search",(d,w)->{String s=q.getText().toString().trim();if(!s.isEmpty())try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.google.com/search?q="+Uri.encode(s))));}catch(Exception e){toast("No browser is available.");}}).show();}
    private void games(){String[] g={"Carrom Board","Tic-Tac-Toe","Memory Match","Scary Game"};new AlertDialog.Builder(this).setTitle("BonziOld Games").setItems(g,(d,n)->{if(n==0)carrom();if(n==1)ticTacToe();if(n==2)memory();if(n==3)scaryIntro();}).show();}
    private void carrom(){new AlertDialog.Builder(this).setTitle("Carrom Board").setMessage("Mini carrom: drag the striker and release to shoot. Aim for the coins and the centre pocket.").setView(new CarromBoard(this)).setPositiveButton("Close",null).show();}
    private void ticTacToe(){final String[] cells=new String[9];Arrays.fill(cells,"");final boolean[] x={true};final AlertDialog[] dlg=new AlertDialog[1];GridLayout grid=new GridLayout(this);grid.setColumnCount(3);for(int i=0;i<9;i++){final int k=i;Button b=new Button(this);b.setText(" ");b.setTextSize(25);GridLayout.LayoutParams p=new GridLayout.LayoutParams();p.width=dp(78);p.height=dp(70);grid.addView(b,p);b.setOnClickListener(v->{if(!cells[k].isEmpty())return;cells[k]=x[0]?"X":"O";b.setText(cells[k]);if(winner(cells)){toast(cells[k]+" wins!");dlg[0].dismiss();}else if(Arrays.stream(cells).allMatch(z->!z.isEmpty())){toast("It's a draw!");dlg[0].dismiss();}else x[0]=!x[0];});}dlg[0]=new AlertDialog.Builder(this).setTitle("Tic-Tac-Toe · X starts").setView(grid).setNegativeButton("Close",null).create();dlg[0].show();}
    private boolean winner(String[] c){int[][] w={{0,1,2},{3,4,5},{6,7,8},{0,3,6},{1,4,7},{2,5,8},{0,4,8},{2,4,6}};for(int[] a:w)if(!c[a[0]].isEmpty()&&c[a[0]].equals(c[a[1]])&&c[a[1]].equals(c[a[2]]))return true;return false;}
    private void memory(){final String[] values={"🍋","🐸","⭐","🍎","🐸","🍋","⭐","🍎"};final boolean[] open=new boolean[8],done=new boolean[8];final int[] first={-1};GridLayout grid=new GridLayout(this);grid.setColumnCount(4);for(int i=0;i<8;i++){final int k=i;Button b=new Button(this);b.setText("?");GridLayout.LayoutParams p=new GridLayout.LayoutParams();p.width=dp(70);p.height=dp(65);grid.addView(b,p);b.setOnClickListener(v->{if(done[k]||open[k])return;open[k]=true;b.setText(values[k]);if(first[0]<0)first[0]=k;else{int f=first[0];if(values[f].equals(values[k])){done[f]=done[k]=true;}else{final Button fb=(Button)grid.getChildAt(f);handler.postDelayed(()->{open[f]=open[k]=false;fb.setText("?");b.setText("?");},650);}first[0]=-1;}});}new AlertDialog.Builder(this).setTitle("Memory Match").setView(grid).setPositiveButton("Close",null).show();}
    private void scaryIntro(){new AlertDialog.Builder(this).setTitle("Scary Game · Flashlight").setMessage("This game will blink your phone flashlight for a spooky effect. It will only start after you tap Allow. Tap Stop at any time to end it and turn the torch off.").setNegativeButton("Cancel",null).setPositiveButton("Allow",(d,w)->startScary()).show();}
    private void startScary(){if(cameraId==null){toast("This phone has no controllable flashlight.");return;}if(checkSelfPermission(Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.CAMERA},42);return;}scary=true;flashes=0;showStopDialog();}
    private void showStopDialog(){LinearLayout box=new LinearLayout(this);box.setPadding(dp(18),dp(12),dp(18),dp(12));box.setOrientation(1);TextView label=text("The flashlight will blink while the scary game runs.",15);box.addView(label);Button stop=new Button(this);stop.setText("STOP GAME · TORCH OFF");box.addView(stop);AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Scary Game running").setView(box).setCancelable(false).create();stop.setOnClickListener(v->{stopScary();dialog.dismiss();});dialog.setOnCancelListener(d->stopScary());dialog.show();stop.setOnClickListener(v->{stopScary();dialog.dismiss();});flashTask=new Runnable(){public void run(){if(!scary)return;setTorch((flashes++%2)==0);handler.postDelayed(this,650);}};handler.post(flashTask);}
    private void setTorch(boolean on){try{camera.setTorchMode(cameraId,on);torch=on;}catch(Exception e){toast("Flashlight unavailable.");stopScary();}}
    private void stopScary(){scary=false;if(flashTask!=null)handler.removeCallbacks(flashTask);if(torch)setTorch(false);toast("Scary game stopped. Torch is off.");}
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==42&&g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)startScary();else if(r==42)toast("Camera permission denied; scary game did not start.");}
    @Override protected void onDestroy(){stopScary();handler.removeCallbacksAndMessages(null);super.onDestroy();}
    private final class CarromBoard extends View{Paint p=new Paint(3);float sx,sy,tx,ty;boolean drag;CarromBoard(Context c){super(c);setMinimumHeight(dp(270));}protected void onDraw(Canvas c){float w=getWidth(),h=getHeight();p.setColor(0xffd5a66b);c.drawRoundRect(8,8,w-8,h-8,18,18,p);p.setColor(0xff6a3d20);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(5);c.drawRect(22,22,w-22,h-22,p);p.setStyle(Paint.Style.FILL);p.setColor(0xff29221c);for(int a=0;a<4;a++){float x=a%2==0?30:w-30,y=a<2?30:h-30;c.drawCircle(x,y,9,p);}p.setColor(0xffb22e2e);c.drawCircle(w/2,h/2,10,p);p.setColor(0xfff4dfbd);c.drawCircle(w*.43f,h*.55f,9,p);c.drawCircle(w*.57f,h*.55f,9,p);p.setColor(0xff244a9a);c.drawCircle(sx==0?w/2:sx,sy==0?h*.82f:sy,13,p);if(drag){p.setColor(0x88777777);c.drawLine(sx,sy,tx,ty,p);}}public boolean onTouchEvent(android.view.MotionEvent e){if(e.getAction()==0){sx=e.getX();sy=e.getY();drag=true;return true;}if(e.getAction()==1){tx=e.getX();ty=e.getY();sx=Math.max(35,Math.min(getWidth()-35,sx+(sx-tx)*.5f));sy=Math.max(getHeight()*.65f,Math.min(getHeight()-35,sy+(sy-ty)*.5f));drag=false;invalidate();return true;}if(e.getAction()==2){tx=e.getX();ty=e.getY();invalidate();return true;}return true;}}
}
