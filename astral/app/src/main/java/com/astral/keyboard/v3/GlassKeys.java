package com.astral.keyboard.v3;

import android.graphics.*;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.view.*;
import java.io.File;
import java.util.*;

final class GlassKeys extends View {
    final AstralIme ime; final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG); Typeface normalFont=Typeface.create("sans-serif",Typeface.NORMAL); final RectF temp=new RectF(); final ArrayList<Key> buttons=new ArrayList<>(); final Map<Integer,Touch> active=new HashMap<>(); final Handler handler=new Handler(Looper.getMainLooper());
    Prefs.Skin skin; boolean shift,lock,preview,numberRow,cursor; int mode=0,category=0,page=0; long lastShift=0,fontVersion=-1; Typeface emojiFont=Typeface.DEFAULT; int rowHeight, rows; final float density; String[] recent=new String[0];
    static final String[][] LETTERS={{"qwertyuiop","asdfghjkl","zxcvbnm"},{"йцукенгшщзхъ","фывапролджэ","ячсмитьбю"},{"йцукенгшщзхї","фівапролджє","ячсмитьбю"}};
    static final String[][] SYMBOLS={{"1 2 3 4 5 6 7 8 9 0","@ # $ % & - + ( )","! \" ' : ; / ? ,"},{"~ ` | • √ π ÷ × § ∆","£ € ₴ ₽ ¥ ¢ ^ ° =","_ \\ [ ] { } < >"}};
    static final Map<String,String> ALT=new HashMap<>();static{String[] pairs={"a:áàâäãåæ","e:éèêë","i:íìîï","o:óòôöõøœ","u:úùûü","n:ñ","c:ç","s:ß","е:ё","и:ї","г:ґ","ь:ъ","і:ї",".:…","-:—–"};for(String pair:pairs){int x=pair.indexOf(':');ALT.put(pair.substring(0,x),pair.substring(x+1));}}
    static final class Key {final RectF rect;final String label,action;final boolean special,emoji;String hint;Shader gradient;Key(RectF r,String l,String a,boolean s,boolean e){rect=r;label=l;action=a;special=s;emoji=e;}}
    final class Touch {Key key;float startX,startY,lastX;boolean moved,held;Runnable repeat,longPress;Touch(Key k,float x,float y){key=k;startX=lastX=x;startY=y;}}
    GlassKeys(AstralIme i){super(i);ime=i;density=getResources().getDisplayMetrics().density;setFocusable(true);setContentDescription("ASTRAL keyboard");reload();}
    float dp(float n){return n*density;}
    void reload(){skin=ime.skin;normalFont=Studio.font(skin.font);preview=ime.p.getBoolean("preview",true);numberRow=ime.p.getBoolean("numbers",false);cursor=ime.p.getBoolean("cursor",true);long fv=ime.p.getLong("fontVersion",0);if(fv!=fontVersion){fontVersion=fv;File file=new File(ime.getFilesDir(),"emoji.font");try{emojiFont=file.exists()?Typeface.createFromFile(file):Typeface.DEFAULT;}catch(Exception e){emojiFont=Typeface.DEFAULT;}}rowHeight=Math.round(dp(getResources().getConfiguration().orientation==2?Math.min(39,skin.height):skin.height));layoutKeys();}
    @Override protected void onMeasure(int widthSpec,int heightSpec){rows=mode==3?6:((mode==0&&numberRow)?5:4);setMeasuredDimension(MeasureSpec.getSize(widthSpec),rows*rowHeight);}
    @Override protected void onSizeChanged(int w,int h,int ow,int oh){layoutKeys();}
    void layoutKeys(){int wanted=mode==3?6:(mode==0&&numberRow?5:4);if(rows!=wanted){rows=wanted;requestLayout();}if(getWidth()<=0){invalidate();return;}buttons.clear();float w=getWidth();if(mode==3){emojiLayout(w);invalidate();return;}
        int y=0;if(mode==0&&numberRow){row("1 2 3 4 5 6 7 8 9 0".split(" "),w,y++,0,false);}
        if(mode==0){String[] lines=LETTERS[ime.language];letters(lines[0],w,y++,0);letters(lines[1],w,y++,dp(ime.language==0?16:0));bottomLetters(lines[2],w,y++);}
        else{String[] sy=SYMBOLS[mode-1];row(sy[0].split(" "),w,y++,0,false);row(sy[1].split(" "),w,y++,0,false);String[] mid=sy[2].split(" ");float edge=w*.12f;add(0,edge,y,mode==1?"#+=":"123","SYM",true,false);row(mid,w-2*edge,y,edge,false);add(w-edge,w,y,"⌫","DEL",true,false);y++;}
        float[] weights={.12f,.12f,.11f,.43f,.09f,.13f};String[] labels={mode==0?"123":"ABC","🌐","☺",new String[]{"English","Русский","Українська"}[ime.language],".",ime.enterLabel()};String[] ids={"MODE","LANG","EMOJI","SPACE",".","ENTER"};float x=0;for(int i=0;i<weights.length;i++){float end=i==weights.length-1?w:x+w*weights[i];add(x,end,y,labels[i],ids[i],i!=3&&i!=4,false);x=end;}invalidate();}
    static String[] chars(String s){
        String[] a=new String[s.length()];
        for(int i=0;i<a.length;i++)a[i]=s.substring(i,i+1);
        return a;
    }
    void letters(String letters,float width,int y,float margin){String[] a=chars(letters);row(a,width-margin*2,y,margin,true);}
    void row(String[] a,float width,int y,float left,boolean isLetter){float step=width/a.length;for(int i=0;i<a.length;i++){String s=a[i];if(isLetter&&shift)s=s.toUpperCase(Locale.ROOT);add(left+i*step,left+(i+1)*step,y,s,s,false,false);}}
    void bottomLetters(String s,float w,int y){float edge=w*.125f;add(0,edge,y,lock?"⇪":"⇧","SHIFT",true,false);row(chars(s),w-2*edge,y,edge,true);add(w-edge,w,y,"⌫","DEL",true,false);}
    void add(float x,float end,int row,String label,String action,boolean special,boolean emoji){float gap=dp(skin.gap);Key k=new Key(new RectF(x+gap,row*rowHeight+gap,end-gap,(row+1)*rowHeight-gap),label,action,special,emoji);if(mode==0&&!special&&skin.hints){
            String opts=ALT.get(action.toLowerCase(Locale.ROOT));
            if(opts!=null)k.hint=opts.substring(0,1);
        }
        k.gradient=ThemeCatalog.gradient(skin,k.rect);buttons.add(k);}
    String[] emojis(){return category<0?recent:EmojiData.DATA[category];}
    int pageCount(){return Math.max(1,(emojis().length+31)/32);}
    void emojiLayout(float w){float tab=w/10;add(0,tab,0,"◷","CAT-1",true,false);for(int n=0;n<EmojiData.CATS.length;n++)add((n+1)*tab,(n+2)*tab,0,EmojiData.CATS[n],"CAT"+n,true,true);String[] set=emojis();page=Prefs.clamp(page,0,pageCount()-1);float cell=w/8;for(int i=0;i<32&&page*32+i<set.length;i++){String e=set[page*32+i];add(i%8*cell,(i%8+1)*cell,1+i/8,e,e,false,true);}add(0,w*.20f,5,"ABC","EMOJI",true,false);add(w*.20f,w*.38f,5,"‹","PREV",true,false);add(w*.38f,w*.62f,5,(page+1)+" / "+pageCount(),"PAGE",true,false);add(w*.62f,w*.80f,5,"›","NEXT",true,false);add(w*.80f,w,5,"⌫","DEL",true,false);}
    @Override protected void onDraw(Canvas c){super.onDraw(c);Motion.draw(this,c,skin);for(Key k:buttons){boolean down=false;for(Touch t:active.values())if(t.key==k){down=true;break;}RectF r=k.rect;if(down&&skin.squeeze){c.save();c.scale(.92f,.92f,r.centerX(),r.centerY());}boolean pressed=down||(skin.highlight&&k.action.equals("ENTER"))||(k.action.equals("SHIFT")&&shift);ThemeCatalog.draw(c,r,temp,paint,skin,density,k.special,k.emoji,pressed,k.gradient);paint.setTypeface(k.emoji?emojiFont:normalFont);paint.setTextSize(dp((k.emoji?23:k.label.length()>3?12:k.special?18:22)*skin.textSize/100f));paint.setTextAlign(Paint.Align.CENTER);paint.setColor(pressed?ThemeCatalog.pressedText(skin):skin.fg);if(paint.measureText(k.label)>r.width()-dp(4))paint.setTextSize(paint.getTextSize()*(r.width()-dp(4))/Math.max(1,paint.measureText(k.label)));if(k.action.equals("SPACE")&&r.height()>dp(30)){
            float x=r.centerX(),y=r.bottom-dp(5);
            int ink=paint.getColor();paint.setColor(Prefs.alpha(ink,115));
            c.drawRoundRect(x-dp(15),y-dp(1),x+dp(15),y+dp(1),dp(1),dp(1),paint);paint.setColor(ink);
        }
        if(!Symbols.draw(c,k.action,r,paint.getColor(),density,lock))c.drawText(k.label,r.centerX(),r.centerY()-(paint.ascent()+paint.descent())/2,paint);
        if(down&&skin.squeeze)c.restore();
        if(k.hint!=null&&r.height()>dp(38)&&r.width()>dp(20)&&!pressed){
            paint.setTextSize(dp(9));paint.setColor(Prefs.alpha(skin.fg,185));
            c.drawText(k.hint,r.right-dp(7),r.top+dp(9),paint);
        }}
        if(preview&&mode==0&&!ime.sensitive)for(Touch t:active.values()){Key k=t.key;if(k==null||k.special||k.label.length()!=1||t.moved||t.held)continue;float x=k.rect.centerX(),top=Math.max(0,k.rect.top-dp(43)),wide=Math.max(k.rect.width(),dp(43));temp.set(Math.max(0,x-wide/2),top,Math.min(getWidth(),x+wide/2),top+dp(43));paint.setColor(Prefs.alpha(skin.accent,245));c.drawRoundRect(temp,dp(10),dp(10),paint);paint.setTypeface(Typeface.DEFAULT);paint.setTextSize(dp(30));paint.setTextAlign(Paint.Align.CENTER);paint.setColor(ThemeCatalog.pressedText(skin));c.drawText(k.label,temp.centerX(),temp.centerY()-(paint.ascent()+paint.descent())/2,paint);}}
    Key hit(float x,float y){Key best=null;float dist=Float.MAX_VALUE;for(Key k:buttons){if(k.rect.contains(x,y))return k;float d=Math.abs(k.rect.centerX()-x)+Math.abs(k.rect.centerY()-y)*2;if(d<dist){dist=d;best=k;}}return dist<dp(35)?best:null;}
    @Override public boolean onTouchEvent(android.view.MotionEvent e){int action=e.getActionMasked(),idx=e.getActionIndex(),id=e.getPointerId(idx);if(action==MotionEvent.ACTION_DOWN)stopTouches();if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN){Key k=hit(e.getX(idx),e.getY(idx));if(k!=null){Touch t=new Touch(k,e.getX(idx),e.getY(idx));active.put(id,t);if(k.action.equals("DEL")){ime.feedback(AudioManager.FX_KEYPRESS_DELETE);ime.backspace();t.held=true;t.repeat=new Runnable(){public void run(){if(active.get(id)!=t)return;ime.backspace();handler.postDelayed(this,Prefs.clamp(ime.p.getInt("repeatDelay",65),35,150));}};handler.postDelayed(t.repeat,Prefs.clamp(ime.p.getInt("repeatStart",350),200,700));}else if(ime.p.getBoolean("alternates",true)&&mode==0&&!k.special&&ALT.containsKey(k.action.toLowerCase(Locale.ROOT))){t.longPress=()->{if(active.get(id)!=t||t.moved)return;t.held=true;commitAlternative(k);invalidate();};handler.postDelayed(t.longPress,Prefs.clamp(ime.p.getInt("longDelay",430),200,750));}invalidate();}return true;}
        if(action==MotionEvent.ACTION_MOVE){for(int i=0;i<e.getPointerCount();i++){Touch t=active.get(e.getPointerId(i));if(t==null)continue;float x=e.getX(i),y=e.getY(i);if(Math.abs(x-t.startX)>dp(13)||Math.abs(y-t.startY)>dp(22)){t.moved=true;if(t.longPress!=null)handler.removeCallbacks(t.longPress);if(t.repeat!=null)handler.removeCallbacks(t.repeat);}if(cursor&&t.key.action.equals("SPACE")&&t.moved){float delta=x-t.lastX;if(Math.abs(delta)>=dp(12)){ime.move(delta<0?-1:1);t.lastX=x;}}}invalidate();return true;}
        if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP){Touch t=active.remove(id);if(t!=null){if(t.repeat!=null)handler.removeCallbacks(t.repeat);if(t.longPress!=null)handler.removeCallbacks(t.longPress);if(mode==3&&t.moved&&Math.abs(e.getX(idx)-t.startX)>dp(40)){page=Prefs.clamp(page+(e.getX(idx)<t.startX?1:-1),0,pageCount()-1);layoutKeys();}else if(!t.held&&e.getY(idx)>=-dp(10)&&e.getY(idx)<=getHeight()+dp(10)&&!(t.key.action.equals("SPACE")&&cursor&&t.moved)){Key target=t.key;if(t.moved&&!target.special){Key near=hit(e.getX(idx),e.getY(idx));if(near!=null&&!near.special)target=near;}fire(target);}invalidate();}return true;}
        if(action==MotionEvent.ACTION_CANCEL){stopTouches();return true;}return true;}
    void stopTouches(){for(Touch t:active.values()){if(t.repeat!=null)handler.removeCallbacks(t.repeat);if(t.longPress!=null)handler.removeCallbacks(t.longPress);}active.clear();invalidate();}
    void commitAlternative(Key k){
        String opts=ALT.get(k.action.toLowerCase(Locale.ROOT));
        if(opts==null||opts.isEmpty())return;
        String symbol=opts.substring(0,opts.offsetByCodePoints(0,1));
        if(Character.isUpperCase(k.action.codePointAt(0)))symbol=symbol.toUpperCase(Locale.ROOT);
        fire(new Key(k.rect,symbol,symbol,false,false));
    }
    void fire(Key k){String a=k.action;ime.feedback(a.equals("SPACE")?AudioManager.FX_KEYPRESS_SPACEBAR:a.equals("ENTER")?AudioManager.FX_KEYPRESS_RETURN:AudioManager.FX_KEYPRESS_STANDARD);if(a.startsWith("CAT")){category=Integer.parseInt(a.substring(3));page=0;layoutKeys();return;}switch(a){case "PAGE":return;case "PREV":page=Math.max(0,page-1);layoutKeys();return;case "NEXT":page=Math.min(pageCount()-1,page+1);layoutKeys();return;case "EMOJI":mode=mode==3?0:3;page=0;layoutKeys();return;case "MODE":mode=mode==0?1:0;layoutKeys();return;case "SYM":mode=mode==1?2:1;layoutKeys();return;case "LANG":ime.nextLanguage();layoutKeys();return;case "SHIFT":long now=android.os.SystemClock.uptimeMillis();if(now-lastShift<350&&!lock){lock=true;shift=true;}else if(lock){lock=false;shift=false;}else shift=!shift;lastShift=now;layoutKeys();return;case "SPACE":ime.space();return;case "ENTER":ime.enter();return;case "DEL":ime.backspace();return;default:ime.commit(a);if(k.emoji&&!ime.sensitive){ArrayList<String> list=new ArrayList<>(Arrays.asList(recent));list.remove(a);list.add(0,a);if(list.size()>32)list.remove(32);recent=list.toArray(new String[0]);}if(mode==0&&shift&&!lock){shift=false;layoutKeys();}if(mode==0&&ime.capsOn&&!ime.sensitive&&!lock&&(a.equals("!")||a.equals("?"))){shift=true;layoutKeys();}}}
    @Override protected void onDetachedFromWindow(){stopTouches();super.onDetachedFromWindow();}
}
