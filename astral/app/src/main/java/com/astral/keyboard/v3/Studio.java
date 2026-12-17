package com.astral.keyboard.v3;

import android.graphics.Typeface;
import android.content.SharedPreferences;
import java.util.*;
import java.text.SimpleDateFormat;

final class Studio {
    static final String[] FONTS={"Обычный","Средний","Жирный","Узкий","Моно","С засечками"};
    static Typeface font(int i){
        String name=new String[]{"sans-serif","sans-serif-medium","sans-serif","sans-serif-condensed","monospace","serif"}[Prefs.clamp(i,0,5)];
        return Typeface.create(name,i==2?Typeface.BOLD:Typeface.NORMAL);
    }
    static final String DEFAULT="Уже в пути\nПерезвоню позже\nСпасибо!\nДоброго дня!\nДякую!\nOn my way!";
    static List<String> phrases(SharedPreferences p){
        LinkedHashSet<String> out=new LinkedHashSet<>();
        for(String line:p.getString("phrases",DEFAULT).split("\n")){
            if(!line.trim().isEmpty()) out.add(line.trim());
            if(out.size()==24) break;
        }
        return new ArrayList<>(out);
    }
    static String now(String pattern){return new SimpleDateFormat(pattern,Locale.getDefault()).format(new Date());}
}
