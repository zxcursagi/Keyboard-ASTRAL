package com.astral.keyboard.v3;

import android.graphics.*;
import android.content.SharedPreferences;

final class ThemeCatalog {
    static final String[] PACKS = {
        "Aurora","Midnight","Obsidian","Pearl","Lavender","Sakura",
        "Ocean","Glacier","Mint","Emerald","Cyber Lime","Electric Blue",
        "Crimson","Sunset","Gold","Mocha","Graphite","Rose Quartz",
        "Vaporwave","Galaxy","Sand","Forest","Monochrome","Arctic"
    };
    static final String[] SHAPES = {"Glass","Capsule","Square","Outline","Gradient","Bevel","Underline","Oval","Minimal","Neon"};
    // Background, key, foreground, accent. Every pack has a distinct palette.
    static final int[][] COLORS = {
        {0xff171829,0xff535477,0xfffaf8ff,0xffb0a2ff},
        {0xff080e25,0xff25375e,0xffeef3ff,0xff7aa2ff},
        {0xff030303,0xff252525,0xfffafafa,0xffc6afff},
        {0xffe4e7ef,0xfffbfcff,0xff1b2536,0xff6853b0},
        {0xff261b3c,0xff654c91,0xfff8efff,0xffd7b3ff},
        {0xfffce2eb,0xfffff2f7,0xff582944,0xffc74e86},
        {0xff0c2334,0xff2d566e,0xffeaffff,0xff74e7f9},
        {0xffd8f3fc,0xffeffcff,0xff174053,0xff227f9f},
        {0xffd9f7eb,0xfff1fff7,0xff204e43,0xff258b6b},
        {0xff082c22,0xff235d47,0xffe7fff0,0xff62eca3},
        {0xff101a09,0xff34441d,0xfff1ffd8,0xffb8ff42},
        {0xff061a38,0xff1d4881,0xffe8f4ff,0xff56afff},
        {0xff310c18,0xff7c2b3e,0xffffeef0,0xffff7496},
        {0xff3a1b2a,0xffa45053,0xfffff1de,0xffffbd78},
        {0xff2c210b,0xff665026,0xfffff4d2,0xffffd36c},
        {0xff302018,0xff765344,0xfffff4e8,0xffe6b58c},
        {0xff25282e,0xff4d535f,0xfff2f5fa,0xffa6bacf},
        {0xff392333,0xff785069,0xffffeefb,0xffffa7db},
        {0xff20133b,0xff64427d,0xffffefff,0xff65e8ff},
        {0xff0f102d,0xff3e326b,0xfff5efff,0xffb899ff},
        {0xffeadbc7,0xfffff0dc,0xff523b2a,0xff9b6435},
        {0xff15271c,0xff3c5940,0xffeefce8,0xffa1d58d},
        {0xff171717,0xff414141,0xfff8f8f8,0xffdedede},
        {0xffedf3f6,0xffd5e3ec,0xff24394a,0xff3e7ba3}
    };
    static final int FIRST = 7;
    static final int COUNT = FIRST + PACKS.length * SHAPES.length;
    static String[] names(String[] base) {
        String[] a = new String[COUNT];
        System.arraycopy(base,0,a,0,base.length);
        for(int p=0;p<PACKS.length;p++)
            for(int k=0;k<SHAPES.length;k++)
                a[FIRST+p*SHAPES.length+k]=PACKS[p]+" / "+SHAPES[k];
        return a;
    }
    static int shape(int t){return t<FIRST?0:(t-FIRST)%SHAPES.length;}
    static int radius(int style){return new int[]{10,22,4,11,12,7,5,20,8,9}[style];}
    static void select(SharedPreferences p,int t){
        int s=shape(t);
        p.edit().putInt("theme",t).remove("shape")
         .putInt("radius",radius(s)).putInt("gap",s==7?3:2)
         .putInt("opacity",s==0?65:s==8?50:92)
         .putInt("keyOpacity",s==0?72:s==8?42:95).apply();
    }
    static float round(Prefs.Skin s,RectF r,float density){
        if(s.shape==1||s.shape==7)return Math.min(r.width(),r.height())*.5f;
        if(s.shape==2)return density*2;
        return Math.min(Math.min(r.width(),r.height())*.5f,s.radius*density);
    }
    static Shader gradient(Prefs.Skin s,RectF r){
        if(s.shape==0&&s.shine){
            int a=s.keyOpacity*255/100;
            return new LinearGradient(r.left,r.top,r.right,r.bottom,
                new int[]{Prefs.alpha(blend(s.key,s.accent,.24f),a),Prefs.alpha(s.key,a),Prefs.alpha(blend(s.key,s.bg,.32f),a)},
                new float[]{0,.42f,1},Shader.TileMode.CLAMP);
        }
        if(s.shape!=4)return null;
        int a=s.keyOpacity*255/100;
        return new LinearGradient(0,r.top,0,Math.max(r.top+1,r.bottom),
            Prefs.alpha(blend(s.key,Color.WHITE,.20f),a),
            Prefs.alpha(blend(s.key,Color.BLACK,.18f),a),Shader.TileMode.CLAMP);
    }
    static int blend(int a,int b,float t){
        return Color.rgb((int)(Color.red(a)*(1-t)+Color.red(b)*t),
            (int)(Color.green(a)*(1-t)+Color.green(b)*t),
            (int)(Color.blue(a)*(1-t)+Color.blue(b)*t));
    }
    static void form(Canvas c,RectF r,float rad,Paint p,int style){
        if(style==7)c.drawOval(r,p);else c.drawRoundRect(r,rad,rad,p);
    }
    static void draw(Canvas c,RectF r,RectF tmp,Paint p,Prefs.Skin s,float density,
                     boolean special,boolean emoji,boolean pressed,Shader shader){
        int a=s.keyOpacity*255/100, style=s.shape;
        if(emoji&&!special){a=Math.max(12,a/5);style=8;}
        float rad=round(s,r,density);
        p.setShader(null);p.setStyle(Paint.Style.FILL);
        if(!pressed&&style!=3&&style!=6&&style!=8){
            tmp.set(r);tmp.offset(0,density);
            p.setColor(Prefs.alpha(Color.BLACK,s.light?35:90));form(c,tmp,rad,p,style);
        }
        int base=pressed?s.accent:special?blend(s.key,s.bg,.37f):s.key;
        int fill=pressed?220:(special?Math.min(255,a+20):a);
        if(!pressed&&(style==3||style==6))fill=Math.max(10,fill/6);
        if(!pressed&&style==8)fill=Math.max(10,fill/2);
        p.setColor(Prefs.alpha(base,fill));
        if((style==4||(style==0&&!special))&&!pressed&&!emoji)p.setShader(shader);
        form(c,r,rad,p,style);p.setShader(null);
        if(s.shine&&!pressed&&!emoji&&style!=6&&style!=8){
            tmp.set(r);tmp.inset(.6f*density,.6f*density);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.85f*density);
            p.setColor(Prefs.alpha(Color.WHITE,s.light?135:72));
            c.save();c.clipRect(r.left,r.top,r.right,r.top+r.height()*.33f);
            form(c,tmp,rad,p,style);c.restore();p.setStyle(Paint.Style.FILL);
        }
        if(!pressed&&style==5){
            p.setColor(Prefs.alpha(Color.WHITE,35));
            tmp.set(r.left+density,r.top+density,r.right-density,r.top+Math.max(density,r.height()*.18f));
            c.drawRoundRect(tmp,rad*.45f,rad*.45f,p);
        }
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(density*(style==9?1.5f:style==3?1.2f:.65f));
        p.setColor(Prefs.alpha((style==3||style==9)?s.accent:(s.light?Color.BLACK:Color.WHITE),style==9?210:style==3?155:35));
        if(style==6){p.setStrokeWidth(density*2);p.setColor(Prefs.alpha(s.accent,170));c.drawLine(r.left+density*2,r.bottom-density,r.right-density*2,r.bottom-density,p);}
        else if(style!=8)form(c,r,rad,p,style);
        p.setStyle(Paint.Style.FILL);
    }
    static int pressedText(Prefs.Skin s){return Color.luminance(s.accent)>.42?0xff171122:0xffffffff;}
}
