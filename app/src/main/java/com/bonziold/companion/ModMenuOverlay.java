package com.bonziold.companion;

import android.content.Context;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.content.Intent;
import android.view.*;
import android.widget.*;
import android.os.*;
import java.util.Arrays;

final class ModMenuOverlay {
    private final PetService service;
    private final WindowManager wm;
    private View panel;
    private WindowManager.LayoutParams params;
    private LinearLayout body;
    private final int bg=0xff14231b,card=0xff233c2d,white=0xfff4fff7;
    private int dp(float n){return Math.round(n*service.getResources().getDisplayMetrics().density);}
    ModMenuOverlay(PetService s){service=s;wm=(WindowManager)s.getSystemService(Context.WINDOW_SERVICE);}
    private GradientDrawable shape(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
    private TextView label(String s,int size){TextView t=new TextView(service);t.setText(s);t.setTextSize(size);t.setTextColor(white);return t;}
    private Button button(String s,Runnable r){Button b=new Button(service);b.setText(s);b.setAllCaps(false);b.setTextColor(white);b.setTextSize(14);b.setBackground(shape(card,12));b.setOnClickListener(v->r.run());return b;}
    void show(){
        if(panel!=null)return;
        LinearLayout root=new LinearLayout(service);root.setOrientation(1);root.setPadding(dp(14),dp(12),dp(14),dp(14));root.setBackground(shape(bg,20));
        LinearLayout head=new LinearLayout(service);head.setGravity(Gravity.CENTER_VERTICAL);
        TextView title=label("BONZI  •  MOD MENU",18);title.setTypeface(null,1);head.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        TextView close=label("✕",22);close.setPadding(dp(12),dp(4),dp(4),dp(4));head.addView(close);close.setOnClickListener(v->hide());
        root.addView(head);TextView hint=label("Floating control panel · drag header to move",11);hint.setTextColor(0xffb6d2bf);root.addView(hint);
        ScrollView scroll=new ScrollView(service);body=new LinearLayout(service);body.setOrientation(1);body.setPadding(0,dp(8),0,0);scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,dp(410)));
        panel=root;params=new WindowManager.LayoutParams(dp(320),dp(500),WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);params.gravity=Gravity.CENTER;
        title.setOnTouchListener(new View.OnTouchListener(){float sx,sy;int ox,oy;public boolean onTouch(View v,MotionEvent e){if(e.getAction()==0){sx=e.getRawX();sy=e.getRawY();ox=params.x;oy=params.y;return true;}if(e.getAction()==2){params.x=ox+(int)(e.getRawX()-sx);params.y=oy+(int)(e.getRawY()-sy);try{wm.updateViewLayout(panel,params);}catch(Exception ignored){}return true;}return true;}});
        menuPage();
        try{wm.addView(panel,params);}catch(Exception e){panel=null;}
    }
    void hide(){if(panel!=null){try{wm.removeView(panel);}catch(Exception ignored){}panel=null;}}
    private void section(String s){TextView t=label(s,12);t.setTextColor(0xff83e4a7);t.setPadding(0,dp(12),0,dp(5));body.addView(t);}
    private void add(String title,String sub,Runnable r){LinearLayout box=new LinearLayout(service);box.setOrientation(1);box.setPadding(dp(12),dp(8),dp(12),dp(8));box.setBackground(shape(card,12));TextView a=label(title,15);a.setTypeface(null,1);box.addView(a);TextView b=label(sub,11);b.setTextColor(0xffb8cbbd);box.addView(b);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(7);body.addView(box,p);box.setOnClickListener(v->r.run());}
    private void menuPage(){
        body.removeAllViews();section("GAMES");
        add("Tic-Tac-Toe","Play X and O on the board",this::ticTacToe);
        add("Carrom Board","Carrom mini-game",()->gameNotice("Carrom Board","Carrom board selected. Full striker-and-coin gameplay is still being built."));
        add("Memory Match","Find all matching pairs",this::memory);
        section("BONZI ACTIONS");
        add("Dance","Make Bonzi dance",()->PetState.act("dance",8000));
        add("Flap wings","Make Bonzi wave",()->PetState.act("wave",5000));
        add("Rest","Let Bonzi rest",()->PetState.act("rest",0));
        section("TOOLS");
        add("Internet search","Search the web",()->{try{service.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.google.com")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}catch(Exception ignored){}});
        add("Voice test","Hear Bonzi speak",()->{final android.speech.tts.TextToSpeech[] voice=new android.speech.tts.TextToSpeech[1];voice[0]=new android.speech.tts.TextToSpeech(service,x->{if(x==android.speech.tts.TextToSpeech.SUCCESS&&voice[0]!=null)voice[0].speak("Hello! I'm Bonzi. Let's play!",android.speech.tts.TextToSpeech.QUEUE_FLUSH,null,"bonzi-menu");});});
    }
    private void gameNotice(String title,String msg){body.removeAllViews();section(title);TextView t=label(msg,14);body.addView(t);body.addView(button("Back to Mod Menu",this::menuPage));}
    private void ticTacToe(){
        body.removeAllViews();section("YOU ARE X  ·  BONZI IS O");
        final String[] cells=new String[9];Arrays.fill(cells,"");final boolean[] x={true};final Button[] buttons=new Button[9];
        GridLayout grid=new GridLayout(service);grid.setColumnCount(3);
        for(int i=0;i<9;i++){final int k=i;Button b=button(" ",()->{if(!cells[k].isEmpty())return;cells[k]=x[0]?"X":"O";bSet(buttons[k],cells[k]);if(winner(cells)){section(cells[k]+" WINS!");return;}if(Arrays.stream(cells).allMatch(z->!z.isEmpty())){section("DRAW!");return;}int ai=chooseMove(cells);if(ai>=0){cells[ai]="O";bSet(buttons[ai],"O");if(winner(cells))section("BONZI WINS!");else if(Arrays.stream(cells).allMatch(z->!z.isEmpty()))section("DRAW!");}});buttons[i]=b;GridLayout.LayoutParams p=new GridLayout.LayoutParams();p.width=dp(82);p.height=dp(70);grid.addView(b,p);}
        body.addView(grid);body.addView(button("New Game",this::ticTacToe));body.addView(button("Back to Mod Menu",this::menuPage));
    }
    private int chooseMove(String[] c){int[][] lines={{0,1,2},{3,4,5},{6,7,8},{0,3,6},{1,4,7},{2,5,8},{0,4,8},{2,4,6}};for(String mark:new String[]{"O","X"})for(int[] line:lines){int count=0,empty=-1;for(int k:line){if(mark.equals(c[k]))count++;else if(c[k].isEmpty())empty=k;}if(count==2&&empty>=0)return empty;}if(c[4].isEmpty())return 4;for(int k:new int[]{0,2,6,8,1,3,5,7})if(c[k].isEmpty())return k;return -1;}
    private void bSet(Button b,String s){b.setText(s);}
    private boolean winner(String[] c){int[][] w={{0,1,2},{3,4,5},{6,7,8},{0,3,6},{1,4,7},{2,5,8},{0,4,8},{2,4,6}};for(int[] a:w)if(!c[a[0]].isEmpty()&&c[a[0]].equals(c[a[1]])&&c[a[1]].equals(c[a[2]]))return true;return false;}
    private void memory(){
        body.removeAllViews();section("MEMORY MATCH");
        final String[] vals={"🍋","🐸","⭐","🍎","🐸","🍋","⭐","🍎"};final boolean[] open=new boolean[8],done=new boolean[8];final int[] first={-1};
        GridLayout g=new GridLayout(service);g.setColumnCount(4);
        for(int i=0;i<8;i++){final int k=i;final Button[] tile=new Button[1];tile[0]=button("?",()->{if(open[k]||done[k])return;open[k]=true;tile[0].setText(vals[k]);if(first[0]<0)first[0]=k;else{int f=first[0];if(vals[f].equals(vals[k]))done[f]=done[k]=true;else new Handler().postDelayed(()->{open[f]=open[k]=false;((Button)g.getChildAt(f)).setText("?");tile[0].setText("?");},700);first[0]=-1;}});GridLayout.LayoutParams p=new GridLayout.LayoutParams();p.width=dp(68);p.height=dp(64);g.addView(tile[0],p);}
        body.addView(g);body.addView(button("Back to Mod Menu",this::menuPage));
    }
}
