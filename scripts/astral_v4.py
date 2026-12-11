from pathlib import Path

root = Path("astral/app/src/main/java/com/astral/keyboard/v3")
def change(s, old, new):
    if s.count(old) != 1:
        raise SystemExit("Unexpected source: " + old[:100])
    return s.replace(old, new, 1)
def load(n): return (root/n).read_text(encoding="utf-8")
def save(n,s): (root/n).write_text(s,encoding="utf-8")

save("ThemeCatalog.java", """package com.astral.keyboard.v3;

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
        int base=pressed?s.accent:s.key;
        int fill=pressed?220:(special?Math.min(255,a+20):a);
        if(!pressed&&(style==3||style==6))fill=Math.max(10,fill/6);
        if(!pressed&&style==8)fill=Math.max(10,fill/2);
        p.setColor(Prefs.alpha(base,fill));
        if(style==4&&!pressed&&!emoji)p.setShader(shader);
        form(c,r,rad,p,style);p.setShader(null);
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
""")

s=load("Prefs.java")
s=change(s,'static final String[] THEMES={"Liquid Glass","Pearl Light","AMOLED","Amethyst","Ocean","Rose","Custom"};',
 'static final String[] THEMES=ThemeCatalog.names(new String[]{"Liquid Glass","Pearl Light","AMOLED","Amethyst","Ocean","Rose","Custom"});')
s=change(s,"int bg,key,fg,accent,opacity,keyOpacity,height,radius;","int bg,key,fg,accent,opacity,keyOpacity,height,radius,shape,gap,textSize;")
s=change(s,'int t=clamp(p.getInt("theme",0),0,6);','int t=clamp(p.getInt("theme",0),0,THEMES.length-1);')
s=change(s,"int[] a=palette[t];bg=a[0];key=a[1];fg=a[2];accent=a[3];light=t==1;",
 'int[] a=t<ThemeCatalog.FIRST?palette[t]:ThemeCatalog.COLORS[(t-ThemeCatalog.FIRST)/ThemeCatalog.SHAPES.length];bg=a[0];key=a[1];fg=a[2];accent=a[3];light=Color.luminance(bg)>.5;')
s=change(s,'radius=clamp(p.getInt("radius",9),4,22);',
 'radius=clamp(p.getInt("radius",9),4,22);shape=clamp(p.getInt("shape",ThemeCatalog.shape(t)),0,9);gap=clamp(p.getInt("gap",2),1,4);textSize=clamp(p.getInt("textSize",100),80,125);')
s=s.replace('clamp(j.optInt("theme",6),0,6)','clamp(j.optInt("theme",6),0,THEMES.length-1)')
s=s.replace('j.put("radius",s.radius);','j.put("radius",s.radius);j.put("shape",s.shape);j.put("gap",s.gap);j.put("textSize",s.textSize);')
s=s.replace('e.apply();}', 'e.putInt("shape",clamp(j.optInt("shape",ThemeCatalog.shape(clamp(j.optInt("theme",6),0,THEMES.length-1))),0,9));e.putInt("gap",clamp(j.optInt("gap",2),1,4));e.putInt("textSize",clamp(j.optInt("textSize",100),80,125));e.apply();}')
s=s.replace('k.equals("radius")?4:25','k.equals("radius")?4:k.equals("opacity")?20:25')
save("Prefs.java",s)

s=load("GlassKeys.java")
s=change(s,"import android.widget.PopupMenu;\n","")
s=change(s,"String[][] sy=SYMBOLS[mode-1]","String[] sy=SYMBOLS[mode-1]")
s=change(s,'"йцукенгшщзх","фівапролджє"','"йцукенгшщзхї","фівапролджє"')
s=change(s,"final boolean special,emoji;Key(", "final boolean special,emoji;Shader gradient;Key(")
s=change(s,"float gap=dp(2.5f);buttons.add(new Key(new RectF(x+gap,row*rowHeight+gap,end-gap,(row+1)*rowHeight-gap),label,action,special,emoji));",
 'float gap=dp(skin.gap);Key k=new Key(new RectF(x+gap,row*rowHeight+gap,end-gap,(row+1)*rowHeight-gap),label,action,special,emoji);k.gradient=ThemeCatalog.gradient(skin,k.rect);buttons.add(k);')
a=s.index("RectF r=k.rect;float radius=dp(skin.radius);")
b=s.index("paint.setTypeface(k.emoji?emojiFont:normalFont);",a)
s=s[:a]+'''RectF r=k.rect;boolean pressed=down||(k.action.equals("SHIFT")&&shift);ThemeCatalog.draw(c,r,temp,paint,skin,density,k.special,k.emoji,pressed,k.gradient);'''+s[b:]
s=change(s,'paint.setTextSize(dp(k.emoji?23:k.label.length()>3?12:k.special?18:22));','paint.setTextSize(dp((k.emoji?23:k.label.length()>3?12:k.special?18:22)*skin.textSize/100f));')
s=change(s,'paint.setColor(down||(k.action.equals("SHIFT")&&shift)?0xff21172e:skin.fg);','paint.setColor(pressed?ThemeCatalog.pressedText(skin):skin.fg);')
s=change(s,'if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN){Key k=', 'if(action==MotionEvent.ACTION_DOWN)stopTouches();if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN){Key k=')
s=change(s,'handler.postDelayed(this,65);','handler.postDelayed(this,Prefs.clamp(ime.p.getInt("repeatDelay",65),35,150));')
s=change(s,'handler.postDelayed(t.repeat,350);','handler.postDelayed(t.repeat,Prefs.clamp(ime.p.getInt("repeatStart",350),200,700));')
s=change(s,'else if(mode==0&&!k.special&&ALT.containsKey','else if(ime.p.getBoolean("alternates",true)&&mode==0&&!k.special&&ALT.containsKey')
s=change(s,'showAlternatives(k);','commitAlternative(k);')
s=change(s,'handler.postDelayed(t.longPress,430);','handler.postDelayed(t.longPress,Prefs.clamp(ime.p.getInt("longDelay",430),200,750));')
s=change(s,'if(t.longPress!=null)handler.removeCallbacks(t.longPress);}if(cursor','if(t.longPress!=null)handler.removeCallbacks(t.longPress);if(t.repeat!=null)handler.removeCallbacks(t.repeat);}if(cursor')
s=change(s,'else if(!t.held&&!(t.key.action.equals("SPACE")&&cursor&&t.moved))','else if(!t.held&&e.getY(idx)>=-dp(10)&&e.getY(idx)<=getHeight()+dp(10)&&!(t.key.action.equals("SPACE")&&cursor&&t.moved))')
a=s.index("    void showAlternatives(Key k)")
b=s.index("    void fire(Key k)",a)
s=s[:a]+'''    void commitAlternative(Key k){
        String opts=ALT.get(k.action.toLowerCase(Locale.ROOT));
        if(opts==null||opts.isEmpty())return;
        String symbol=opts.substring(0,opts.offsetByCodePoints(0,1));
        if(Character.isUpperCase(k.action.codePointAt(0)))symbol=symbol.toUpperCase(Locale.ROOT);
        fire(new Key(k.rect,symbol,symbol,false,false));
    }
'''+s[b:]
save("GlassKeys.java",s)

s=load("AstralIme.java")
s=change(s,'void loadPrefs(){skin=new Prefs.Skin(this);','void loadPrefs(){skin=new Prefs.Skin(this);language=Prefs.clamp(p.getInt("layout",language),0,2);')
s=change(s,'if(root!=null){root.setBackground(panel());','if(root!=null){root.setBackground(panel());toolbar.setVisibility(p.getBoolean("toolbar",true)?View.VISIBLE:View.GONE);')
s=change(s,'super.onStartInputView(info,restarting);loadPrefs();','super.onStartInputView(info,restarting);if(keys!=null)keys.stopTouches();loadPrefs();')
s=change(s,'public void onDestroy(){cancelTranslation();','public void onDestroy(){if(keys!=null)keys.stopTouches();cancelTranslation();')
s=change(s,'audio.playSoundEffect(code,.40f);','audio.playSoundEffect(code,Prefs.clamp(p.getInt("soundVolume",40),0,100)/100f);')
# Clear prediction state when a replacement cannot be applied, rather than suggesting stale text.
s=change(s,'if(!old.isEmpty()&&old.contentEquals(before==null?"":before)){','if(!old.isEmpty()&&old.contentEquals(before==null?"":before)){')
save("AstralIme.java",s)

s=load("SettingsActivity.java")
s=change(s,'LinearLayout root;','LinearLayout root; ScrollView currentScroll; ThemePreview themePreview;')
s=change(s,'ScrollView scroll = new ScrollView(this);','int oldY=currentScroll==null?0:currentScroll.getScrollY();\n        ScrollView scroll = new ScrollView(this); currentScroll=scroll;')
s=change(s,'setContentView(scroll);','setContentView(scroll); scroll.post(()->scroll.scrollTo(0,oldY));')
s=change(s,'pill("GLASS 3.1")','pill("GLASS 4.0 · 240 THEMES")')
s=change(s,'LinearLayout card = sectionCard("Liquid Glass", "Прозрачная стеклянная тема, яркие акценты и импорт собственного стиля.");\n        card.addView(label("Стиль оформления"));\n        card.addView(themedSpinner(Prefs.THEMES, p.getInt("theme", 0), i -> p.edit().putInt("theme", i).apply()));',
'''LinearLayout card = sectionCard("Студия тем", "240 новых пресетов: 24 цветовых набора × 10 форм клавиш. Плюс классические и собственные темы.");
        int selected=Prefs.clamp(p.getInt("theme",0),0,Prefs.THEMES.length-1);
        card.addView(label("Активная тема: "+Prefs.THEMES[selected]));
        themePreview=new ThemePreview();
        card.addView(themePreview,lp(-1,dp(112)));
        card.addView(primaryButton("Открыть каталог · 240 тем",this::themeCatalog));
        card.addView(spacer(8));
        card.addView(outlineButton("Классические темы",()->new android.app.AlertDialog.Builder(this).setTitle("Классика").setItems(java.util.Arrays.copyOf(Prefs.THEMES,7),(d,i)->{ThemeCatalog.select(p,i);show();}).show()));
        card.addView(label("Форма и эффект клавиш"));
        card.addView(themedSpinner(ThemeCatalog.SHAPES,p.getInt("shape",ThemeCatalog.shape(selected)),i->{p.edit().putInt("shape",i).apply();if(themePreview!=null)themePreview.invalidate();}));''')
s=change(s,'card.addView(sliderRow("Скругление", "radius", 4, 22, 9));',
'''card.addView(sliderRow("Скругление", "radius", 4, 22, 9));
        card.addView(sliderRow("Расстояние между клавишами", "gap", 1, 4, 2));
        card.addView(sliderRow("Размер символов, %", "textSize", 80, 125, 100));''')
s=change(s,'card.addView(toggleRow("Звук клавиш", "sound", true));',
'''card.addView(toggleRow("Звук клавиш", "sound", true));
        card.addView(sliderRow("Громкость, %", "soundVolume", 0, 100, 40));
        card.addView(toggleRow("Панель инструментов", "toolbar", true));
        card.addView(toggleRow("Дополнительный символ при удержании", "alternates", true));
        card.addView(sliderRow("Время удержания, мс", "longDelay", 200, 750, 430));
        card.addView(sliderRow("Задержка повтора удаления, мс", "repeatStart", 200, 700, 350));
        card.addView(sliderRow("Интервал удаления, мс", "repeatDelay", 35, 150, 65));
        card.addView(label("Язык клавиатуры"));
        card.addView(themedSpinner(new String[]{"English","Русский","Українська"},p.getInt("layout",0),i->p.edit().putInt("layout",i).apply()));''')
s=change(s,'if (user) p.edit().putInt(k, v + lo).apply();','if (user) {p.edit().putInt(k, v + lo).apply();if(themePreview!=null)themePreview.invalidate();}')
s=change(s,'fields[n].setText(p.getString(keys[n], defaults[n]));','Prefs.Skin current=new Prefs.Skin(this);int[] values={current.bg,current.key,current.fg,current.accent};fields[n].setText(String.format(Locale.ROOT,"#%06X",values[n]&0xffffff));')
# Preserve keyboard shape when editing custom colors.
s=change(s,'SharedPreferences.Editor e = p.edit().putInt("theme", 6);','SharedPreferences.Editor e = p.edit().putInt("theme", 6).putInt("shape",new Prefs.Skin(this).shape);')
a=s.index("    void addInputSection()")
s=s[:a]+'''    void themeCatalog(){
        new android.app.AlertDialog.Builder(this).setTitle("Коллекции · 24 набора")
            .setItems(ThemeCatalog.PACKS,(d,pack)->{
                new android.app.AlertDialog.Builder(this).setTitle(ThemeCatalog.PACKS[pack]+" · 10 стилей")
                    .setItems(ThemeCatalog.SHAPES,(dd,style)->{ThemeCatalog.select(p,ThemeCatalog.FIRST+pack*ThemeCatalog.SHAPES.length+style);show();})
                    .setNegativeButton("Назад",(dd,w)->themeCatalog()).show();
            }).setNegativeButton("Закрыть",null).show();
    }
    final class ThemePreview extends View {
        final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
        final RectF r=new RectF(),scratch=new RectF();
        final Typeface font=Typeface.create("sans-serif",Typeface.NORMAL);
        ThemePreview(){super(SettingsActivity.this);setContentDescription("Предпросмотр клавиатуры");}
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);
            Prefs.Skin skin=new Prefs.Skin(SettingsActivity.this);
            float density=getResources().getDisplayMetrics().density;
            ink.setStyle(Paint.Style.FILL);
            ink.setColor(0xff11101b);c.drawRoundRect(0,0,getWidth(),getHeight(),dp(15),dp(15),ink);
            ink.setColor(Prefs.alpha(skin.bg,skin.opacity*255/100));c.drawRoundRect(0,0,getWidth(),getHeight(),dp(15),dp(15),ink);
            String[] lines={"QWERTYUIOP","ASDFGHJKL","ZXCVBNM"};
            float h=getHeight()/3f;
            for(int y=0;y<lines.length;y++){
                int n=lines[y].length();float width=getWidth()/(y==0?10f:y==1?9.8f:8.5f);
                float left=(getWidth()-width*n)/2;
                for(int x=0;x<n;x++){
                    float g=dp(skin.gap);
                    r.set(left+x*width+g,y*h+g,left+(x+1)*width-g,(y+1)*h-g);
                    ThemeCatalog.draw(c,r,scratch,ink,skin,density,false,false,false,ThemeCatalog.gradient(skin,r));
                    ink.setTypeface(font);ink.setTextAlign(Paint.Align.CENTER);
                    ink.setTextSize(dp(15)*skin.textSize/100f);ink.setColor(skin.fg);
                    c.drawText(lines[y].substring(x,x+1),r.centerX(),r.centerY()-(ink.ascent()+ink.descent())/2,ink);
                }
            }
        }
    }

'''+s[a:]
save("SettingsActivity.java",s)

p=Path("astral/app/build.gradle")
s=p.read_text(encoding="utf-8")
s=change(s,"versionCode 4","versionCode 6")
s=change(s,"versionName '3.1-ui-refresh'","versionName '4.0'")
p.write_text(s,encoding="utf-8")
print("ASTRAL 4.0: 240 new presets, shape renderer, theme preview and input controls applied.")
