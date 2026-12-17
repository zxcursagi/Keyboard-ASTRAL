package com.astral.keyboard.v3;

import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.media.AudioManager;
import android.os.Build;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.nl.translate.*;
import java.util.*;

public class AstralIme extends InputMethodService {
    SharedPreferences p; Prefs.Skin skin; LinearLayout root,toolbar,suggestions,translation; GlassKeys keys; TextView status; Button insert;
    boolean sensitive, suggestionsOn, correctionOn, capsOn, periodOn, soundOn, hapticOn; int language=0; StringBuilder token=new StringBuilder(); long lastSpace=0; AudioManager audio;
    int generation=0; Translator translator; String translated="", originalSelection=""; InputConnection translateConnection; boolean fromSelection;
    static final String[][] WORDS={
        "the there their they them then this that thanks thank today tomorrow to too together hello hey how have has had happy help here good great going get give go got is it its in I you your you're yes yesterday we will would what when where why with was were who work world want welcome can could cool come see sorry sure some something time think take just like love let's lol nice no not now never need please people really right ready message morning night okay awesome always about again because best back fine friend".split(" "),
        "привет приветик пока пожалуйста спасибо хорошо хочу хочешь как когда куда какой конечно круто класс классно ладно люблю можно меня мне мы нет ничего нормально надо не очень ок отлично почему потом потому приветствую сейчас сегодня завтра вчера да давай думаю друг друзья доброе добрый вечер утро спокойной тебя тебе тоже так тогда что чтобы это этот если есть ещё уже хорошо буду будем будет просто понятно понимаю понимаю работа работает сделать сделай время очень".split(" "),
        "привіт привітик бувай дякую будь ласка добре гарно хочу хочеш як коли куди який звісно круто клас класно гаразд люблю можна мене мені ми ні нічого нормально треба не дуже ок чудово чому потім тому зараз сьогодні завтра вчора так давай думаю друг друзі добрий вечір ранок спокійної тебе тобі теж тоді що щоб це цей якщо є ще вже буду будемо буде просто зрозуміло робота працює зробити зроби час".split(" ")};
    static final Map<String,String> TYPOS=new HashMap<>(); static {TYPOS.put("teh","the");TYPOS.put("adn","and");TYPOS.put("recieve","receive");TYPOS.put("dont","don't");TYPOS.put("im","I'm");TYPOS.put("cant","can't");TYPOS.put("helo","hello");TYPOS.put("првиет","привет");TYPOS.put("спсаибо","спасибо");TYPOS.put("пожалуста","пожалуйста");TYPOS.put("првиіт","привіт");}
    int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    @Override public void onCreate(){super.onCreate();p=Prefs.get(this);audio=(AudioManager)getSystemService(AUDIO_SERVICE);language=Prefs.clamp(p.getInt("layout",0),0,2);}
    @Override public boolean onEvaluateFullscreenMode(){return false;}
    @Override public View onCreateInputView(){if(ai!=null)ai.close();skin=new Prefs.Skin(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(3),dp(3),dp(3),dp(3));root.setBackground(panel());toolbar=new LinearLayout(this);toolbar.setGravity(Gravity.CENTER_VERTICAL);root.addView(toolbar,new LinearLayout.LayoutParams(-1,dp(42)));
        tool("⚙",()->settings(0));
        tool("✦",()->tools.toggle(1));
        tool("✎",()->tools.toggle(2));
        tool("◐",()->tools.toggle(3));
        tool("⇄",()->{tools.close();translateSelected();});
        tool("▣",this::paste);
        tool("✧ AI",()->ai.toggle());
        tool("⌄",()->requestHideSelf(0));
        tools=new Tools(this);ai=new GeminiTab(this);
        suggestions=new LinearLayout(this);root.addView(suggestions,new LinearLayout.LayoutParams(-1,dp(34)));for(int n=0;n<3;n++){Button b=button("");b.setTextSize(15);b.setSingleLine();suggestions.addView(b,new LinearLayout.LayoutParams(0,-1,1));b.setOnClickListener(v->{String word=b.getText().toString();if(!word.isEmpty()&&!sensitive){if(token.length()==0&&word.length()==1)commit(word);else pickWord(word);}});}
        translation=new LinearLayout(this);translation.setOrientation(1);status=new TextView(this);status.setTextColor(skin.fg);status.setTextSize(13);status.setMaxLines(4);status.setPadding(dp(8),dp(4),dp(8),dp(4));translation.addView(status);LinearLayout actions=new LinearLayout(this);insert=button("Вставить перевод");insert.setEnabled(false);insert.setOnClickListener(v->insertTranslation());actions.addView(insert,new LinearLayout.LayoutParams(0,dp(36),1));Button close=button("Закрыть");close.setOnClickListener(v->cancelTranslation());actions.addView(close,new LinearLayout.LayoutParams(0,dp(36),1));translation.addView(actions);root.addView(translation);translation.setVisibility(View.GONE);
        keys=new GlassKeys(this);root.addView(keys,new LinearLayout.LayoutParams(-1,-2));loadPrefs();return root;}
    Tools tools; GeminiTab ai;
    void settings(int tab){
        startActivity(new Intent(this,SettingsActivity.class).putExtra("tab",tab).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP));
    }
    void styleBar(){
        String[] names={"Настройки","Фразы","Редактор","Стили и положение","Перевод","Вставить","Gemini","Скрыть"};
        for(int i=0;i<toolbar.getChildCount();i++){
            Button b=(Button)toolbar.getChildAt(i);
            b.setContentDescription(names[i]);if(i==6)b.setTextSize(13);
            boolean enabled=!sensitive||i==0||i>=7;
            b.setEnabled(enabled);b.setAlpha(enabled?1f:.35f);
            b.setTextColor(i==6?ThemeCatalog.pressedText(skin):i>0&&i<4?skin.accent:skin.fg);
            GradientDrawable bg=new GradientDrawable();
            bg.setCornerRadius(dp(18));
            bg.setColor(i==6?skin.accent:Prefs.alpha(skin.key,i>0&&i<4?135:55));
            b.setBackground(bg);
            LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)b.getLayoutParams();
            lp.setMargins(dp(2),dp(3),dp(2),dp(3));
        }
        int side=p.getInt("side",0);
        LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)keys.getLayoutParams();
        lp.width=side==0?-1:Math.min(getResources().getDisplayMetrics().widthPixels-dp(6),Math.max(dp(280),(int)(getResources().getDisplayMetrics().widthPixels*.82f)));
        lp.gravity=side==1?Gravity.LEFT:Gravity.RIGHT;
        keys.setLayoutParams(lp);
    }
    GradientDrawable panel(){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{Prefs.alpha(skin.bg,skin.opacity*255/100),Prefs.alpha(ThemeCatalog.blend(skin.bg,skin.accent,.14f),Math.max(60,skin.opacity*245/100)),Prefs.alpha(skin.bg,skin.opacity*255/100)});d.setCornerRadius(dp(18));d.setStroke(dp(1),Prefs.alpha(skin.accent,70));return d;}
    Button button(String label){Button b=new Button(this,null,android.R.attr.borderlessButtonStyle);b.setAllCaps(false);b.setText(label);b.setTextColor(skin.fg);b.setTextSize(18);b.setPadding(0,0,0,0);b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(0);b.setMinimumHeight(0);return b;}
    void tool(String label,Runnable action){Button b=button(label);toolbar.addView(b,new LinearLayout.LayoutParams(0,-1,1));b.setOnClickListener(v->action.run());}
    void loadPrefs(){skin=new Prefs.Skin(this);language=Prefs.clamp(p.getInt("layout",language),0,2);soundOn=p.getBoolean("sound",true);hapticOn=p.getBoolean("haptic",false);suggestionsOn=p.getBoolean("suggest",true);correctionOn=p.getBoolean("correct",false);capsOn=p.getBoolean("caps",true);periodOn=p.getBoolean("period",true);if(root!=null){root.setBackground(panel());toolbar.setVisibility(p.getBoolean("toolbar",true)?View.VISIBLE:View.GONE);for(int i=0;i<toolbar.getChildCount();i++)((Button)toolbar.getChildAt(i)).setTextColor(skin.fg);for(int i=0;i<suggestions.getChildCount();i++)((Button)suggestions.getChildAt(i)).setTextColor(skin.fg);status.setTextColor(skin.fg);insert.setTextColor(skin.fg);tools.close();styleBar();keys.reload();keys.requestLayout();refreshSuggestions();}if(getWindow()!=null&&getWindow().getWindow()!=null){Window w=getWindow().getWindow();w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));w.setDimAmount(0);w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);if(Build.VERSION.SDK_INT>=31){try{w.setBackgroundBlurRadius(p.getBoolean("blur",false)?dp(18):0);}catch(RuntimeException ignored){}}}}
    @Override public void onStartInput(EditorInfo info,boolean restarting){if(ai!=null)ai.close();super.onStartInput(info,restarting);if(tools!=null)tools.close();cancelTranslation();token.setLength(0);lastSpace=0;int cls=info==null?0:info.inputType&InputType.TYPE_MASK_CLASS;int variant=info==null?0:info.inputType&InputType.TYPE_MASK_VARIATION;sensitive=info==null||cls==InputType.TYPE_NULL||(cls==InputType.TYPE_CLASS_TEXT&&(variant==InputType.TYPE_TEXT_VARIATION_PASSWORD||variant==InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD||variant==InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD))||(cls==InputType.TYPE_CLASS_NUMBER&&variant==InputType.TYPE_NUMBER_VARIATION_PASSWORD)||(info!=null&&(info.imeOptions&EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING)!=0);}
    @Override public void onStartInputView(EditorInfo info,boolean restarting){if(ai!=null)ai.close();super.onStartInputView(info,restarting);if(keys!=null)keys.stopTouches();loadPrefs();if(keys!=null){keys.mode=(info!=null&&((info.inputType&InputType.TYPE_MASK_CLASS)==InputType.TYPE_CLASS_NUMBER||(info.inputType&InputType.TYPE_MASK_CLASS)==InputType.TYPE_CLASS_PHONE))?1:0;keys.shift=capsOn&&!sensitive&&getCurrentInputConnection()!=null&&getCurrentInputConnection().getCursorCapsMode(InputType.TYPE_TEXT_FLAG_CAP_SENTENCES)!=0;keys.lock=false;keys.layoutKeys();}refreshSuggestions();}
    @Override public void onFinishInputView(boolean finishing){if(keys!=null)keys.stopTouches();cancelTranslation();if(ai!=null)ai.close();super.onFinishInputView(finishing);}
    @Override public void onFinishInput(){cancelTranslation();token.setLength(0);if(ai!=null)ai.close();super.onFinishInput();}
    @Override public void onDestroy(){if(keys!=null)keys.stopTouches();cancelTranslation();if(ai!=null)ai.close();super.onDestroy();}
    void feedback(int code){if(soundOn&&audio!=null)audio.playSoundEffect(code,Prefs.clamp(p.getInt("soundVolume",40),0,100)/100f);if(hapticOn&&keys!=null)keys.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);}
    void commit(String s){if(ai!=null&&ai.open){ai.append(s);return;}InputConnection c=getCurrentInputConnection();if(c==null)return;c.commitText(s,1);if(!sensitive){if(s.codePoints().allMatch(Character::isLetter)&&token.length()+s.length()<48)token.append(s);else token.setLength(0);}lastSpace=0;refreshSuggestions();}
    void space(){if(ai!=null&&ai.open){ai.append(" ");return;}InputConnection c=getCurrentInputConnection();if(c==null)return;long now=android.os.SystemClock.uptimeMillis();if(!sensitive&&periodOn&&lastSpace>0&&now-lastSpace<400){CharSequence prev=c.getTextBeforeCursor(2,0);if(prev!=null&&prev.length()==2&&Character.isLetterOrDigit(prev.charAt(0))&&prev.charAt(1)==' '){c.beginBatchEdit();try{c.deleteSurroundingText(1,0);c.commitText(". ",1);}finally{c.endBatchEdit();}lastSpace=0;token.setLength(0);if(capsOn&&keys.mode==0&&!keys.lock){keys.shift=true;keys.layoutKeys();}refreshSuggestions();return;}}if(!sensitive&&correctionOn&&token.length()>0){String fix=TYPOS.get(token.toString().toLowerCase(Locale.ROOT));if(fix!=null)replaceToken(fix);}c.commitText(" ",1);token.setLength(0);lastSpace=now;refreshSuggestions();}
    void replaceToken(String word){InputConnection c=getCurrentInputConnection();if(c==null)return;String old=token.toString();CharSequence before=c.getTextBeforeCursor(old.length(),0);if(!old.isEmpty()&&old.contentEquals(before==null?"":before)){if(Character.isUpperCase(old.charAt(0)))word=word.substring(0,1).toUpperCase(Locale.ROOT)+word.substring(1);c.beginBatchEdit();try{c.deleteSurroundingText(old.length(),0);c.commitText(word,1);}finally{c.endBatchEdit();}token.setLength(0);}}
    void pickWord(String word){String old=token.toString();if(old.isEmpty())return;replaceToken(word);if(token.length()==0)space();}
    void backspace(){if(ai!=null&&ai.open){ai.erase();return;}InputConnection c=getCurrentInputConnection();if(c==null)return;CharSequence sel=c.getSelectedText(0);if(sel!=null&&sel.length()>0)c.commitText("",1);else if(sensitive){c.deleteSurroundingTextInCodePoints(1,0);}else{CharSequence before=c.getTextBeforeCursor(64,0);if(before!=null&&before.length()>0){android.icu.text.BreakIterator bi=android.icu.text.BreakIterator.getCharacterInstance();bi.setText(before.toString());int cut=bi.preceding(before.length());if(cut!=android.icu.text.BreakIterator.DONE)c.deleteSurroundingText(before.length()-cut,0);else c.deleteSurroundingTextInCodePoints(1,0);}else c.deleteSurroundingTextInCodePoints(1,0);}if(token.length()>0)token.deleteCharAt(token.length()-1);lastSpace=0;refreshSuggestions();}
    void enter(){if(ai!=null&&ai.open){ai.ask(false);return;}InputConnection c=getCurrentInputConnection();if(c==null)return;EditorInfo e=getCurrentInputEditorInfo();int action=e==null?0:e.imeOptions&EditorInfo.IME_MASK_ACTION;if(e!=null&&(e.imeOptions&EditorInfo.IME_FLAG_NO_ENTER_ACTION)==0&&action!=EditorInfo.IME_ACTION_NONE&&action!=EditorInfo.IME_ACTION_UNSPECIFIED)c.performEditorAction(action);else c.commitText("\n",1);token.setLength(0);lastSpace=0;refreshSuggestions();}
    String enterLabel(){EditorInfo e=getCurrentInputEditorInfo();if(e==null||(e.imeOptions&EditorInfo.IME_FLAG_NO_ENTER_ACTION)!=0)return "↵";switch(e.imeOptions&EditorInfo.IME_MASK_ACTION){case EditorInfo.IME_ACTION_SEARCH:return "Поиск";case EditorInfo.IME_ACTION_SEND:return "Отпр.";case EditorInfo.IME_ACTION_DONE:return "Готово";case EditorInfo.IME_ACTION_NEXT:return "Далее";default:return "↵";}}
    void move(int direction){if(ai!=null&&ai.open){;return;}InputConnection c=getCurrentInputConnection();if(c==null)return;int key=direction<0?KeyEvent.KEYCODE_DPAD_LEFT:KeyEvent.KEYCODE_DPAD_RIGHT;c.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,key));c.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP,key));token.setLength(0);lastSpace=0;refreshSuggestions();}
    void nextLanguage(){language=(language+1)%3;p.edit().putInt("layout",language).apply();token.setLength(0);refreshSuggestions();}
    void paste(){if(sensitive)return;android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);try{ClipData clip=cm.getPrimaryClip();if(clip!=null&&clip.getItemCount()>0){CharSequence text=clip.getItemAt(0).getText();if(text!=null)commit(text.toString());}}catch(SecurityException ignored){}}
    void refreshSuggestions(){if(suggestions==null||(ai!=null&&ai.open))return;suggestions.setVisibility(suggestionsOn&&!sensitive?View.VISIBLE:View.GONE);String[] found=token.length()==0?new String[]{",","?","!"}:new String[]{"","",""};if(suggestionsOn&&!sensitive&&token.length()>0){String query=token.toString().toLowerCase(Locale.ROOT);int n=0;String fix=TYPOS.get(query);if(fix!=null)found[n++]=fix;for(String word:WORDS[language])if(n<3&&word.startsWith(query)&&!word.equals(query)&&!Arrays.asList(found).contains(word))found[n++]=word;}for(int i=0;i<3;i++){Button b=(Button)suggestions.getChildAt(i);if(!found[i].contentEquals(b.getText()))b.setText(found[i]);}}
    void translateSelected(){if(sensitive||translation==null)return;cancelTranslation();InputConnection c=getCurrentInputConnection();if(c==null)return;CharSequence sel=c.getSelectedText(0);fromSelection=sel!=null&&sel.length()>0;CharSequence raw=fromSelection?sel:c.getTextBeforeCursor(500,0);String text=raw==null?"":raw.toString();if(text.trim().isEmpty()){translation.setVisibility(View.VISIBLE);status.setText("Выдели или набери текст для перевода.");return;}if(text.length()>3000){translation.setVisibility(View.VISIBLE);status.setText("Выдели не более 3000 символов.");return;}originalSelection=fromSelection?text:"";translateConnection=c;translation.setVisibility(View.VISIBLE);status.setText("Подготовка языковой модели…");String source=Prefs.lang(p.getString("source","ru"),"ru"),target=Prefs.lang(p.getString("target","en"),"en");final int id=generation;if(source.equals(target)){showTranslation(id,text);return;}try{TranslatorOptions opts=new TranslatorOptions.Builder().setSourceLanguage(source).setTargetLanguage(target).build();final Translator client=Translation.getClient(opts);translator=client;client.downloadModelIfNeeded(new DownloadConditions.Builder().build()).addOnSuccessListener(v->{if(id==generation)client.translate(text).addOnSuccessListener(result->showTranslation(id,result)).addOnFailureListener(e->translationError(id));}).addOnFailureListener(e->translationError(id));}catch(RuntimeException e){translationError(id);}}
    void showTranslation(int id,String result){if(id!=generation||translation==null)return;translated=result;status.setText(result);insert.setEnabled(true);}
    void translationError(int id){if(id==generation&&status!=null)status.setText("Не удалось перевести. Проверь интернет для загрузки модели и свободную память.");}
    void insertTranslation(){if(sensitive||translated.isEmpty()||getCurrentInputConnection()!=translateConnection)return;InputConnection c=translateConnection;if(fromSelection){CharSequence now=c.getSelectedText(0);if(now==null||!originalSelection.contentEquals(now)){status.setText("Выделение изменилось. Повтори перевод.");insert.setEnabled(false);return;}}String value=translated;if(!fromSelection)value=" "+value;cancelTranslation();commit(value);}
    void cancelTranslation(){generation++;if(translator!=null){translator.close();translator=null;}translated="";originalSelection="";translateConnection=null;if(translation!=null){translation.setVisibility(View.GONE);status.setText("");insert.setEnabled(false);}}
}
