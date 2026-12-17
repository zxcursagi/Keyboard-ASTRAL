package com.astral.keyboard.v3;

import android.app.Activity;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.json.JSONObject;

public class SettingsActivity extends Activity {
    LinearLayout root; ScrollView currentScroll; ThemePreview themePreview;
    SharedPreferences p; int tab;
    final int IMPORT = 10, EXPORT = 11, FONT = 12;

    int dp(float n) { return Math.round(n * getResources().getDisplayMetrics().density); }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        p = Prefs.get(this); tab=b==null?getIntent().getIntExtra("tab",0):b.getInt("tab");
        show();
    }

    void show() {
        int oldY=currentScroll==null?0:currentScroll.getScrollY();
        ScrollView scroll = new ScrollView(this); currentScroll=scroll;
        scroll.setFillViewport(true);
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(1);
        wrap.setPadding(dp(16), dp(18), dp(16), dp(28));
        wrap.setBackground(backgroundGradient());
        scroll.addView(wrap, new ScrollView.LayoutParams(-1, -2));

        root = wrap;
        themePreview=null;
        TextView brand=label("✦    A S T R A L     /     6.0");
        brand.setTextColor(0xffcebfff);
        brand.setTextSize(17);
        root.addView(brand);
        LinearLayout tabs=new LinearLayout(this);
        String[] pages={"Старт","Стиль","Ввод","Ещё","Island"};
        for(int i=0;i<pages.length;i++){
            int n=i;
            TextView v=label(pages[i]);v.setPadding(0,0,0,0);v.setGravity(Gravity.CENTER);v.setTextSize(13);
            v.setTextColor(i==tab?0xff171026:0xffd2cce8);
            v.setBackground(panelDrawable(i==tab?0xffc8baff:0x11ffffff,0x22ffffff));
            v.setOnClickListener(z->{tab=n;currentScroll=null;show();});
            LinearLayout.LayoutParams cell=new LinearLayout.LayoutParams(0,dp(44),1);
            cell.setMargins(dp(2),0,dp(2),0);tabs.addView(v,cell);
        }
        root.addView(tabs);
        if(tab==0){
        root.addView(heroCard());

        EditText test = new EditText(this);
        test.setHint("Проверь скорость ввода здесь…");
        test.setTextColor(0xFFF7F4FF);
        test.setHintTextColor(0x99F7F4FF);
        test.setBackground(panelDrawable(0x44FFFFFF, 0x66C9B2FF));
        test.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams testLp = lp(-1, -2);
        testLp.topMargin = dp(10);
        root.addView(test, testLp);

        LinearLayout shortcuts=new LinearLayout(this);
        shortcuts.addView(secondaryButton("✧  Gemini",()->{tab=3;currentScroll=null;show();}),new LinearLayout.LayoutParams(0,dp(52),1));
        shortcuts.addView(secondaryButton("●  Island",()->{tab=4;currentScroll=null;show();}),new LinearLayout.LayoutParams(0,dp(52),1));
        root.addView(spacer(12));root.addView(shortcuts);
        addConnectionSection();
        LinearLayout guide=sectionCard("Быстрые действия","✦   Фразы, дата и время\n✎   Редактирование выделенного текста\n◐   Стили и режим одной руки\n⇄   Перевод     ▣   Вставка из буфера");
        guide.addView(info("Проведи по пробелу для движения курсора. Зажми букву с маленьким символом, чтобы сразу вставить его."));
        root.addView(guide);
        } else if(tab==1){addThemeSection();profiles();}
        else if(tab==2){addInputSection();}
        else if(tab==4){islandSettings();}
        else {phrases();addEmojiSection();addTranslatorSection();}
        addFooter();

        if(android.os.Build.VERSION.SDK_INT>=35)scroll.setOnApplyWindowInsetsListener((v,in)->{
            android.graphics.Insets a=in.getInsets(android.view.WindowInsets.Type.systemBars()|android.view.WindowInsets.Type.displayCutout());
            v.setPadding(a.left,a.top,a.right,a.bottom);return in;});
        setContentView(scroll); scroll.post(()->scroll.scrollTo(0,oldY));
    }

    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putInt("tab",tab);}
    View heroCard(){
        Prefs.Skin skin=new Prefs.Skin(this);
        LinearLayout c=sectionCard("ASTRAL Keyboard",Prefs.THEMES[p.getInt("theme",0)]+"   ·   "+Studio.FONTS[skin.font]+"   ·   @cursagi");
        themePreview=new ThemePreview();
        c.addView(themePreview,lp(-1,dp(132)));
        c.addView(spacer(10));
        c.addView(primaryButton("Настроить оформление",()->{tab=1;currentScroll=null;show();}));
        return c;
    }
    boolean awaiting;
    void enableIsland(){
        if(!Settings.canDrawOverlays(this)){
            awaiting=true;
            try{startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,android.net.Uri.parse("package:"+getPackageName())));}
            catch(RuntimeException e){awaiting=false;toast("Разреши показ поверх приложений в настройках Android");}
            return;
        }
        try{
            p.edit().putBoolean("island",true).apply();
            startForegroundService(new Intent(this,Island.class));
            if(android.os.Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},88);
        }catch(RuntimeException e){p.edit().putBoolean("island",false).apply();toast("Система запретила запуск службы");}
        show();
    }
    @Override protected void onResume(){
        super.onResume();
        if(awaiting){awaiting=false;if(Settings.canDrawOverlays(this))enableIsland();else toast("Без разрешения островок выключен");}
    }
    void islandSettings(){
        LinearLayout c=sectionCard("ASTRAL Island","Нажми на капсулу, чтобы раскрыть управление плеером, громкостью и таймером. Долгое нажатие выключает островок.");
        TextView sample=label("   ♫    •    85%   ");sample.setGravity(Gravity.CENTER);sample.setBackground(panelDrawable(0xff050508,0x665c51a9));
        c.addView(sample,new LinearLayout.LayoutParams(-1,dp(46)));
        c.addView(info("Показывается над приложениями после разблокировки. Содержимое уведомлений не читается. Таймер визуальный и работает, пока служба активна."));
        c.addView(toggleRow("Запуск после перезагрузки","autoBoot",true));
        c.addView(sliderRow("Отступ сверху, dp","offset",0,130,6));
        c.addView(spacer(10));
        c.addView(primaryButton(p.getBoolean("island",false)?"Применить и запустить":"Включить островок",this::enableIsland));
        c.addView(spacer(8));
        c.addView(outlineButton("Выключить",()->{p.edit().putBoolean("island",false).apply();stopService(new Intent(this,Island.class));show();}));
        root.addView(c);
    }
    void phrases(){
        LinearLayout ai=sectionCard("✧  Gemini Nano","Нажми ✧ AI на панели клавиатуры. Введи запрос или добавь выделенный текст. Кнопка «Вставить» перенесёт ответ в приложение. Закрытие вкладки очищает диалог.");
        ai.addView(info("Нужен телефон с поддержкой Gemini Nano. На остальных устройствах кнопка ↗ открывает установленное приложение Gemini без передачи запроса."));
        ai.addView(toggleRow("Показывать панель инструментов","toolbar",true));
        root.addView(ai);
        LinearLayout c=sectionCard("Быстрые фразы","По одной фразе в строке, до 24 штук. Хранятся на телефоне. Не добавляй пароли и коды.");
        EditText edit=new EditText(this);
        edit.setText(p.getString("phrases",Studio.DEFAULT));
        edit.setMinLines(4);edit.setMaxLines(10);edit.setGravity(Gravity.TOP);
        edit.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(2400)});
        c.addView(edit);
        c.addView(primaryButton("Сохранить фразы",()->{
            String lines=edit.getText().toString().trim();
            if(lines.split("\n").length>24){toast("Оставь до 24 строк");return;}
            p.edit().putString("phrases",lines).apply();toast("Сохранено. Нажми ✦ на клавиатуре");
        }));
        root.addView(c);
    }
    void profiles(){
        LinearLayout c=sectionCard("Мои стили","Сохрани цвета, форму, размеры и шрифт. Сменить стиль можно через ◐ на клавиатуре.");
        for(int i=1;i<=3;i++){
            int slot=i;String k="slot"+i;
            LinearLayout line=new LinearLayout(this);
            Button use=outlineButton("Стиль "+i,()->{
                try{Prefs.importTheme(this,new JSONObject(p.getString(k,"")));show();}
                catch(Exception e){toast("Стиль недоступен");}
            });
            use.setEnabled(p.contains(k));use.setAlpha(p.contains(k)?1f:.42f);
            line.addView(use,new LinearLayout.LayoutParams(0,dp(50),1));
            Runnable save=()->{
                try{p.edit().putString(k,Prefs.exportTheme(this).toString()).apply();show();toast("Сохранён стиль "+slot);}
                catch(Exception e){toast("Не удалось сохранить");}
            };
            line.addView(secondaryButton(p.contains(k)?"Заменить":"Сохранить",()->{
                if(!p.contains(k))save.run();
                else new android.app.AlertDialog.Builder(this).setMessage("Заменить стиль "+slot+" текущим оформлением?").setPositiveButton("Заменить",(d,w)->save.run()).setNegativeButton("Отмена",null).show();
            }),new LinearLayout.LayoutParams(0,dp(50),1));
            c.addView(line);c.addView(spacer(6));
        }
        root.addView(c);
    }
    void swatches(LinearLayout card){
        HorizontalScrollView list=new HorizontalScrollView(this);
        LinearLayout row=new LinearLayout(this);
        for(int i=0;i<ThemeCatalog.COLORS.length;i++){
            int pack=i;int[] colors=ThemeCatalog.COLORS[i];
            TextView tile=new TextView(this);
            tile.setText("Aa  ✦\n"+ThemeCatalog.PACKS[i]);
            tile.setGravity(Gravity.CENTER);tile.setTextColor(colors[2]);tile.setTextSize(14);
            GradientDrawable bg=buttonDrawable(new int[]{colors[0],colors[1]});
            bg.setStroke(dp(1),colors[3]);tile.setBackground(bg);
            tile.setOnClickListener(v->{
                int style=new Prefs.Skin(this).shape;
                p.edit().putInt("theme",ThemeCatalog.FIRST+pack*10+style).apply();show();
            });
            LinearLayout.LayoutParams box=lp(dp(110),dp(66));box.rightMargin=dp(8);row.addView(tile,box);
        }
        list.addView(row);card.addView(spacer(10));card.addView(list);card.addView(spacer(10));
    }
    void addConnectionSection() {
        LinearLayout card = sectionCard("Подключение", "Красивый стартовый экран и быстрый доступ к включению клавиатуры.");
        card.addView(primaryButton("Включить клавиатуру", () -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))));
        card.addView(spacer(8));
        card.addView(accentButton("Выбрать ASTRAL Keyboard", () -> ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker()));
        root.addView(card);
    }

    void addThemeSection() {
        LinearLayout card = sectionCard("Студия тем", "Листай палитры и нажми на образец. Размеры и форма клавиш сохранятся.");
        int selected=Prefs.clamp(p.getInt("theme",0),0,Prefs.THEMES.length-1);
        card.addView(label("Активная тема: "+Prefs.THEMES[selected]));
        themePreview=new ThemePreview();
        card.addView(themePreview,lp(-1,dp(112)));
        swatches(card);
        card.addView(label("Живой фон"));
        card.addView(themedSpinner(new String[]{"Статичный","Северное сияние","Звёздная пыль","Волны"},p.getInt("motion",1),i->{p.edit().putInt("motion",i).apply();if(themePreview!=null)themePreview.invalidate();}));
        card.addView(sliderRow("Скорость эффекта","speed",1,10,4));
        card.addView(toggleRow("Блики на клавишах","shine",true));
        card.addView(toggleRow("Сжатие при касании","squeeze",true));
        card.addView(label("Шрифт клавиш"));
        card.addView(themedSpinner(Studio.FONTS,p.getInt("font",1),i->{p.edit().putInt("font",i).apply();if(themePreview!=null)themePreview.invalidate();}));
        card.addView(toggleRow("Акцент на Enter","highlight",true));
        card.addView(toggleRow("Подписи для удержания","hints",true));
        card.addView(spacer(8));
        card.addView(primaryButton("Открыть каталог · 240 тем",this::themeCatalog));
        card.addView(spacer(8));
        card.addView(outlineButton("Классические темы",()->new android.app.AlertDialog.Builder(this).setTitle("Классика").setItems(java.util.Arrays.copyOf(Prefs.THEMES,7),(d,i)->{ThemeCatalog.select(p,i);show();}).show()));
        card.addView(label("Форма и эффект клавиш"));
        card.addView(themedSpinner(ThemeCatalog.SHAPES,p.getInt("shape",ThemeCatalog.shape(selected)),i->{p.edit().putInt("shape",i).apply();if(themePreview!=null)themePreview.invalidate();}));
        card.addView(sliderRow("Прозрачность панели", "opacity", 20, 100, 78));
        card.addView(sliderRow("Прозрачность клавиш", "keyOpacity", 25, 100, 78));
        card.addView(sliderRow("Высота клавиши", "height", 40, 66, 50));
        card.addView(sliderRow("Скругление", "radius", 4, 22, 9));
        card.addView(sliderRow("Расстояние между клавишами", "gap", 1, 4, 2));
        card.addView(sliderRow("Размер символов, %", "textSize", 80, 125, 100));
        card.addView(toggleRow("Размытие, если поддерживается системой", "blur", false));
        card.addView(toggleRow("Превью нажатой клавиши", "preview", true));
        card.addView(spacer(6));
        card.addView(outlineButton("Настроить собственные цвета", this::customColors));
        card.addView(spacer(8));
        card.addView(secondaryButton("Импорт темы JSON", () -> pick(IMPORT, "application/json")));
        card.addView(spacer(8));
        card.addView(secondaryButton("Экспорт темы JSON", () -> {
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.setType("application/json");
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.putExtra(Intent.EXTRA_TITLE, "astral-theme.json");
            startActivityForResult(i, EXPORT);
        }));
        root.addView(card);
    }

    void themeCatalog(){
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
            Motion.draw(this,c,skin);
            String[] lines=GlassKeys.LETTERS[Prefs.clamp(p.getInt("layout",0),0,2)];
            float h=getHeight()/3f;
            for(int y=0;y<lines.length;y++){
                int n=lines[y].length();float width=getWidth()/(n+y*.65f);
                float left=(getWidth()-width*n)/2;
                for(int x=0;x<n;x++){
                    float g=dp(skin.gap);
                    r.set(left+x*width+g,y*h+g,left+(x+1)*width-g,(y+1)*h-g);
                    ThemeCatalog.draw(c,r,scratch,ink,skin,density,false,false,false,ThemeCatalog.gradient(skin,r));
                    ink.setTypeface(Studio.font(skin.font));ink.setTextAlign(Paint.Align.CENTER);
                    ink.setTextSize(dp(15)*skin.textSize/100f);ink.setColor(skin.fg);
                    c.drawText(lines[y].substring(x,x+1),r.centerX(),r.centerY()-(ink.ascent()+ink.descent())/2,ink);
                }
            }
        }
    }

    void addInputSection() {
        LinearLayout card = sectionCard("Ввод", "Настрой расположение, отклик и поведение клавиш.");
        card.addView(label("Положение клавиатуры"));
        card.addView(themedSpinner(new String[]{"Вся ширина","Для левой руки","Для правой руки"},p.getInt("side",0),i->p.edit().putInt("side",i).apply()));
        card.addView(toggleRow("Звук клавиш", "sound", true));
        card.addView(sliderRow("Громкость, %", "soundVolume", 0, 100, 40));
        card.addView(toggleRow("Панель инструментов", "toolbar", true));
        card.addView(toggleRow("Дополнительный символ при удержании", "alternates", true));
        card.addView(sliderRow("Время удержания, мс", "longDelay", 200, 750, 430));
        card.addView(sliderRow("Задержка повтора удаления, мс", "repeatStart", 200, 700, 350));
        card.addView(sliderRow("Интервал удаления, мс", "repeatDelay", 35, 150, 65));
        card.addView(label("Язык клавиатуры"));
        card.addView(themedSpinner(new String[]{"English","Русский","Українська"},p.getInt("layout",0),i->p.edit().putInt("layout",i).apply()));
        card.addView(toggleRow("Вибрация", "haptic", false));
        card.addView(toggleRow("Автозаглавная буква", "caps", true));
        card.addView(toggleRow("Подсказки слов", "suggest", true));
        card.addView(toggleRow("Исправлять частые опечатки", "correct", false));
        card.addView(toggleRow("Двойной пробел = точка", "period", true));
        card.addView(toggleRow("Числовой ряд", "numbers", false));
        card.addView(toggleRow("Удержание пробела: курсор", "cursor", true));
        root.addView(card);
    }

    void addEmojiSection() {
        LinearLayout card = sectionCard("Emoji", "Панель смайликов в стиле iPhone по раскладке ощущений и категориям.");
        card.addView(info("Вставляются стандартные Unicode emoji. Для максимально близкого внешнего вида можно импортировать собственный лицензированный emoji‑шрифт TTF/OTF."));
        card.addView(secondaryButton("Импорт собственного emoji‑шрифта", () -> pick(FONT, "*/*")));
        card.addView(spacer(8));
        card.addView(outlineButton("Вернуть системные emoji", () -> {
            new File(getFilesDir(), "emoji.font").delete();
            p.edit().putLong("fontVersion", System.currentTimeMillis()).apply();
            toast("Шрифт сброшен");
        }));
        root.addView(card);
    }

    void addTranslatorSection() {
        LinearLayout card = sectionCard("Переводчик", "Перевод внутри клавиатуры без лишней навигации.");
        String[] names = new String[Prefs.LANGS.length];
        for (int i = 0; i < names.length; i++) {
            names[i] = Locale.forLanguageTag(Prefs.LANGS[i]).getDisplayLanguage(new Locale("ru")) + " (" + Prefs.LANGS[i] + ")";
        }
        card.addView(label("С языка"));
        card.addView(themedSpinner(names, index(p.getString("source", "ru")), i -> p.edit().putString("source", Prefs.LANGS[i]).apply()));
        card.addView(label("На язык"));
        card.addView(themedSpinner(names, index(p.getString("target", "en")), i -> p.edit().putString("target", Prefs.LANGS[i]).apply()));
        card.addView(info("Выдели текст, нажми ⇄, проверь перевод и нажми «Вставить». Для паролей перевод и подсказки отключены."));
        root.addView(card);
    }

    void addFooter() {
        TextView foot = new TextView(this);
        foot.setText("ASTRAL Keyboard хранит стили локально, без рекламы, истории набора и аналитики.");
        foot.setTextColor(0x99EEE6FF);
        foot.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        foot.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = lp(-1, -2);
        lp.topMargin = dp(16);
        root.addView(foot, lp);
    }

    int index(String v) { for (int i = 0; i < Prefs.LANGS.length; i++) if (Prefs.LANGS[i].equals(v)) return i; return 0; }

    LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(1);
        c.setBackground(panelDrawable(0xd8191927, 0x29d3caff));
        LinearLayout.LayoutParams lp = lp(-1, -2);
        lp.topMargin = dp(14);
        c.setLayoutParams(lp);
        return c;
    }

    LinearLayout sectionCard(String title, String desc) {
        LinearLayout c = card();
        c.setPadding(dp(16), dp(16), dp(16), dp(16));
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(0xFFF7F4FF);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        c.addView(t);
        TextView d = new TextView(this);
        d.setText(desc);
        d.setTextColor(0xA6E8DEFF);
        d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        LinearLayout.LayoutParams dlp = lp(-1, -2);
        dlp.bottomMargin = dp(10);
        c.addView(d, dlp);
        return c;
    }

    TextView label(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(0xDDF7F4FF);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = lp(-1, -2);
        lp.topMargin = dp(8);
        t.setLayoutParams(lp);
        return t;
    }

    TextView info(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(0xB3F2ECFF);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        t.setLineSpacing(0, 1.08f);
        LinearLayout.LayoutParams lp = lp(-1, -2);
        lp.bottomMargin = dp(10);
        t.setLayoutParams(lp);
        return t;
    }

    View spacer(int h) {
        Space s = new Space(this);
        s.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(h)));
        return s;
    }

    TextView pill(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(0xFFFDFBFF);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(dp(14), dp(8), dp(14), dp(8));
        t.setBackground(buttonDrawable(new int[]{0xE1C4ADFF, 0xE160D0FF, 0xE14D7CFF}));
        return t;
    }

    Button primaryButton(String s, Runnable r) { return buttonBase(s, r, new int[]{0xE19E83FF, 0xE16C8BFF}); }
    Button accentButton(String s, Runnable r) { return buttonBase(s, r, new int[]{0xE15FD0FF, 0xE1998BFF}); }
    Button secondaryButton(String s, Runnable r) { return buttonBase(s, r, new int[]{0xA33D3558, 0xA34A436C}); }
    Button outlineButton(String s, Runnable r) {
        Button b = buttonBase(s, r, null);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(0x22FFFFFF);
        gd.setCornerRadius(dp(16));
        gd.setStroke(dp(1), 0x77D3BEFF);
        b.setBackground(gd);
        return b;
    }

    Button buttonBase(String s, Runnable r, int[] colors) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextColor(0xFFFFFFFF);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setMinHeight(dp(50));
        b.setPadding(dp(16), dp(12), dp(16), dp(12));
        if (colors != null) b.setBackground(buttonDrawable(colors));
        b.setOnClickListener(v -> r.run());
        b.setTransformationMethod(null);
        return b;
    }

    View toggleRow(String s, String key, boolean def) {
        Switch w = new Switch(this);
        w.setText(s);
        w.setTextColor(0xFFF7F4FF);
        w.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        w.setTypeface(Typeface.DEFAULT_BOLD);
        w.setChecked(p.getBoolean(key, def));
        w.setPadding(dp(12), dp(10), dp(12), dp(10));
        w.setBackground(panelDrawable(0x18FFFFFF, 0x33C2ABFF));
        LinearLayout.LayoutParams lp = lp(-1, -2);
        lp.topMargin = dp(8);
        w.setLayoutParams(lp);
        w.setOnCheckedChangeListener((v, x) -> p.edit().putBoolean(key, x).apply());
        return w;
    }

    View sliderRow(String s, String k, int lo, int hi, int def) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(1);
        box.setPadding(dp(12), dp(10), dp(12), dp(10));
        box.setBackground(panelDrawable(0x18FFFFFF, 0x33C2ABFF));
        LinearLayout.LayoutParams lp = lp(-1, -2);
        lp.topMargin = dp(8);
        box.setLayoutParams(lp);

        TextView label = new TextView(this);
        label.setText(s + ": " + p.getInt(k, def));
        label.setTextColor(0xFFF7F4FF);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(label);

        SeekBar bar = new SeekBar(this);
        bar.setMax(hi - lo);
        bar.setProgress(Prefs.clamp(p.getInt(k, def), lo, hi) - lo);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int v, boolean user) {
                label.setText(s + ": " + (v + lo));
                if (user) {p.edit().putInt(k, v + lo).apply();if(themePreview!=null)themePreview.invalidate();}
            }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) {}
        });
        box.addView(bar);
        return box;
    }

    interface Select { void set(int i); }

    Spinner themedSpinner(String[] a, int current, Select f) {
        Spinner v = new Spinner(this);
        ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, a);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        v.setAdapter(ad);
        v.setSelection(Prefs.clamp(current, 0, a.length - 1));
        v.setBackground(panelDrawable(0x18FFFFFF, 0x33C2ABFF));
        v.setPadding(dp(10), dp(4), dp(10), dp(4));
        LinearLayout.LayoutParams lp = lp(-1, -2);
        lp.topMargin = dp(6);
        v.setLayoutParams(lp);
        v.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View x, int i, long id) { f.set(i); }
            public void onNothingSelected(AdapterView<?> p) {}
        });
        return v;
    }

    void customColors() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(1);
        form.setPadding(dp(20), dp(10), dp(20), 0);
        String[] keys = {"bg", "key", "fg", "accent"}, labels = {"Панель", "Клавиши", "Текст", "Акцент"}, defaults = {"#211C30", "#71677F", "#FAF8FF", "#C4ADFF"};
        EditText[] fields = new EditText[4];
        for (int n = 0; n < 4; n++) {
            TextView label = new TextView(this);
            label.setText(labels[n]);
            label.setTextColor(0xFFF7F4FF);
            label.setTypeface(Typeface.DEFAULT_BOLD);
            form.addView(label);
            fields[n] = new EditText(this);
            fields[n].setSingleLine();
            Prefs.Skin current=new Prefs.Skin(this);int[] values={current.bg,current.key,current.fg,current.accent};fields[n].setText(String.format(Locale.ROOT,"#%06X",values[n]&0xffffff));
            fields[n].setTextColor(0xFFF7F4FF);
            fields[n].setHintTextColor(0x99FFFFFF);
            fields[n].setBackground(panelDrawable(0x22FFFFFF, 0x55C4ADFF));
            fields[n].setPadding(dp(14), dp(10), dp(14), dp(10));
            form.addView(fields[n]);
        }
        new android.app.AlertDialog.Builder(this)
            .setTitle("HEX цвета")
            .setView(form)
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Сохранить", (d, w) -> {
                for (EditText f : fields) if (!f.getText().toString().matches("#[0-9a-fA-F]{6}")) { toast("Нужен формат #RRGGBB"); return; }
                SharedPreferences.Editor e = p.edit().putInt("theme", 6).putInt("shape",new Prefs.Skin(this).shape);
                for (int n = 0; n < 4; n++) e.putString(keys[n], fields[n].getText().toString());
                e.apply();
                show();
            }).show();
    }

    void pick(int request, String type) {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.setType(type);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(i, request);
    }

    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        try {
            if (request == EXPORT) {
                try (OutputStream o = getContentResolver().openOutputStream(data.getData())) {
                    o.write(Prefs.exportTheme(this).toString(2).getBytes(StandardCharsets.UTF_8));
                }
                toast("Тема экспортирована");
                return;
            }
            int limit = request == FONT ? 32 * 1024 * 1024 : 64 * 1024;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (InputStream in = getContentResolver().openInputStream(data.getData())) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) {
                    if (out.size() + n > limit) throw new IOException("Файл слишком большой");
                    out.write(buf, 0, n);
                }
            }
            if (request == IMPORT) {
                Prefs.importTheme(this, new JSONObject(new String(out.toByteArray(), StandardCharsets.UTF_8)));
                show();
                toast("Тема импортирована");
            } else if (request == FONT) {
                File tmp = new File(getFilesDir(), "emoji.tmp");
                try {
                    try (FileOutputStream f = new FileOutputStream(tmp)) { out.writeTo(f); }
                    Typeface.createFromFile(tmp);
                    if (!tmp.renameTo(new File(getFilesDir(), "emoji.font"))) throw new IOException("Не удалось сохранить шрифт");
                    p.edit().putLong("fontVersion", System.currentTimeMillis()).apply();
                    toast("Шрифт импортирован");
                } finally { tmp.delete(); }
            }
        } catch (Exception e) { toast("Ошибка: " + e.getMessage()); }
    }

    LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w, h); }

    GradientDrawable backgroundGradient() {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xff2a1f50, 0xff0c0b16, 0xff07070b});
        return g;
    }

    GradientDrawable panelDrawable(int fill, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(22));
        g.setStroke(dp(1), stroke);
        return g;
    }

    GradientDrawable buttonDrawable(int[] colors) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colors);
        g.setCornerRadius(dp(16));
        return g;
    }
}
