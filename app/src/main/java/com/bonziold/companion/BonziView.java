package com.bonziold.companion;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.View;
import java.io.InputStream;

/**
 * Rig for the supplied 160x128 transparent sprite. Each original opaque pixel
 * belongs to exactly one layer. Rotations are around the wing/foot joints.
 */
public final class BonziView extends View {
    private final Paint pixel = new Paint();
    private final Paint eyelid = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Bitmap[] layers = new Bitmap[6];
    private final long start = SystemClock.uptimeMillis();
    private boolean animating = true;

    public BonziView(Context context) {
        super(context);
        setBackgroundColor(Color.TRANSPARENT);
        setContentDescription("BonziOld, animated green parrot");
        try (InputStream in = context.getAssets().open("bonzi.png")) {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inScaled = false;
            Bitmap src = BitmapFactory.decodeStream(in, null, o);
            if (src == null || src.getWidth() != 160 || src.getHeight() != 128)
                throw new IllegalStateException("Invalid Bonzi sprite");
            int[][] data = new int[6][160 * 128];
            for (int y=0; y<128; y++) for (int x=0; x<160; x++) {
                int color = src.getPixel(x,y);
                if (Color.alpha(color) == 0) continue;
                int part = 0;
                if (y >= 110) part = x < 80 ? 3 : 4;
                else if (y >= 57 && y <= 104 && x < leftBoundary(y)) part = 1;
                else if (y >= 55 && y <= 107 && x > rightBoundary(y)) part = 2;
                else if (y >= 53 && y <= 68 && Color.red(color) > 135 && Color.green(color) > 75 && Color.blue(color) < 120 && x >= 68 && x <= 89) part = 5;
                data[part][y*160+x] = color;
            }
            for (int i=0; i<6; i++) layers[i] = Bitmap.createBitmap(data[i],160,128,Bitmap.Config.ARGB_8888);
            src.recycle();
        } catch (Exception e) { throw new IllegalStateException("Missing packaged sprite", e); }
        pixel.setFilterBitmap(false);
    }
    private static float leftBoundary(int y) {
        if (y < 66) return 60 - (y - 57)*.45f;
        if (y < 87) return 56 - (y - 66)*.12f;
        return 54;
    }
    private static float rightBoundary(int y) {
        if (y < 69) return 94 + (y - 55)*.35f;
        if (y < 91) return 99 + (y - 69)*.15f;
        return 102;
    }
    private void limb(Canvas c, int i, float px, float py, float angle, float dx, float dy) {
        int save=c.save();
        c.translate(dx,dy);
        c.rotate(angle,px,py);
        c.drawBitmap(layers[i],0,0,pixel);
        c.restoreToCount(save);
    }
    public void animate(boolean enabled) { animating=enabled; if(enabled) invalidate(); }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        double t=(SystemClock.uptimeMillis()-start)/1000.0;
        String mode=PetState.mode();
        boolean dance=mode.equals("dance"), wave=mode.equals("wave"), rest=mode.equals("rest");
        float pace=(float)Math.sin(t*(dance?12:7));
        float flap=(float)Math.sin(t*(wave?11: dance?9:3.4));
        float left=rest?0:wave?(-14+flap*19):dance?(-8+flap*14):flap*6;
        float right=rest?0:wave?(14-flap*19):dance?(8-flap*14):-flap*6;
        float foot=rest||wave?0:pace*(dance?18:13);
        float rise=rest?0:-(float)Math.abs(Math.sin(t*(dance?6:3.5)))*(dance?5:1.8f);
        float scale=Math.min(getWidth()/120f,getHeight()/130f);
        if (scale<=0) return;
        int save=canvas.save();
        canvas.translate(getWidth()/2f-76*scale,getHeight()/2f-75*scale+rise*scale);
        canvas.scale(scale,scale);
        limb(canvas,3,65,110,foot,0,0);
        limb(canvas,4,94,110,-foot,0,0);
        limb(canvas,1,58,61,left,0,0);
        limb(canvas,2,97,59,right,0,0);
        canvas.drawBitmap(layers[0],0,0,pixel);
        float open=PetState.speaking?(float)(Math.abs(Math.sin(t*14))*2.5):0;
        limb(canvas,5,79,52,PetState.speaking?open*2.5f:0,0,open);
        if (t%4.3<.13 && t>.3) {
            eyelid.setColor(Color.rgb(19,111,15));
            canvas.drawOval(67,30,76,35,eyelid);
            canvas.drawOval(80,30,87,35,eyelid);
        }
        canvas.restoreToCount(save);
        if (animating && isShown()) postInvalidateDelayed(33);
    }
    @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); if (animating) invalidate(); }
}
