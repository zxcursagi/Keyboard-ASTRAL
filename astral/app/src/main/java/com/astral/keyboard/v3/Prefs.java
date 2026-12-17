package com.astral.keyboard.v3;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import org.json.JSONObject;

final class Prefs {
    static final String[] THEMES=ThemeCatalog.names(new String[]{"Liquid Glass","Pearl Light","AMOLED","Amethyst","Ocean","Rose","Custom"});
    static final String[] LANGS="af ar be bg bn ca cs cy da de el en eo es et fa fi fr ga gl gu he hi hr ht hu id is it ja ka kn ko lt lv mk mr ms mt nl no pl pt ro ru sk sl sq sv sw ta te th tl tr uk ur vi zh".split(" ");
    static SharedPreferences get(Context c){return c.getSharedPreferences("astral",Context.MODE_PRIVATE);}
    static int clamp(int v,int lo,int hi){return Math.max(lo,Math.min(hi,v));}
    static int color(String s,int fallback){try{return Color.parseColor(s);}catch(Exception e){return fallback;}}
    static int alpha(int c,int a){return (c&0xffffff)|(clamp(a,0,255)<<24);}
    static String lang(String s,String fallback){for(String l:LANGS)if(l.equals(s))return s;return fallback;}
    static final class Skin {
        int bg,key,fg,accent,opacity,keyOpacity,height,radius,shape,gap,textSize; boolean light,hints,highlight; int font,motion,speed; boolean shine,squeeze;
        Skin(Context c){SharedPreferences p=get(c); int t=clamp(p.getInt("theme",0),0,THEMES.length-1);
            motion=clamp(p.getInt("motion",1),0,3);speed=clamp(p.getInt("speed",4),1,10);
            shine=p.getBoolean("shine",true);squeeze=p.getBoolean("squeeze",true);
            font=clamp(p.getInt("font",1),0,5);
            hints=p.getBoolean("hints",true)&&p.getBoolean("alternates",true);
            highlight=p.getBoolean("highlight",true);
            int[][] palette={{0xff100e1e,0xff463e63,0xfffaf8ff,0xffc6adff},{0xffdce0eb,0xffffffff,0xff151625,0xff6c52bf},{0xff000000,0xff272727,0xffffffff,0xffbca6ff},{0xff24143b,0xff60418d,0xfff7efff,0xffd1a0ff},{0xff112b42,0xff305b76,0xffeffaff,0xff8ee8ff},{0xff422034,0xff8b4b69,0xfffff1f6,0xffffb5d2},{0xff211c30,0xff71677f,0xfffaf8ff,0xffc4adff}};
            int[] a=t<ThemeCatalog.FIRST?palette[t]:ThemeCatalog.COLORS[(t-ThemeCatalog.FIRST)/ThemeCatalog.SHAPES.length];bg=a[0];key=a[1];fg=a[2];accent=a[3];light=Color.luminance(bg)>.5;
            if(t==6){bg=color(p.getString("bg","#211C30"),bg);key=color(p.getString("key","#71677F"),key);fg=color(p.getString("fg","#FAF8FF"),fg);accent=color(p.getString("accent","#C4ADFF"),accent);light=Color.luminance(bg)>.5;}
            opacity=clamp(p.getInt("opacity",78),20,100);keyOpacity=clamp(p.getInt("keyOpacity",78),25,100);height=clamp(p.getInt("height",50),40,66);radius=clamp(p.getInt("radius",9),4,22);shape=clamp(p.getInt("shape",ThemeCatalog.shape(t)),0,9);gap=clamp(p.getInt("gap",2),1,4);textSize=clamp(p.getInt("textSize",100),80,125);
        }
    }
    static JSONObject exportTheme(Context c)throws Exception{SharedPreferences p=get(c);Skin s=new Skin(c);JSONObject j=new JSONObject();j.put("format","astral-theme-1");j.put("theme",p.getInt("theme",0));j.put("opacity",s.opacity);j.put("keyOpacity",s.keyOpacity);j.put("height",s.height);j.put("radius",s.radius);j.put("shape",s.shape);j.put("gap",s.gap);j.put("textSize",s.textSize);for(String k:new String[]{"bg","key","fg","accent"})j.put(k,p.getString(k,k.equals("bg")?"#211C30":k.equals("key")?"#71677F":k.equals("fg")?"#FAF8FF":"#C4ADFF"));j.put("font",s.font);j.put("highlight",s.highlight);j.put("hints",p.getBoolean("hints",true));j.put("motion",s.motion).put("speed",s.speed).put("shine",s.shine).put("squeeze",s.squeeze);return j;}
    static void importTheme(Context c,JSONObject j)throws Exception{if(!"astral-theme-1".equals(j.getString("format")))throw new IllegalArgumentException("Unknown theme format");SharedPreferences.Editor e=get(c).edit().putInt("theme",clamp(j.optInt("theme",6),0,THEMES.length-1));for(String k:new String[]{"opacity","keyOpacity","height","radius"}){int lo=k.equals("height")?40:k.equals("radius")?4:k.equals("opacity")?20:25,hi=k.equals("height")?66:k.equals("radius")?22:100;e.putInt(k,clamp(j.optInt(k,k.equals("height")?50:k.equals("radius")?9:78),lo,hi));}for(String k:new String[]{"bg","key","fg","accent"})if(j.has(k)){String s=j.getString(k);if(!s.matches("#[0-9a-fA-F]{6}"))throw new IllegalArgumentException("Invalid color: "+k);e.putString(k,s);}e.putInt("shape",clamp(j.optInt("shape",ThemeCatalog.shape(clamp(j.optInt("theme",6),0,THEMES.length-1))),0,9));e.putInt("gap",clamp(j.optInt("gap",2),1,4));e.putInt("textSize",clamp(j.optInt("textSize",100),80,125));e.putInt("motion",clamp(j.optInt("motion",1),0,3)).putInt("speed",clamp(j.optInt("speed",4),1,10)).putBoolean("shine",j.optBoolean("shine",true)).putBoolean("squeeze",j.optBoolean("squeeze",true));e.putInt("font",clamp(j.optInt("font",1),0,5)).putBoolean("highlight",j.optBoolean("highlight",true)).putBoolean("hints",j.optBoolean("hints",true)).apply();}
}
