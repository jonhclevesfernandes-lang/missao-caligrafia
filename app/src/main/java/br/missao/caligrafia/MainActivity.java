package br.missao.caligrafia;
import android.app.*;import android.os.*;import android.graphics.*;import android.view.*;import android.widget.*;import android.speech.tts.TextToSpeech;import java.util.Locale;
public class MainActivity extends Activity {
 int level,xp,stage,blocks,attempts,totalQuality,qualityCount; int unlocked; String[] specialWords={"diamante","castelo","dragão","floresta","tesouro","aventura"}; long started; TextView title,score,feedback; Board board; TextToSpeech voice; boolean ready; LinearLayout root; Button next;
 final String[] tasks="a b c d e f g h i j k l m n o p q r s t u v w x y z diamante castelo dragão floresta tesouro aventura eu_construo_meu_mundo.".split(" ");
 { tasks[32]="eu construo meu mundo."; }
 String target(){return stage==0?tasks[level].toUpperCase(Locale.ROOT):tasks[level];}
 int green=0xff376c39, cream=0xfffffefd;
 public void onCreate(Bundle b){super.onCreate(b);started=SystemClock.elapsedRealtime();android.content.SharedPreferences p=getPreferences(0);unlocked=p.getInt("unlocked",0);int old=p.getInt("level",3);
 level=p.getInt("roundLetter",old>=3&&old<55?(old-3)%26:0);
 xp=p.getInt("xp",0);stage=p.getInt("roundStep",0);blocks=p.getInt("blocks",0);attempts=p.getInt("attempts",0);totalQuality=p.getInt("quality",0);qualityCount=p.getInt("qualityCount",0);voice=new TextToSpeech(this,s->{if(s==TextToSpeech.SUCCESS){voice.setLanguage(new Locale("pt","BR"));ready=true;}});root=new LinearLayout(this);root.setOrientation(1);root.setPadding(12,12,12,12);root.setBackgroundColor(0xff183b27);setContentView(root);title=label(23);score=label(16);feedback=label(15);board=new Board();root.addView(board,new LinearLayout.LayoutParams(-1,0,1));LinearLayout a=new LinearLayout(this);root.addView(a);button(a,"Ouvir",()->say("Escreva "+tasks[level]+(stage==0?" em maiúscula":" em minúscula")));button(a,"Ajuda",this::instructions);button(a,"Limpar",()->board.clear());LinearLayout c=new LinearLayout(this);root.addView(c);button(c,"Avançar",this::finishTask);next=(Button)c.getChildAt(0);button(c,"Meu mundo",()->world());LinearLayout d=new LinearLayout(this);root.addView(d);button(d,"Progresso",()->stats());button(d,"Escolher missão",()->choose());Button special=new Button(this);special.setText("Desafios especiais");root.addView(special);special.setOnClickListener(v->special());refresh();if(!p.getBoolean("guideRead",false))instructions();}
 TextView label(int size){TextView t=new TextView(this);t.setTextSize(size);t.setTextColor(-1);root.addView(t);return t;}
 void button(LinearLayout row,String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTypeface(Typeface.MONOSPACE,Typeface.BOLD);b.setTextColor(-1);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));row.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(v->r.run());}
 void instructions(){
    String guide="1. Cubra a maiúscula com a S Pen.\n2. Cubra a minúscula.\n3. Escreva a minúscula de memória na pauta.\n\nComplete os três para ganhar 10 diamantes.";
    AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Como jogar").setMessage(guide)
      .setPositiveButton("Começar",(d,i)->getPreferences(0).edit().putBoolean("guideRead",true).apply())
      .setNeutralButton("Ouvir",null).create();
    dialog.show();
    dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v->say(guide));
 }
 void say(String s){if(ready)voice.speak(s,TextToSpeech.QUEUE_FLUSH,null,"mission");}
 void save(){getPreferences(0).edit().putInt("roundLetter",level).putInt("xp",xp).putInt("roundStep",stage).putInt("blocks",blocks).putInt("attempts",attempts).putInt("quality",totalQuality).putInt("qualityCount",qualityCount).putInt("unlocked",unlocked).apply();}
 void refresh(){
   title.setText(new String[]{"1/3  Maiúscula","2/3  Minúscula","3/3  De memória"}[stage]);
   score.setText("💎 "+xp+"    •    Blocos "+blocks);
   feedback.setText(stage==2?"Minúscula sem modelo":"Missão "+(level+1));
   next.setText(stage==2?"Concluir":"Avançar");
   board.invalidate();
 }
 void select(int i){
   level=i; stage=0; board.clear(); save(); refresh();
 }
 void special(){String[] labels=new String[specialWords.length];String[] prizes={"Cristal mágico","Coroa","Ovo de dragão","Árvore encantada","Baú de tesouro","Portal"};for(int i=0;i<labels.length;i++)labels[i]=specialWords[i]+" — "+prizes[i]+(((unlocked&(1<<i))!=0)?" ✓":" 🔒 95%");new AlertDialog.Builder(this).setTitle("95% na minúscula").setItems(labels,(d,i)->{select(26+i);}).show();}
 void finishTask(){
   if(!board.complete()){
     feedback.setText(stage==2?"Escreva na pauta antes de concluir.":"Cubra mais um pouco do modelo.");
     return;
   }
   attempts++;
   int q=stage==2?-1:board.quality();
   if(q>=0){totalQuality+=q; qualityCount++;}
   int previous=stage;
   boolean prize=false;
   if(stage==1 && level>=26 && level<32 && q>=95){
     int mask=1<<(level-26);
     prize=(unlocked&mask)==0;
     unlocked|=mask;
   }
   if(stage==2){
     xp+=10;
     level=level==32?0:level<26?(level+1)%26:26+(level-25)%6;
     stage=0;
   }else stage++;
   save(); board.clear(); refresh();
   if(previous==2){
      feedback.setText("Missão completa! +10 💎");
      say("Muito bem! Você ganhou dez diamantes.");
   }else{
      feedback.setText((prize?"Item liberado!  ":"")+"Traçado anterior · "+q+"%");
      if(stage==2)say("Agora escreva "+tasks[level]+" em minúscula, de memória.");
   }
 }
 void choose(){
    String[] letters=new String[27];
    for(int i=0;i<26;i++)letters[i]=tasks[i].toUpperCase(Locale.ROOT);
    letters[26]="Frase";
    new AlertDialog.Builder(this).setTitle("Escolha uma letra").setItems(letters,(d,i)->select(i==26?32:i)).show();
 }
 void stats(){long mins=(SystemClock.elapsedRealtime()-started)/60000;new AlertDialog.Builder(this).setTitle("Painel de progresso").setMessage("Exercícios concluídos: "+attempts+"\nDiamantes disponíveis: "+xp+"\nBlocos construídos: "+blocks+"\nMinutos nesta sessão: "+mins+"\nSobreposição média (modelo): "+(qualityCount==0?"sem dados":(totalQuality/qualityCount)+"%")+"\nA pontuação é aproximada e não mede legibilidade.").setPositiveButton("Voltar",null).show();}
 void world(){
 final int cols=12,rows=18; final int[] cells=new int[cols*rows]; final int[] selected={1}; final String[] names={"Remover","Madeira","Pedra","Tijolo","Vidro","Grama","Água","Ouro","Diamante","Folhas","Porta","Tocha","Cristal mágico","Coroa","Ovo de dragão","Árvore encantada","Baú de tesouro","Portal"};final int[] colors={0,0xff986437,0xff858b90,0xffb65340,0xffb9e9f1,0xff6da944,0xff387bd1,0xffffcb39,0xff36d9db,0xff27743a,0xff75472b,0xffffa321,0xffb67aff,0xffffdf55,0xff39294f,0xff57e5a0,0xffb67b32,0xff7545d4};final int[] prices={0,10,10,10,10,10,10,20,20,10,10,10,0,0,0,0,0,0};
 String old=getPreferences(0).getString("worldGrid","");if(old.length()==cells.length){for(int i=0;i<cells.length;i++){int n=Character.digit(old.charAt(i),36);cells[i]=n>=0&&n<names.length?n:0;}}else{for(int i=0;i<Math.min(blocks,cells.length);i++)cells[(rows-1-i/cols)*cols+i%cols]=2;}
 Dialog dialog=new Dialog(this,android.R.style.Theme_Material_NoActionBar);LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(8,8,8,8);l.setBackgroundColor(0xff183b27);dialog.setContentView(l);TextView t=new TextView(this);t.setTextColor(-1);t.setTextSize(20);l.addView(t);TextView hint=new TextView(this);hint.setTextColor(-1);hint.setText("Escolha um item e toque onde deseja construir.");l.addView(hint);
 Runnable update=()->{t.setText("Meu mundo   💎 "+xp);hint.setText(names[selected[0]]+" • "+(selected[0]==0?"recupere os diamantes do bloco":prices[selected[0]]+" diamantes por bloco"));};
 View v=new View(this){Paint p=new Paint(3);protected void onDraw(Canvas c){float s=Math.min(getWidth()/(float)cols,getHeight()/(float)rows),ox=(getWidth()-s*cols)/2,oy=(getHeight()-s*rows)/2;c.drawColor(0xff78b9ec);p.setColor(0xffeaf5ff);for(int k=0;k<3;k++){float cx=ox+s*(1+k*4),cy=oy+s*(1+k%2);c.drawRect(cx,cy,cx+3*s,cy+s*.45f,p);c.drawRect(cx+s*.5f,cy-s*.25f,cx+2*s,cy,p);}for(int y=0;y<rows;y++)for(int x=0;x<cols;x++){int n=cells[y*cols+x];float a=ox+x*s,b=oy+y*s;if(n==0&&y<rows-1){p.setColor(0x16606060);p.setStyle(Paint.Style.STROKE);c.drawRect(a,b,a+s,b+s,p);p.setStyle(Paint.Style.FILL);continue;}p.setColor(n==0?0xff795132:colors[n]);c.drawRect(a+1,b+1,a+s-1,b+s-1,p);if(n==0){p.setColor(0xff65a33c);c.drawRect(a,b,a+s,b+s*.28f,p);}if(n!=0){for(int yy=0;yy<8;yy++)for(int xx=0;xx<8;xx++){int seed=(xx*31+yy*17+n*13+x*7+y*11)%9;p.setColor(seed<3?0x33000000:seed>6?0x33ffffff:0x00000000);c.drawRect(a+xx*s/8,b+yy*s/8,a+(xx+1)*s/8,b+(yy+1)*s/8,p);}p.setColor(0x44ffffff);c.drawRect(a+2,b+2,a+s-2,b+s*.18f,p);p.setColor(0x33000000);c.drawRect(a+s*.8f,b+2,a+s-2,b+s-2,p);if(n==3||n==2||n==1){p.setColor(0x44000000);c.drawRect(a+2,b+s*.48f,a+s-2,b+s*.55f,p);}if(n>=12){p.setColor(0xfff5e8a5);float u=s/8;for(int yy=1;yy<7;yy++)for(int xx=1;xx<7;xx++){boolean draw=n==12?Math.abs(xx-3.5)+Math.abs(yy-3.5)<3:n==13?(yy>=4||xx==1||xx==3||xx==6):n==14?(xx>=2&&xx<=5&&yy>=2):n==15?(yy<4||xx==3||xx==4):n==16?(yy==3||xx==3&&yy==4):(xx==1||xx==6||yy==1||yy==6);if(draw)c.drawRect(a+xx*u,b+yy*u,a+(xx+1)*u,b+(yy+1)*u,p);}}if(n==10){p.setColor(0xffffcb39);c.drawCircle(a+s*.7f,b+s*.55f,s*.07f,p);}}}}
 public boolean onTouchEvent(MotionEvent e){if(e.getActionMasked()!=MotionEvent.ACTION_DOWN)return true;float s=Math.min(getWidth()/(float)cols,getHeight()/(float)rows);if(s<=0)return true;float ox=(getWidth()-s*cols)/2,oy=(getHeight()-s*rows)/2;int x=(int)Math.floor((e.getX()-ox)/s),y=(int)Math.floor((e.getY()-oy)/s);if(x<0||x>=cols||y<0||y>=rows)return true;int i=y*cols+x,n=selected[0],prev=cells[i];if(n==prev)return true;if(n!=0&&prev!=0){Toast.makeText(MainActivity.this,"Remova o bloco antes de trocar",Toast.LENGTH_SHORT).show();return true;}if(n!=0&&xp<prices[n]){Toast.makeText(MainActivity.this,"Ganhe mais diamantes nas missões",Toast.LENGTH_SHORT).show();return true;}if(n==0){xp+=prices[prev];blocks--;}else{xp-=prices[n];blocks++;}cells[i]=n;StringBuilder sb=new StringBuilder();for(int z:cells)sb.append(Character.forDigit(z,36));getPreferences(0).edit().putString("worldGrid",sb.toString()).apply();save();refresh();update.run();invalidate();return true;}};
 l.addView(v,new LinearLayout.LayoutParams(-1,0,1));for(int j=0;j<5;j++){LinearLayout row=new LinearLayout(this);l.addView(row);for(int k=0;k<4;k++){final int n=j*4+k;if(n>=names.length)break;Button b=new Button(this);b.setText(names[n]+(n>=12&&(unlocked&(1<<(n-12)))==0?" 🔒":""));b.setAllCaps(false);b.setTextSize(11);b.setPadding(0,0,0,0);b.setTextColor(n==0?-1:0xff101010);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(n==0?0xff555555:colors[n]));row.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(w->{if(n>=12&&(unlocked&(1<<(n-12)))==0){Toast.makeText(this,"Complete o desafio especial com 95%",Toast.LENGTH_SHORT).show();return;}selected[0]=n;update.run();});}}
 Button back=new Button(this);back.setText("Voltar às missões");l.addView(back);back.setOnClickListener(w->dialog.dismiss());update.run();dialog.show();if(dialog.getWindow()!=null)dialog.getWindow().setLayout(-1,-1);
 }
 protected void onDestroy(){if(voice!=null)voice.shutdown();super.onDestroy();}
 class Board extends View {Paint p=new Paint(3);Path ink=new Path();int points,pen=-1;Board(){super(MainActivity.this);setBackgroundColor(cream);}void clear(){ink.reset();points=0;pen=-1;invalidate();}
 // The same baseline and font size apply to every letter in a round.
 final Paint font=new Paint(Paint.ANTI_ALIAS_FLAG);
 final Path guide=new Path();
 float base,top,middle,bottom;
 void layoutGuide(){
    float w=getWidth(),h=getHeight();
    font.setTypeface(Typeface.SANS_SERIF);
    font.setTextSize(100);
    float width=Math.max(font.measureText(tasks[level]),font.measureText(tasks[level].toUpperCase(Locale.ROOT)));
    font.setTextSize(Math.min(h*.79f,Math.min(w*.82f,w*88f/width)));
    Rect cap=new Rect(),body=new Rect(),tail=new Rect();
    font.getTextBounds(level<26?"Hbhl":"HÃÁl",0,4,cap);
    font.getTextBounds("x",0,1,body);
    font.getTextBounds("gjpqy",0,5,tail);
    base=(h-cap.top-tail.bottom)*.5f;
    top=base+cap.top;
    middle=base+body.top;
    bottom=base+tail.bottom+font.getTextSize()*.035f;
    String text=target();
    guide.reset();
    font.getTextPath(text,0,text.length(),(w-font.measureText(text))/2,base,guide);
 }
 Path model(){layoutGuide();return guide;}
 boolean complete(){
    if(points<3 || pen!=-1)return false;
    layoutGuide();
    RectF marks=new RectF(),bounds=new RectF();
    ink.computeBounds(marks,true);
    guide.computeBounds(bounds,true);
    if(marks.height()<bounds.height()*.38f || marks.width()<bounds.width()*.32f && bounds.width()>font.getTextSize()*.18f)return false;
    if(!marks.intersects(0,top,getWidth(),bottom))return false;
    if(stage==2 && (marks.top>=base || marks.bottom<=middle))return false;
    // Require ink near a substantial part of the guide, even for thin strokes.
    int size=256;
    Bitmap mask=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888);
    Canvas cv=new Canvas(mask);
    cv.scale(size/(float)getWidth(),size/(float)getHeight());
    Paint brush=new Paint();
    brush.setColor(Color.WHITE);
    cv.drawPath(guide,brush);
    int[] pixels=new int[size*size];
    mask.getPixels(pixels,0,size,0,0,size,size);
    mask.eraseColor(0);
    brush.setStyle(Paint.Style.STROKE);
    brush.setStrokeCap(Paint.Cap.ROUND);
    brush.setStrokeWidth(Math.max(12,font.getTextSize()*.2f));
    if(stage==2)cv.translate(bounds.centerX()-marks.centerX(),0);
    cv.drawPath(ink,brush);
    int count=0,covered=0;
    for(int i=0;i<pixels.length;i++)if(Color.alpha(pixels[i])>0){
      count++;
      if(Color.alpha(mask.getPixel(i%size,i/size))>0)covered++;
    }
    mask.recycle();
    return count>0 && covered>=count*(stage==2?.32f:.55f);
 }

 protected void onDraw(Canvas c){
   super.onDraw(c);
   layoutGuide();
   float margin=getWidth()*.035f;
   float density=getResources().getDisplayMetrics().density;
   p.setStyle(Paint.Style.STROKE);
   p.setStrokeWidth(density);
   p.setColor(0xff9bbfbc);
   c.drawRect(margin,top,getWidth()-margin,bottom,p);
   p.setColor(0xffbad1d0);
   c.drawLine(margin,middle,getWidth()-margin,middle,p);
   p.setColor(0xff6eaaa6);
   c.drawLine(margin,base,getWidth()-margin,base,p);
   if(stage!=2){
     p.setStyle(Paint.Style.FILL);
     p.setColor(0xffadbfbe);
     c.drawPath(guide,p);
   }
   p.setStyle(Paint.Style.STROKE);
   p.setStrokeWidth(2.7f*density);
   p.setStrokeCap(Paint.Cap.ROUND);
   p.setStrokeJoin(Paint.Join.ROUND);
   p.setColor(0xff184c35);
   c.drawPath(ink,p);
 }
 int quality(){int w=getWidth(),h=getHeight();if(w<1||h<1)return 0;Bitmap a=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888),b=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888);Canvas ca=new Canvas(a),cb=new Canvas(b);ca.scale(128f/w,128f/h);cb.scale(128f/w,128f/h);Paint q=new Paint(3);q.setColor(-1);q.setStyle(Paint.Style.FILL);Path m=model();ca.drawPath(m,q);q.setStyle(Paint.Style.STROKE);q.setStrokeWidth(Math.max(5,font.getTextSize()*.095f));q.setStrokeCap(Paint.Cap.ROUND);cb.drawPath(ink,q);int target=0,drawn=0,over=0;for(int y=0;y<128;y++)for(int x=0;x<128;x++){boolean aa=Color.alpha(a.getPixel(x,y))>64,bb=Color.alpha(b.getPixel(x,y))>64;if(aa)target++;if(bb)drawn++;if(aa&&bb)over++;}a.recycle();b.recycle();return target+drawn==0?0:Math.min(100,200*over/(target+drawn));}
 public boolean onTouchEvent(MotionEvent e){int a=e.getActionMasked(),i=e.getActionIndex();if((a==MotionEvent.ACTION_DOWN||a==MotionEvent.ACTION_POINTER_DOWN)&&e.getToolType(i)==MotionEvent.TOOL_TYPE_STYLUS){pen=e.getPointerId(i);ink.moveTo(e.getX(i),e.getY(i));points++;}else if(a==MotionEvent.ACTION_MOVE&&pen!=-1){i=e.findPointerIndex(pen);if(i>=0){for(int j=0;j<e.getHistorySize();j++){ink.lineTo(e.getHistoricalX(i,j),e.getHistoricalY(i,j));points++;}ink.lineTo(e.getX(i),e.getY(i));points++;}}else if(a==MotionEvent.ACTION_CANCEL||((a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_POINTER_UP)&&e.getPointerId(i)==pen)){pen=-1;}invalidate();return true;}
 }
}