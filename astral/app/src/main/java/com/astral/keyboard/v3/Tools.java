package com.astral.keyboard.v3;

import android.view.*;
import android.view.inputmethod.InputConnection;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.util.Locale;
import org.json.JSONObject;

final class Tools {
    final AstralIme ime;
    final HorizontalScrollView scroll;
    final LinearLayout row;
    int page;
    Tools(AstralIme owner){
        ime=owner;
        scroll=new HorizontalScrollView(ime);
        scroll.setHorizontalScrollBarEnabled(false);
        row=new LinearLayout(ime);
        scroll.addView(row);
        scroll.setVisibility(View.GONE);
        ime.root.addView(scroll,new LinearLayout.LayoutParams(-1,ime.dp(44)));
    }
    void chip(String name,Runnable action){
        Button b=ime.button(name);
        b.setTextSize(14);
        b.setSingleLine();
        b.setMaxWidth(ime.dp(245));
        b.setEllipsize(android.text.TextUtils.TruncateAt.END);
        b.setPadding(ime.dp(14),0,ime.dp(14),0);
        GradientDrawable bg=new GradientDrawable();
        bg.setCornerRadius(ime.dp(20));
        bg.setColor(Prefs.alpha(ime.skin.key,190));
        bg.setStroke(ime.dp(1),Prefs.alpha(ime.skin.accent,85));
        b.setBackground(bg);
        b.setOnClickListener(v->action.run());
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,ime.dp(38));
        lp.setMargins(ime.dp(3),ime.dp(3),ime.dp(3),0);
        row.addView(b,lp);
    }
    void close(){page=0;scroll.setVisibility(View.GONE);row.removeAllViews();}
    void toggle(int id){
        boolean same=page==id;
        close();
        ime.cancelTranslation();
        if(same||ime.sensitive)return;
        page=id;
        chip("×",this::close);
        if(id==1){
            chip("Дата",()->insert(Studio.now("dd.MM.yyyy")));
            chip("Время",()->insert(Studio.now("HH:mm")));
            for(String line:Studio.phrases(ime.p)) chip(line,()->insert(line));
            chip("Изменить",()->ime.settings(3));
        }else if(id==2){
            chip("Все",()->action(android.R.id.selectAll));
            chip("Копия",()->action(android.R.id.copy));
            chip("Вырезать",()->action(android.R.id.cut));
            chip("АБВ",()->change(true));
            chip("абв",()->change(false));
            chip("Отменить",()->action(android.R.id.undo));
            chip("Вернуть",()->action(android.R.id.redo));
            chip("←",()->ime.move(-1));chip("→",()->ime.move(1));
            chip("↑",()->ime.sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_UP));
            chip("↓",()->ime.sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_DOWN));
        }else{
            chip("Левая",()->hand(1));chip("Обе",()->hand(0));chip("Правая",()->hand(2));
            chip("Ряд 123",()->{ime.p.edit().putBoolean("numbers",!ime.keys.numberRow).apply();ime.loadPrefs();});
            for(int i=1;i<=3;i++){
                final int slot=i;
                if(ime.p.contains("slot"+i))chip("Стиль "+i,()->{
                    try{Prefs.importTheme(ime,new JSONObject(ime.p.getString("slot"+slot,"")));ime.loadPrefs();}
                    catch(Exception ex){Toast.makeText(ime,"Не удалось открыть стиль",Toast.LENGTH_SHORT).show();}
                });
            }
            chip("Студия",()->ime.settings(1));
        }
        scroll.scrollTo(0,0);
        scroll.setVisibility(View.VISIBLE);
    }
    void hand(int side){ime.p.edit().putInt("side",side).apply();ime.loadPrefs();}
    void insert(String s){if(!ime.sensitive){ime.commit(s);reset();close();}}
    void reset(){ime.token.setLength(0);ime.lastSpace=0;ime.refreshSuggestions();}
    void action(int id){
        InputConnection c=ime.getCurrentInputConnection();
        if(c!=null&&!ime.sensitive){
            if(!c.performContextMenuAction(id))Toast.makeText(ime,"Действие недоступно в этом поле",Toast.LENGTH_SHORT).show();
            reset();
        }
    }
    void change(boolean upper){
        InputConnection c=ime.getCurrentInputConnection();
        if(c==null||ime.sensitive)return;
        CharSequence selected=c.getSelectedText(0);
        if(selected==null||selected.length()==0){Toast.makeText(ime,"Сначала выдели текст",Toast.LENGTH_SHORT).show();return;}
        String s=selected.toString();
        insert(upper?s.toUpperCase(Locale.ROOT):s.toLowerCase(Locale.ROOT));
    }
}
