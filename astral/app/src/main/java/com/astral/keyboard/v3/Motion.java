package com.astral.keyboard.v3;
import android.graphics.*;
import android.os.*;
import android.view.View;
import android.animation.ValueAnimator;

final class Motion {
    static final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
    static final Path wave=new Path();
    static final Matrix matrix=new Matrix();
    static final RadialGradient glow=new RadialGradient(0,0,1,0xffffffff,0x00ffffff,Shader.TileMode.CLAMP);
    static int previous;
    static void draw(View v,Canvas c,Prefs.Skin s){
        if(s.motion==0||!v.isShown()||!ValueAnimator.areAnimatorsEnabled()||
           v.getContext().getSystemService(PowerManager.class).isPowerSaveMode())return;
        float w=v.getWidth(),h=v.getHeight(),d=v.getResources().getDisplayMetrics().density;
        if(w<=0||h<=0)return;
        double t=SystemClock.uptimeMillis()*.0001*s.speed;
        if(s.motion==1){
            if(previous!=s.accent){previous=s.accent;ink.setColorFilter(new PorterDuffColorFilter(s.accent,PorterDuff.Mode.SRC_IN));}
            ink.setShader(glow);ink.setAlpha(102);
            for(int i=0;i<2;i++){
                matrix.setScale(w*.61f,h*.9f);
                matrix.postTranslate(w*(.5f+.42f*(float)Math.sin(t+i*3.14)),h*(i==0?.08f:.93f));
                glow.setLocalMatrix(matrix);c.drawRect(0,0,w,h,ink);
            }
            ink.setShader(null);ink.setColorFilter(null);previous=0;
        }else if(s.motion==2){
            for(int i=0;i<52;i++){
                ink.setColor(Prefs.alpha(s.accent,100+(int)(80*Math.sin(t*2+i))));
                c.drawCircle(w*((i*47)%103)/103f,h*(1-(float)((i*.618+t*.06)%1)),d*(1+i%3),ink);
            }
        }else{
            ink.setColor(Prefs.alpha(s.accent,34));
            for(int i=0;i<4;i++){
                wave.reset();wave.moveTo(0,h);
                for(int x=0;x<=60;x++)wave.lineTo(w*x/60,h*(.25f+i*.2f+.18f*(float)Math.sin(x*.095+t+i)));
                wave.lineTo(w,h);wave.close();c.drawPath(wave,ink);
            }
        }
        v.postInvalidateDelayed(40);
    }
}
