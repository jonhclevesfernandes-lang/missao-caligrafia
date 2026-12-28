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
    String guide="1. Comece nos pontos verdes e siga as setas azuis com a S Pen na maiúscula.\n2. Faça o mesmo na minúscula.\n3. Escreva a minúscula de memória na pauta.\n\nComplete os três para ganhar 10 diamantes.";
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
   feedback.setText(stage==2?"Minúscula sem modelo":"Comece no ponto verde e siga as setas.");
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

 // Stroke order in a 100 x 100 box, independent of the outline used for scoring.
 Path strokes(char letter){
    Path path=new Path();
    switch(letter){
      case 'A':
        path.moveTo(50,6);
        path.lineTo(9,96);
        path.moveTo(50,6);
        path.lineTo(91,96);
        path.moveTo(22,65);
        path.lineTo(78,65);
        break;
      case 'B':
        path.moveTo(10,6);
        path.lineTo(10,94);
        path.moveTo(10,6);
        path.lineTo(50,6);
        path.cubicTo(97,6,97,48,50,48);
        path.lineTo(10,48);
        path.moveTo(50,48);
        path.cubicTo(105,48,105,94,50,94);
        path.lineTo(10,94);
        break;
      case 'C':
        path.moveTo(91,30);
        path.cubicTo(87,-4,10,-6,10,49);
        path.cubicTo(10,108,88,102,91,70);
        break;
      case 'D':
        path.moveTo(9,6);
        path.lineTo(9,94);
        path.moveTo(9,6);
        path.lineTo(38,6);
        path.cubicTo(109,6,109,94,38,94);
        path.lineTo(9,94);
        break;
      case 'E':
        path.moveTo(10,6);
        path.lineTo(10,94);
        path.moveTo(10,6);
        path.lineTo(95,6);
        path.moveTo(10,48);
        path.lineTo(84,48);
        path.moveTo(10,94);
        path.lineTo(95,94);
        break;
      case 'F':
        path.moveTo(10,6);
        path.lineTo(10,96);
        path.moveTo(10,6);
        path.lineTo(96,6);
        path.moveTo(10,49);
        path.lineTo(84,49);
        break;
      case 'G':
        path.moveTo(90,29);
        path.cubicTo(79,-7,9,-4,9,50);
        path.cubicTo(9,98,60,104,91,84);
        path.lineTo(91,52);
        path.lineTo(55,52);
        break;
      case 'H':
        path.moveTo(8,4);
        path.lineTo(8,96);
        path.moveTo(92,4);
        path.lineTo(92,96);
        path.moveTo(8,48);
        path.lineTo(92,48);
        break;
      case 'I':
        path.moveTo(50,4);
        path.lineTo(50,96);
        break;
      case 'J':
        path.moveTo(89,4);
        path.lineTo(89,69);
        path.cubicTo(89,103,12,104,11,68);
        break;
      case 'K':
        path.moveTo(8,4);
        path.lineTo(8,96);
        path.moveTo(91,4);
        path.lineTo(9,59);
        path.moveTo(43,37);
        path.lineTo(92,96);
        break;
      case 'L':
        path.moveTo(10,4);
        path.lineTo(10,94);
        path.lineTo(95,94);
        break;
      case 'M':
        path.moveTo(7,96);
        path.lineTo(7,5);
        path.lineTo(50,94);
        path.lineTo(93,5);
        path.lineTo(93,96);
        break;
      case 'N':
        path.moveTo(8,96);
        path.lineTo(8,5);
        path.lineTo(92,95);
        path.lineTo(92,4);
        break;
      case 'O':
        path.moveTo(50,6);
        path.cubicTo(-6,6,-6,94,50,94);
        path.cubicTo(106,94,106,6,50,6);
        break;
      case 'P':
        path.moveTo(9,6);
        path.lineTo(9,96);
        path.moveTo(9,6);
        path.lineTo(52,6);
        path.cubicTo(104,6,104,55,52,55);
        path.lineTo(9,55);
        break;
      case 'Q':
        path.moveTo(49,5);
        path.cubicTo(-5,5,-5,83,49,83);
        path.cubicTo(103,83,103,5,49,5);
        path.moveTo(61,72);
        path.lineTo(94,96);
        break;
      case 'R':
        path.moveTo(9,6);
        path.lineTo(9,96);
        path.moveTo(9,6);
        path.lineTo(51,6);
        path.cubicTo(103,6,103,52,51,52);
        path.lineTo(9,52);
        path.moveTo(53,52);
        path.lineTo(93,96);
        break;
      case 'S':
        path.moveTo(89,27);
        path.cubicTo(88,-2,12,0,12,25);
        path.cubicTo(12,51,89,45,89,73);
        path.cubicTo(89,102,10,101,10,70);
        break;
      case 'T':
        path.moveTo(4,6);
        path.lineTo(96,6);
        path.moveTo(50,6);
        path.lineTo(50,96);
        break;
      case 'U':
        path.moveTo(9,4);
        path.lineTo(9,68);
        path.cubicTo(9,103,91,103,91,68);
        path.lineTo(91,4);
        break;
      case 'V':
        path.moveTo(8,4);
        path.lineTo(50,95);
        path.lineTo(92,4);
        break;
      case 'W':
        path.moveTo(6,4);
        path.lineTo(28,95);
        path.lineTo(50,8);
        path.lineTo(72,95);
        path.lineTo(94,4);
        break;
      case 'X':
        path.moveTo(9,4);
        path.lineTo(91,96);
        path.moveTo(91,4);
        path.lineTo(9,96);
        break;
      case 'Y':
        path.moveTo(8,4);
        path.lineTo(50,52);
        path.lineTo(92,4);
        path.moveTo(50,52);
        path.lineTo(50,96);
        break;
      case 'Z':
        path.moveTo(5,6);
        path.lineTo(94,6);
        path.lineTo(6,94);
        path.lineTo(95,94);
        break;
      case 'a':
        path.moveTo(16,28);
        path.cubicTo(21,0,86,0,86,33);
        path.lineTo(86,80);
        path.lineTo(90,95);
        path.moveTo(86,46);
        path.cubicTo(28,39,10,55,10,72);
        path.cubicTo(10,104,69,95,86,76);
        break;
      case 'b':
        path.moveTo(10,3);
        path.lineTo(10,96);
        path.moveTo(10,45);
        path.cubicTo(30,18,90,21,90,64);
        path.cubicTo(90,104,29,103,10,84);
        break;
      case 'c':
        path.moveTo(90,33);
        path.cubicTo(80,-4,10,-2,10,50);
        path.cubicTo(10,101,80,105,90,67);
        break;
      case 'd':
        path.moveTo(90,45);
        path.cubicTo(70,18,10,21,10,64);
        path.cubicTo(10,104,71,103,90,84);
        path.moveTo(90,3);
        path.lineTo(90,96);
        break;
      case 'e':
        path.moveTo(10,48);
        path.lineTo(90,48);
        path.cubicTo(90,-7,10,-6,10,50);
        path.cubicTo(10,99,66,101,89,79);
        break;
      case 'f':
        path.moveTo(44,97);
        path.lineTo(44,24);
        path.cubicTo(44,6,70,4,94,7);
        path.moveTo(5,35);
        path.lineTo(86,35);
        break;
      case 'g':
        path.moveTo(89,18);
        path.cubicTo(67,-4,10,2,10,36);
        path.cubicTo(10,73,66,74,89,55);
        path.moveTo(89,5);
        path.lineTo(89,69);
        path.cubicTo(89,97,46,101,16,85);
        break;
      case 'h':
        path.moveTo(11,3);
        path.lineTo(11,97);
        path.moveTo(11,46);
        path.cubicTo(29,23,89,19,89,51);
        path.lineTo(89,97);
        break;
      case 'i':
        path.moveTo(50,30);
        path.lineTo(50,96);
        break;
      case 'j':
        path.moveTo(72,23);
        path.lineTo(72,79);
        path.cubicTo(72,94,44,97,9,94);
        break;
      case 'k':
        path.moveTo(10,3);
        path.lineTo(10,96);
        path.moveTo(89,32);
        path.lineTo(11,70);
        path.moveTo(45,54);
        path.lineTo(92,96);
        break;
      case 'l':
        path.moveTo(50,4);
        path.lineTo(50,96);
        break;
      case 'm':
        path.moveTo(7,5);
        path.lineTo(7,96);
        path.moveTo(7,26);
        path.cubicTo(16,1,49,0,49,30);
        path.lineTo(49,96);
        path.moveTo(49,26);
        path.cubicTo(60,1,93,0,93,30);
        path.lineTo(93,96);
        break;
      case 'n':
        path.moveTo(11,5);
        path.lineTo(11,96);
        path.moveTo(11,26);
        path.cubicTo(31,1,89,-2,89,34);
        path.lineTo(89,96);
        break;
      case 'o':
        path.moveTo(50,8);
        path.cubicTo(-3,8,-3,92,50,92);
        path.cubicTo(103,92,103,8,50,8);
        break;
      case 'p':
        path.moveTo(10,4);
        path.lineTo(10,97);
        path.moveTo(10,18);
        path.cubicTo(30,-3,90,0,90,36);
        path.cubicTo(90,73,30,74,10,54);
        break;
      case 'q':
        path.moveTo(90,18);
        path.cubicTo(70,-3,10,0,10,36);
        path.cubicTo(10,73,70,74,90,54);
        path.moveTo(90,4);
        path.lineTo(90,97);
        break;
      case 'r':
        path.moveTo(17,5);
        path.lineTo(17,96);
        path.moveTo(17,28);
        path.cubicTo(34,9,57,6,94,10);
        break;
      case 's':
        path.moveTo(87,30);
        path.cubicTo(87,0,13,0,13,27);
        path.cubicTo(13,53,87,44,87,72);
        path.cubicTo(87,100,12,99,12,69);
        break;
      case 't':
        path.moveTo(41,4);
        path.lineTo(41,75);
        path.cubicTo(41,93,65,95,93,92);
        path.moveTo(6,24);
        path.lineTo(85,24);
        break;
      case 'u':
        path.moveTo(11,4);
        path.lineTo(11,67);
        path.cubicTo(11,100,69,99,89,74);
        path.moveTo(89,4);
        path.lineTo(89,96);
        break;
      case 'v':
        path.moveTo(10,5);
        path.lineTo(50,94);
        path.lineTo(90,5);
        break;
      case 'w':
        path.moveTo(7,5);
        path.lineTo(28,94);
        path.lineTo(50,10);
        path.lineTo(72,94);
        path.lineTo(93,5);
        break;
      case 'x':
        path.moveTo(10,5);
        path.lineTo(90,95);
        path.moveTo(90,5);
        path.lineTo(10,95);
        break;
      case 'y':
        path.moveTo(10,4);
        path.lineTo(49,68);
        path.moveTo(90,4);
        path.lineTo(42,82);
        path.cubicTo(36,94,21,96,6,94);
        break;
      case 'z':
        path.moveTo(6,8);
        path.lineTo(91,8);
        path.lineTo(9,92);
        path.lineTo(95,92);
        break;
    }
    return path;
 }
 final Path arrows=new Path(), starts=new Path();
 final Paint marker=new Paint(Paint.ANTI_ALIAS_FLAG);
 final Paint erase=new Paint(Paint.ANTI_ALIAS_FLAG);
 int arrowLevel=-1,arrowStage=-1,arrowWidth,arrowHeight;
 float radius;

 void prepareArrows(){
    int w=getWidth(),h=getHeight();
    if(arrowLevel==level && arrowStage==stage && arrowWidth==w && arrowHeight==h)return;
    arrowLevel=level; arrowStage=stage; arrowWidth=w; arrowHeight=h;
    arrows.reset(); starts.reset();
    String text=target();
    float em=font.getTextSize();
    radius=Math.min(em*.046f,12*getResources().getDisplayMetrics().density);
    if(radius<=0)return;
    float x=(w-font.measureText(text))/2;
    float[] widths=new float[text.length()];
    font.getTextWidths(text,widths);
    for(int i=0;i<text.length();i++){
       String ch=text.substring(i,i+1);
       char letter=java.text.Normalizer.normalize(ch,java.text.Normalizer.Form.NFD).charAt(0);
       Path glyph=new Path();
       font.getTextPath(String.valueOf(letter),0,1,x,base,glyph);
       x+=widths[i];
       if(ch.equals(" "))continue;
       RectF box=new RectF();
       glyph.computeBounds(box,true);
       if(box.isEmpty())continue;
       if(letter=='.'){starts.addCircle(box.centerX(),box.centerY(),radius,Path.Direction.CW);continue;}
       Path path=strokes(letter);
       Matrix fit=new Matrix();
       fit.setRectToRect(new RectF(0,0,100,100),box,Matrix.ScaleToFit.FILL);
       path.transform(fit);
       markPath(path);
       if(letter=='i'||letter=='j'){
          starts.addCircle(box.left+box.width()*(letter=='i'?.5f:.72f),box.top+em*.05f,radius,Path.Direction.CW);
       }
       if(ch.equals("ã")||ch.equals("Ã")){
          float y=box.top-em*.085f;
          Path tilde=new Path();
          tilde.moveTo(box.centerX()-em*.14f,y);
          tilde.cubicTo(box.centerX()-em*.06f,y-em*.12f,box.centerX()+em*.06f,y+em*.12f,box.centerX()+em*.14f,y);
          markPath(tilde);
       }
    }
    erase.setStyle(Paint.Style.STROKE);
    erase.setStrokeCap(Paint.Cap.ROUND);
    erase.setStrokeJoin(Paint.Join.ROUND);
    erase.setStrokeWidth(Math.max(radius*2.9f,4*getResources().getDisplayMetrics().density));
    erase.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
 }

 void markPath(Path path){
    PathMeasure pm=new PathMeasure(path,false);
    float[] pos=new float[2],tan=new float[2];
    do{
       float length=pm.getLength();
       if(length<=0 || !pm.getPosTan(0,pos,tan))continue;
       starts.addCircle(pos[0],pos[1],radius*.77f,Path.Direction.CW);
       int count=Math.max(1,Math.round(length/(radius*4.3f)));
       for(int k=0;k<count;k++){
          float dist=(k+.78f)*length/count;
          if(!pm.getPosTan(dist,pos,tan))continue;
          float dx=tan[0]*radius,dy=tan[1]*radius;
          arrows.moveTo(pos[0]+dx,pos[1]+dy);
          arrows.lineTo(pos[0]-dx*.72f-dy*.86f,pos[1]-dy*.72f+dx*.86f);
          arrows.lineTo(pos[0]-dx*.28f,pos[1]-dy*.28f);
          arrows.lineTo(pos[0]-dx*.72f+dy*.86f,pos[1]-dy*.72f-dx*.86f);
          arrows.close();
       }
    }while(pm.nextContour());
 }

 void drawDirections(Canvas canvas){
    prepareArrows();
    // Isolate the hints. Ink removes only touched pixels, including partial arrows.
    int layer=canvas.saveLayer(0,0,getWidth(),getHeight(),null);
    marker.setColor(0xff1452a0);
    canvas.drawPath(arrows,marker);
    marker.setColor(0xff087244);
    canvas.drawPath(starts,marker);
    canvas.drawPath(ink,erase);
    canvas.restoreToCount(layer);
 }
 final Paint font=new Paint(Paint.ANTI_ALIAS_FLAG);
 final Path guide=new Path();
 float base,top,middle,bottom;
 void layoutGuide(){
    float w=getWidth(),h=getHeight();
    font.setTypeface(Typeface.SANS_SERIF);
    font.setFontFeatureSettings("'kern' 0, 'liga' 0");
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
     drawDirections(c);
   }
   p.setStyle(Paint.Style.STROKE);
   p.setStrokeWidth(2.7f*density);
   p.setStrokeCap(Paint.Cap.ROUND);
   p.setStrokeJoin(Paint.Join.ROUND);
   p.setColor(0xff184c35);
   c.drawPath(ink,p);
 }
 int quality(){int w=getWidth(),h=getHeight();if(w<1||h<1)return 0;Bitmap a=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888),b=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888);Canvas ca=new Canvas(a),cb=new Canvas(b);ca.scale(128f/w,128f/h);cb.scale(128f/w,128f/h);Paint q=new Paint(3);q.setColor(-1);q.setStyle(Paint.Style.FILL);Path m=model();ca.drawPath(m,q);q.setStyle(Paint.Style.STROKE);q.setStrokeWidth(Math.max(5,font.getTextSize()*.095f));q.setStrokeCap(Paint.Cap.ROUND);cb.drawPath(ink,q);int target=0,drawn=0,over=0;for(int y=0;y<128;y++)for(int x=0;x<128;x++){boolean aa=Color.alpha(a.getPixel(x,y))>64,bb=Color.alpha(b.getPixel(x,y))>64;if(aa)target++;if(bb)drawn++;if(aa&&bb)over++;}a.recycle();b.recycle();return target+drawn==0?0:Math.min(100,200*over/(target+drawn));}
 public boolean onTouchEvent(MotionEvent e){int a=e.getActionMasked(),i=e.getActionIndex();if((a==MotionEvent.ACTION_DOWN||a==MotionEvent.ACTION_POINTER_DOWN)&&e.getToolType(i)==MotionEvent.TOOL_TYPE_STYLUS){pen=e.getPointerId(i);ink.moveTo(e.getX(i),e.getY(i));ink.rLineTo(.01f,0);points++;}else if(a==MotionEvent.ACTION_MOVE&&pen!=-1){i=e.findPointerIndex(pen);if(i>=0){for(int j=0;j<e.getHistorySize();j++){ink.lineTo(e.getHistoricalX(i,j),e.getHistoricalY(i,j));points++;}ink.lineTo(e.getX(i),e.getY(i));points++;}}else if(a==MotionEvent.ACTION_CANCEL||((a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_POINTER_UP)&&e.getPointerId(i)==pen)){if(a!=MotionEvent.ACTION_CANCEL && pen>=0)ink.lineTo(e.getX(i),e.getY(i));pen=-1;}invalidate();return true;}
 }
}