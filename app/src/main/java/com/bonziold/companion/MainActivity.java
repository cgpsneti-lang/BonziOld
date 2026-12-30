package com.bonziold.companion;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.speech.*;
import android.speech.tts.*;
import android.view.*;
import android.widget.*;
import java.util.ArrayList;
import java.util.Locale;

public final class MainActivity extends Activity {
    private static final int BG=0xffe8f0e4, INK=0xff172e24, MUTED=0xff52675b, GREEN=0xff216342, WHITE=0xfffafcf7;
    private static final int MIC_REQUEST=70;
    private LinearLayout root, conversation;
    private TextView status, overlayStatus, volumeValue, brightnessValue;
    private Button mic, show, hide;
    private SeekBar volumeBar, brightnessBar;
    private EditText input;
    private TextToSpeech tts;
    private SpeechRecognizer recognizer;
    private boolean voiceReady=false, ttsInitialized=false, listening=false, pendingShow=false, preferDevice=true;
    private String pendingSpeech=null;
    private volatile String currentUtterance="";
    private int utteranceNumber;
    private final Brain brain=new Brain();
    private final Handler handler=new Handler(Looper.getMainLooper());

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        buildScreen();
        tts=new TextToSpeech(this,result->{
            ttsInitialized=true;
            if(result==TextToSpeech.SUCCESS && tts!=null){
                int supported=tts.setLanguage(Locale.getDefault());
                if(supported==TextToSpeech.LANG_MISSING_DATA || supported==TextToSpeech.LANG_NOT_SUPPORTED) supported=tts.setLanguage(Locale.US);
                voiceReady=supported!=TextToSpeech.LANG_MISSING_DATA && supported!=TextToSpeech.LANG_NOT_SUPPORTED;
                tts.setPitch(1.18f);tts.setSpeechRate(.94f);
                tts.setOnUtteranceProgressListener(new UtteranceProgressListener(){
                    @Override public void onStart(String id){if(id.equals(currentUtterance))PetState.speaking=true;}
                    @Override public void onDone(String id){if(id.equals(currentUtterance))PetState.speaking=false;}
                    @Override public void onError(String id){if(id.equals(currentUtterance))PetState.speaking=false;}
                });
                if(voiceReady && pendingSpeech!=null){String p=pendingSpeech;pendingSpeech=null;speak(p);}
            }
            if(!voiceReady) status.setText("Speech voice unavailable. You can still read replies and use controls.");
        });
        addMessage("BonziOld","Hello! Tap Talk to Bonzi, or type a message.");
    }
    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private GradientDrawable rounded(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private TextView label(String content,float size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(content);t.setTextSize(size);t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;
    }
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private void gap(LinearLayout into,int size){View v=new View(this);into.addView(v,new LinearLayout.LayoutParams(1,dp(size)));}
    private void title(LinearLayout into,String text){into.addView(label(text,19,INK,true));gap(into,9);}
    private LinearLayout card(){LinearLayout c=vertical();c.setBackground(rounded(WHITE,21));c.setPadding(dp(16),dp(16),dp(16),dp(16));root.addView(c,new LinearLayout.LayoutParams(-1,-2));return c;}
    private Button button(String text,boolean primary,Runnable run){
        Button b=new Button(this);b.setAllCaps(false);b.setText(text);b.setTextSize(14);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        b.setTextColor(primary?Color.WHITE:GREEN);b.setBackgroundTintList(null);b.setBackground(rounded(primary?GREEN:0xffe3eee3,12));
        b.setMinHeight(dp(48));b.setPadding(dp(7),dp(8),dp(7),dp(8));b.setOnClickListener(v->run.run());return b;
    }
    private void equal(LinearLayout row,View view,boolean first){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(48),1);if(!first)p.leftMargin=dp(8);row.addView(view,p);}
    private void buildScreen(){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);
        root=vertical();root.setPadding(dp(18),dp(20),dp(18),dp(30));scroll.addView(root);
        setContentView(scroll);
        root.addView(label("BonziOld",32,INK,true));
        root.addView(label("Your little Android companion",15,MUTED,false));gap(root,16);
        LinearLayout hero=card();
        BonziView preview=new BonziView(this);hero.addView(preview,new LinearLayout.LayoutParams(-1,dp(175)));preview.setOnClickListener(v->PetState.act("wave",4500));
        overlayStatus=label("Floating pet is hidden",14,MUTED,true);overlayStatus.setGravity(Gravity.CENTER);
        hero.addView(overlayStatus);gap(hero,12);
        LinearLayout floats=row();show=button("Show floating pet",true,this::showPet);hide=button("Hide",false,this::hidePet);equal(floats,show,true);equal(floats,hide,false);hero.addView(floats);
        gap(hero,9);hero.addView(label("Tap or drag Bonzi when he floats over your other apps.",13,MUTED,false));
        gap(root,12);
        LinearLayout chat=card();title(chat,"Talk with Bonzi");
        status=label("Tap to speak, or type below.",13,MUTED,false);chat.addView(status);gap(chat,10);
        mic=button("Talk to Bonzi",true,this::toggleListen);chat.addView(mic,new LinearLayout.LayoutParams(-1,dp(52)));gap(chat,10);
        conversation=vertical();chat.addView(conversation);gap(chat,10);
        LinearLayout send=row();
        input=new EditText(this);input.setSingleLine(true);input.setTextColor(INK);input.setHint("Message Bonzi");input.setHintTextColor(MUTED);input.setTextSize(14);input.setPadding(dp(10),dp(9),dp(10),dp(9));input.setBackground(rounded(0xffeef3ed,12));
        send.addView(input,new LinearLayout.LayoutParams(0,dp(50),1));
        Button sendButton=button("Send",false,this::sendTyped);LinearLayout.LayoutParams sb=new LinearLayout.LayoutParams(dp(74),dp(50));sb.leftMargin=dp(8);send.addView(sendButton,sb);chat.addView(send);
        input.setOnEditorActionListener((v,action,event)->{sendTyped();return true;});
        gap(chat,8);chat.addView(label("Replies use a built-in conversation engine. Speech recognition uses your phone's speech service; availability and offline support vary.",12,MUTED,false));
        gap(root,12);
        LinearLayout moves=card();title(moves,"Movement");
        LinearLayout dance=row();equal(dance,button("Flap wings",false,()->PetState.act("wave",5000)),true);
        equal(dance,button("Dance",false,()->PetState.act("dance",8000)),false);moves.addView(dance);gap(moves,8);
        LinearLayout rest=row();equal(rest,button("Rest",false,()->PetState.act("rest",0)),true);
        equal(rest,button("Walk",false,()->PetState.act("walk",0)),false);moves.addView(rest);
        gap(root,12);
        LinearLayout device=card();title(device,"Phone controls");
        volumeValue=label("Media volume",15,INK,true);device.addView(volumeValue);
        volumeBar=new SeekBar(this);volumeBar.setMax(100);volumeBar.setContentDescription("Media volume percentage");device.addView(volumeBar);
        volumeBar.setOnSeekBarChangeListener(new Slider(){@Override public void onProgressChanged(SeekBar s,int value,boolean user){if(user)setVolume(value);}});
        LinearLayout vs=row();equal(vs,button("Volume −",false,()->adjustVolume(-1)),true);equal(vs,button("Volume +",false,()->adjustVolume(1)),false);device.addView(vs);
        gap(device,16);brightnessValue=label("Screen brightness",15,INK,true);device.addView(brightnessValue);
        brightnessBar=new SeekBar(this);brightnessBar.setMax(100);brightnessBar.setContentDescription("Screen brightness percentage");device.addView(brightnessBar);
        brightnessBar.setOnSeekBarChangeListener(new Slider(){@Override public void onProgressChanged(SeekBar s,int value,boolean user){if(user&&Settings.System.canWrite(MainActivity.this)){setBrightness(value);}} @Override public void onStopTrackingTouch(SeekBar s){if(!Settings.System.canWrite(MainActivity.this))requestBrightness();}});
        device.addView(button("Allow brightness control",false,this::requestBrightness),new LinearLayout.LayoutParams(-1,dp(48)));
        gap(device,7);device.addView(label("Brightness changes switch your device to manual brightness.",12,MUTED,false));
        gap(device,14);device.addView(button("Open restart menu",false,this::confirmPower),new LinearLayout.LayoutParams(-1,dp(48)));
        gap(device,8);device.addView(label("Android requires you to choose Restart in its own power menu. Bonzi never restarts your phone automatically.",12,MUTED,false));
        gap(root,12);root.addView(label("Try saying: “Volume up”, “brightness 50 percent”, “flap your wings”, or “restart my phone”.",13,MUTED,false));
        refreshControls();
    }
    private abstract static class Slider implements SeekBar.OnSeekBarChangeListener{
        public void onProgressChanged(SeekBar s,int progress,boolean user){}
        public void onStartTrackingTouch(SeekBar s){}
        public void onStopTrackingTouch(SeekBar s){}
    }
    private AudioManager audio(){return (AudioManager)getSystemService(AUDIO_SERVICE);}
    private int volumePercent(){AudioManager a=audio();return Math.round(100f*a.getStreamVolume(AudioManager.STREAM_MUSIC)/Math.max(1,a.getStreamMaxVolume(AudioManager.STREAM_MUSIC)));}
    private int brightnessPercent(){return Math.round(100f*Settings.System.getInt(getContentResolver(),Settings.System.SCREEN_BRIGHTNESS,128)/255);}
    private void updateVolume(){
        int p=volumePercent();volumeValue.setText("Media volume · "+p+"%");volumeBar.setProgress(p);
    }
    private void updateBrightness(){
        int p=brightnessPercent();brightnessValue.setText("Screen brightness · "+p+"%");brightnessBar.setProgress(p);
    }
    private void refreshControls(){
        if(root==null)return;
        updateVolume();updateBrightness();
        overlayStatus.setText(PetService.active?"Floating pet is visible":"Floating pet is hidden");
        show.setEnabled(!PetService.active);show.setAlpha(PetService.active?.5f:1);
        hide.setEnabled(PetService.active);hide.setAlpha(PetService.active?1:.5f);
    }
    @Override protected void onResume(){
        super.onResume();
        if(pendingShow){pendingShow=false;if(Settings.canDrawOverlays(this))showPet();else status.setText("Overlay permission not granted. Bonzi can still talk here.");}
        refreshControls();
    }
    private void showPet(){
        if(!Settings.canDrawOverlays(this)){
            new AlertDialog.Builder(this).setTitle("Let Bonzi float over your apps")
                .setMessage("Android requires Display over other apps permission. Turn it on for BonziOld, then return here.")
                .setNegativeButton("Cancel",null).setPositiveButton("Open permission",(d,w)->{
                    try{pendingShow=true;startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));}
                    catch(RuntimeException e){pendingShow=false;status.setText("Open Android Settings and allow display over other apps.");}
                }).show();return;
        }
        try{startForegroundService(new Intent(this,PetService.class));handler.postDelayed(this::refreshControls,400);}
        catch(RuntimeException e){status.setText("Could not start the floating companion.");}
    }
    private void hidePet(){stopService(new Intent(this,PetService.class));handler.postDelayed(this::refreshControls,300);}
    private boolean setVolume(int percent){
        try{AudioManager a=audio();a.setStreamVolume(AudioManager.STREAM_MUSIC,Math.round(a.getStreamMaxVolume(AudioManager.STREAM_MUSIC)*Math.max(0,Math.min(100,percent))/100f),0);updateVolume();return true;}
        catch(RuntimeException e){status.setText("Volume could not be changed.");return false;}
    }
    private boolean adjustVolume(int direction){
        try{audio().adjustStreamVolume(AudioManager.STREAM_MUSIC,direction>0?AudioManager.ADJUST_RAISE:AudioManager.ADJUST_LOWER,AudioManager.FLAG_SHOW_UI);updateVolume();return true;}
        catch(RuntimeException e){status.setText("Volume could not be changed.");return false;}
    }
    private void requestBrightness(){
        if(Settings.System.canWrite(this)){status.setText("Brightness permission is enabled.");return;}
        new AlertDialog.Builder(this).setTitle("Change device brightness?")
            .setMessage("To control brightness, allow BonziOld to modify system settings. Bonzi changes only the brightness when you ask.")
            .setNegativeButton("Cancel",null).setPositiveButton("Open settings",(d,w)->{
                try{startActivity(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,Uri.parse("package:"+getPackageName())));}
                catch(RuntimeException e){status.setText("Brightness permission settings are unavailable.");}
            }).show();
    }
    private boolean setBrightness(int percent){
        if(!Settings.System.canWrite(this)){requestBrightness();return false;}
        try{
            int value=Math.round(Math.max(5,Math.min(100,percent))*255f/100);
            boolean changed=Settings.System.putInt(getContentResolver(),Settings.System.SCREEN_BRIGHTNESS_MODE,Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL)
                && Settings.System.putInt(getContentResolver(),Settings.System.SCREEN_BRIGHTNESS,value);
            WindowManager.LayoutParams p=getWindow().getAttributes();p.screenBrightness=-1;getWindow().setAttributes(p);updateBrightness();return changed;
        }catch(RuntimeException e){status.setText("Brightness could not be changed.");return false;}
    }
    private void confirmPower(){
        new AlertDialog.Builder(this).setTitle("Open Android power menu?")
            .setMessage("Save anything you are working on. Bonzi can open the system power menu, but you must choose Restart yourself.")
            .setNegativeButton("Cancel",null).setPositiveButton("Open power menu",(d,w)->{
                if(PowerMenuService.openMenu()) return;
                new AlertDialog.Builder(this).setTitle("Optional power menu access")
                    .setMessage("Enable BonziOld power menu under Accessibility to let Bonzi open the power menu. This service does not read the screen, inspect other apps, or perform gestures. Without it, use your phone's physical power controls.")
                    .setNegativeButton("Not now",null).setPositiveButton("Open Accessibility",(a,b)->{
                        try{startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));}
                        catch(RuntimeException e){status.setText("Use your phone's power button to open the restart menu.");}
                    }).show();
            }).show();
    }
    private void sendTyped(){String s=input.getText().toString().trim();if(s.isEmpty())return;input.setText("");handleMessage(s);}
    private void handleMessage(String text){
        if(text.trim().isEmpty())return;
        addMessage("You",text);
        Brain.Command c=Brain.parse(text);String reply;
        switch(c.action){
            case VOLUME_UP: reply=adjustVolume(1)?"Media volume is now "+volumePercent()+" percent.":"I couldn't change the volume.";break;
            case VOLUME_DOWN: reply=adjustVolume(-1)?"Media volume is now "+volumePercent()+" percent.":"I couldn't change the volume.";break;
            case VOLUME_SET: reply=setVolume(c.percent)?"Media volume is now "+volumePercent()+" percent.":"I couldn't change the volume.";break;
            case BRIGHTER: reply=setBrightness(brightnessPercent()+15)?"Brightness is now "+brightnessPercent()+" percent.":"Please enable brightness control or check system settings.";break;
            case DIMMER: reply=setBrightness(brightnessPercent()-15)?"Brightness is now "+brightnessPercent()+" percent.":"Please enable brightness control or check system settings.";break;
            case BRIGHTNESS_SET: reply=setBrightness(c.percent)?"Brightness is now "+brightnessPercent()+" percent.":"Please enable brightness control or check system settings.";break;
            case POWER_MENU: reply="Please confirm that you want to open the Android power menu.";confirmPower();break;
            case DANCE:PetState.act("dance",8000);reply="Let's dance!";break;
            case WAVE:PetState.act("wave",5000);reply="Look at my wings!";break;
            case REST:PetState.act("rest",0);reply="Time for a little rest.";break;
            default:reply=brain.reply(text);break;
        }
        addMessage("BonziOld",reply);speak(reply);
    }
    private void addMessage(String who,String message){
        boolean me=who.equals("You");TextView bubble=label(who+"\n"+message,14,INK,false);
        bubble.setPadding(dp(12),dp(9),dp(12),dp(9));bubble.setBackground(rounded(me?0xffdeeadc:0xfff0f3e9,12));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(6);conversation.addView(bubble,p);
        while(conversation.getChildCount()>8)conversation.removeViewAt(0);
    }
    private void speak(String text){
        if(!ttsInitialized){pendingSpeech=text;return;}
        if(!voiceReady||tts==null){status.setText("No speech voice available. The reply is shown above.");return;}
        currentUtterance="bonzi-"+(++utteranceNumber);
        if(tts.speak(text,TextToSpeech.QUEUE_FLUSH,null,currentUtterance)==TextToSpeech.ERROR){PetState.speaking=false;status.setText("Android text-to-speech could not speak.");}
    }
    private void toggleListen(){
        if(listening){if(recognizer!=null)recognizer.stopListening();status.setText("Thinking…");return;}
        if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},MIC_REQUEST);return;}
        startListening();
    }
    private void startListening(){
        if(tts!=null)tts.stop();PetState.speaking=false;
        clearRecognizer();
        boolean onDevice=Build.VERSION.SDK_INT>=31&&preferDevice&&SpeechRecognizer.isOnDeviceRecognitionAvailable(this);
        if(!onDevice&&!SpeechRecognizer.isRecognitionAvailable(this)){status.setText("No speech recognition service installed. You can type messages.");return;}
        try{
            recognizer=onDevice?SpeechRecognizer.createOnDeviceSpeechRecognizer(this):SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(new RecognitionListener(){
                @Override public void onReadyForSpeech(Bundle params){status.setText("Listening… speak now.");}
                @Override public void onBeginningOfSpeech(){status.setText("Listening…");}
                @Override public void onRmsChanged(float value){}
                @Override public void onBufferReceived(byte[] data){}
                @Override public void onEndOfSpeech(){status.setText("Thinking…");}
                @Override public void onError(int code){
                    if(onDevice&&(code==SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE||code==SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED||code==SpeechRecognizer.ERROR_CLIENT)){
                        preferDevice=false;finishListening("On-device speech is unavailable. Tap Talk again to use your phone's speech service.");
                    }else finishListening("Didn't catch that. Tap Talk to try again (or type a message).");
                }
                @Override public void onResults(Bundle results){
                    ArrayList<String> values=results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    finishListening("Tap Talk to speak again.");
                    if(values!=null&&!values.isEmpty())handleMessage(values.get(0));
                }
                @Override public void onPartialResults(Bundle b){}
                @Override public void onEvent(int type,Bundle params){}
            });
            Intent intent=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE,Locale.getDefault().toLanguageTag()).putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true).putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,1);
            listening=true;mic.setText("Stop listening");status.setText("Starting microphone…");recognizer.startListening(intent);
        }catch(RuntimeException e){finishListening("Microphone service unavailable. You can type a message.");}
    }
    private void finishListening(String message){listening=false;mic.setText("Talk to Bonzi");status.setText(message);clearRecognizer();}
    private void clearRecognizer(){if(recognizer!=null){SpeechRecognizer old=recognizer;recognizer=null;try{old.cancel();old.destroy();}catch(RuntimeException ignored){}}}
    @Override public void onRequestPermissionsResult(int code,String[] permissions,int[] grants){super.onRequestPermissionsResult(code,permissions,grants);if(code==MIC_REQUEST){if(grants.length>0&&grants[0]==PackageManager.PERMISSION_GRANTED)startListening();else status.setText("Microphone permission denied. You can still type.");}}
    @Override protected void onPause(){if(listening){finishListening("Microphone stopped.");}super.onPause();}
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);clearRecognizer();if(tts!=null){tts.stop();tts.shutdown();}PetState.speaking=false;super.onDestroy();}
}
