package com.astral.keyboard.v3;

import android.content.*;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import com.google.mlkit.genai.prompt.*;
import com.google.mlkit.genai.prompt.java.GenerativeModelFutures;
import com.google.mlkit.genai.common.*;
import java.util.concurrent.*;

final class GeminiTab {
    final AstralIme ime;
    final LinearLayout box, actions;
    final TextView text;
    final ScrollView scroll;
    final StringBuilder draft=new StringBuilder();
    String result="",context="";
    boolean open,busy;
    int generation;
    Thread thread;
    GeminiTab(AstralIme i){
        ime=i;box=new LinearLayout(i);box.setOrientation(1);
        text=new TextView(i);text.setTextSize(15);text.setPadding(i.dp(12),i.dp(6),i.dp(12),i.dp(6));
        scroll=new ScrollView(i);scroll.addView(text);
        box.addView(scroll,new LinearLayout.LayoutParams(-1,i.dp(i.getResources().getConfiguration().orientation==2?54:100)));
        HorizontalScrollView bar=new HorizontalScrollView(i);
        actions=new LinearLayout(i);bar.addView(actions);box.addView(bar);
        box.setVisibility(View.GONE);i.root.addView(box);
    }
    void button(String label,Runnable r){
        Button b=ime.button(label);b.setTextSize(14);b.setPadding(ime.dp(12),0,ime.dp(12),0);
        b.setOnClickListener(v->r.run());actions.addView(b,new LinearLayout.LayoutParams(-2,ime.dp(42)));
    }
    void toggle(){
        if(open){close();return;}
        if(ime.sensitive)return;
        ime.tools.close();ime.cancelTranslation();ime.token.setLength(0);ime.lastSpace=0;
        open=true;ime.suggestions.setVisibility(View.GONE);ime.toolbar.setVisibility(View.GONE);
        box.setVisibility(View.VISIBLE);
        GradientDrawable g=new GradientDrawable();g.setColor(ime.skin.bg);g.setCornerRadius(ime.dp(18));
        g.setStroke(ime.dp(1),ime.skin.accent);box.setBackground(g);text.setTextColor(ime.skin.fg);
        render("Gemini Nano  ·  Набери запрос здесь. В приложение попадёт только вставленный ответ.");
    }
    void render(String title){
        text.setText(title);scroll.post(()->scroll.scrollTo(0,0));actions.removeAllViews();
        button("×",this::close);
        if(busy){button("Остановить",()->{cancel();render(draft.toString());});return;}
        if(!result.isEmpty()){
            button("Вставить",()->{String answer=result;close();if(!ime.sensitive)ime.commit(answer);});
            button("Ещё вопрос",()->{result="";draft.setLength(0);render("Продолжить диалог…");});
        }else{
            button("Спросить ↑",()->ask(false));
            button("Выделенное",()->{
                if(ime.sensitive||ime.getCurrentInputConnection()==null)return;
                CharSequence s=ime.getCurrentInputConnection().getSelectedText(0);
                if(s!=null)append(s.subSequence(0,Math.min(1400,s.length())).toString());
                else Toast.makeText(ime,"Выдели текст в приложении",Toast.LENGTH_SHORT).show();
            });
        }
        button("Приложение Gemini ↗",this::launch);
        button("Очистить",()->{result=context="";draft.setLength(0);render("Новый вопрос…");});
    }
    void launch(){
        Intent app=ime.getPackageManager().getLaunchIntentForPackage("com.google.android.apps.bard");
        try{
            if(app!=null){ime.startActivity(app.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));return;}
        }catch(RuntimeException ignored){}
        Toast.makeText(ime,"Приложение Gemini недоступно",Toast.LENGTH_SHORT).show();
    }
    void append(String s){
        if(!open||busy||ime.sensitive)return;
        if(!result.isEmpty()){draft.setLength(0);result="";render("");}
        if(draft.length()+s.length()<=1600)draft.append(s);
        update();
    }
    void erase(){
        if(!open||busy||!result.isEmpty()||draft.length()==0)return;
        int end=draft.length();draft.delete(draft.offsetByCodePoints(end,-1),end);update();
    }
    void update(){text.setText("✦  Gemini    "+draft+"│");scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));}
    void cancel(){generation++;if(thread!=null)thread.interrupt();thread=null;busy=false;}
    void close(){
        if(!open)return;
        cancel();open=false;box.setVisibility(View.GONE);text.setText("");actions.removeAllViews();
        draft.setLength(0);context=result="";
        ime.toolbar.setVisibility(ime.p.getBoolean("toolbar",true)?View.VISIBLE:View.GONE);ime.refreshSuggestions();
    }
    void ask(boolean download){
        if(!open||busy||ime.sensitive||draft.toString().trim().isEmpty())return;
        busy=true;int id=++generation;
        String prompt=context.isEmpty()?draft.toString():context+"\nUser: "+draft;
        render(download?"Подготовка модели…":"Gemini Nano  ·  Проверка модели на устройстве…");
        thread=new Thread(()->{
            GenerativeModelFutures model=null;
            try{
                model=GenerativeModelFutures.from(Generation.INSTANCE.getClient());
                int state=model.checkStatus().get(15,TimeUnit.SECONDS);
                if(state==FeatureStatus.DOWNLOADABLE&&download){
                    model.download(new DownloadCallback(){
                        public void onDownloadStarted(long n){}
                        public void onDownloadProgress(long n){}
                        public void onDownloadCompleted(){}
                        public void onDownloadFailed(GenAiException e){}
                    }).get(10,TimeUnit.MINUTES);
                    state=model.checkStatus().get(15,TimeUnit.SECONDS);
                }
                if(state!=FeatureStatus.AVAILABLE){
                    boolean can=state==FeatureStatus.DOWNLOADABLE;
                    String msg=can?"Для Nano нужна загрузка модели. Используй Wi-Fi.":state==FeatureStatus.DOWNLOADING?"Модель загружается. Повтори позже.":"Nano недоступна на этом устройстве. Можно открыть приложение Gemini ↗. Запрос туда не передаётся.";
                    finish(id,msg,false,can);return;
                }
                box.post(()->{if(generation==id)text.setText("✦  Gemini Nano  ·  Генерация…");});
                GenerateContentResponse answer=model.generateContent(new GenerateContentRequest.Builder(new TextPart(prompt)).build()).get(90,TimeUnit.SECONDS);
                String s=answer.getCandidates().get(0).getText();
                if(s==null||s.trim().isEmpty())throw new IllegalStateException();
                finish(id,s,true,false);
            }catch(InterruptedException ignored){Thread.currentThread().interrupt();}
            catch(Exception|LinkageError e){finish(id,"Не удалось получить ответ Nano. Проверь поддержку устройства или открой приложение Gemini ↗.",false,false);}
            finally{if(model!=null)model.close();}
        },"AstralNano");
        thread.start();
    }
    void finish(int id,String msg,boolean ok,boolean can){
        box.post(()->{
            if(id!=generation||!open||ime.sensitive)return;
            busy=false;thread=null;
            if(ok){result=msg;context="User: "+draft+"\nAssistant: "+msg.substring(0,Math.min(1400,msg.length()));}
            render(msg);if(can)button("Загрузить модель",()->ask(true));
        });
    }
}
