package com.masjidfund.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.*;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class MainActivity extends Activity {
 private FirebaseAuth auth; private FirebaseFirestore db;
 private LinearLayout root; private EditText email,password;
 private String page="login",masjidId="",masjidName="",currency="INR",role="";
 private long monthlyMinor=0; private int languageIndex=0;
 private Calendar selectedMonth=Calendar.getInstance();
 private static final int GREEN=Color.rgb(18,88,72),BLUE=Color.rgb(38,101,208),PURPLE=Color.rgb(123,70,180),GOLD=Color.rgb(161,113,14),ORANGE=Color.rgb(218,111,25),RED=Color.rgb(174,57,69);
 private static final String[] LANGUAGES={"English","العربية","اردو","हिन्दी","தமிழ்","Français","Español","Português","Deutsch","Türkçe","فارسی","Русский","Kiswahili","Soomaali","বাংলা","മലയാളം","ಕನ್ನಡ","తెలుగు","मराठी","ગુજરાતી","ਪੰਜਾਬੀ","Bahasa Indonesia","Bahasa Melayu","ไทย","中文","日本語","한국어","Italiano","Nederlands","বাংলা (বাংলাদেশ)"};
 // Localized financial headings. Other forms still use English until translated resources are added.
 private static final String[][] LABELS={
 {"Balance in hand","Collected this month","Friday collection","Other donations","Total spent","Total income","families paid"},
 {"الرصيد المتاح","المحصّل هذا الشهر","تبرعات الجمعة","تبرعات أخرى","إجمالي المصروفات","إجمالي الدخل","أسر دفعت"},
 {"دستیاب رقم","اس ماہ کی وصولی","جمعہ کا چندہ","دیگر عطیات","کل اخراجات","کل آمدنی","خاندانوں نے ادا کیا"},
 {"उपलब्ध शेष","इस महीने संग्रह","शुक्रवार संग्रह","अन्य दान","कुल खर्च","कुल आय","परिवारों ने भुगतान किया"},
 {"இருப்பு தொகை","இந்த மாத வசூல்","வெள்ளி வசூல்","பிற நன்கொடைகள்","மொத்த செலவு","மொத்த வரவு","குடும்பங்கள் செலுத்தினர்"},
 {"Solde disponible","Collecté ce mois","Collecte du vendredi","Autres dons","Dépenses totales","Revenus totaux","familles ont payé"},
 {"Saldo disponible","Recaudado este mes","Colecta del viernes","Otras donaciones","Gasto total","Ingresos totales","familias pagaron"},
 {"Saldo disponível","Arrecadado neste mês","Coleta de sexta","Outras doações","Despesa total","Receita total","famílias pagaram"},
 {"Verfügbarer Saldo","Diesen Monat erhalten","Freitagskollekte","Andere Spenden","Gesamtausgaben","Gesamteinnahmen","Familien haben bezahlt"},
 {"Kullanılabilir bakiye","Bu ay toplanan","Cuma bağışları","Diğer bağışlar","Toplam gider","Toplam gelir","aile ödedi"},
 {"موجودی قابل استفاده","دریافتی این ماه","کمک‌های جمعه","سایر کمک‌ها","کل هزینه","کل درآمد","خانواده پرداخت کردند"},
 {"Доступный остаток","Собрано за месяц","Пятничные сборы","Другие пожертвования","Всего расходов","Всего доходов","семей оплатили"},
 {"Salio iliyopo","Kilichokusanywa mwezi huu","Michango ya Ijumaa","Michango mingine","Jumla ya matumizi","Jumla ya mapato","familia zimelipa"},
 {"Hadhaaga jira","La ururiyey bishan","Ururinta Jimcaha","Deeqo kale","Wadarta kharashka","Wadarta dakhliga","qoys ayaa bixiyey"},
 {"উপলব্ধ ব্যালেন্স","এই মাসে সংগ্রহ","শুক্রবারের সংগ্রহ","অন্যান্য অনুদান","মোট ব্যয়","মোট আয়","পরিবার পরিশোধ করেছে"},
 {"ലഭ്യമായ ബാലൻസ്","ഈ മാസത്തെ വരവ്","വെള്ളിയാഴ്ച പിരിവ്","മറ്റ് സംഭാവനകൾ","ആകെ ചെലവ്","ആകെ വരുമാനം","കുടുംബങ്ങൾ അടച്ചു"},
 {"ಲಭ್ಯವಿರುವ ಬಾಕಿ","ಈ ತಿಂಗಳ ಸಂಗ್ರಹ","ಶುಕ್ರವಾರದ ಸಂಗ್ರಹ","ಇತರೆ ದೇಣಿಗೆಗಳು","ಒಟ್ಟು ವೆಚ್ಚ","ಒಟ್ಟು ಆದಾಯ","ಕುಟುಂಬಗಳು ಪಾವತಿಸಿದ್ದಾರೆ"},
 {"అందుబాటులో ఉన్న నిల్వ","ఈ నెల వసూలు","శుక్రవారం వసూలు","ఇతర విరాళాలు","మొత్తం ఖర్చు","మొత్తం ఆదాయం","కుటుంబాలు చెల్లించాయి"},
 {"उपलब्ध शिल्लक","या महिन्यातील जमा","शुक्रवार संकलन","इतर देणग्या","एकूण खर्च","एकूण उत्पन्न","कुटुंबांनी भरले"},
 {"ઉપલબ્ધ બેલેન્સ","આ મહિનાની વસૂલાત","શુક્રવારની વસૂલાત","અન્ય દાન","કુલ ખર્ચ","કુલ આવક","પરિવારોએ ચૂકવ્યું"},
 {"ਉਪਲਬਧ ਬਕਾਇਆ","ਇਸ ਮਹੀਨੇ ਇਕੱਠਾ","ਸ਼ੁੱਕਰਵਾਰ ਇਕੱਠਾ","ਹੋਰ ਦਾਨ","ਕੁੱਲ ਖਰਚ","ਕੁੱਲ ਆਮਦਨ","ਪਰਿਵਾਰਾਂ ਨੇ ਭੁਗਤਾਨ ਕੀਤਾ"},
 {"Saldo tersedia","Terkumpul bulan ini","Kolekte Jumat","Donasi lainnya","Total pengeluaran","Total pemasukan","keluarga membayar"},
 {"Baki tersedia","Kutipan bulan ini","Kutipan Jumaat","Derma lain","Jumlah belanja","Jumlah pendapatan","keluarga membayar"},
 {"ยอดคงเหลือ","เก็บได้เดือนนี้","เงินบริจาควันศุกร์","เงินบริจาคอื่น","รายจ่ายรวม","รายรับรวม","ครอบครัวจ่ายแล้ว"},
 {"可用余额","本月收入","周五募捐","其他捐款","总支出","总收入","家庭已缴费"},
 {"利用可能残高","今月の集金","金曜の寄付","その他の寄付","総支出","総収入","世帯が支払済み"},
 {"사용 가능 잔액","이번 달 모금","금요일 모금","기타 기부","총지출","총수입","가구 납부"},
 {"Saldo disponibile","Raccolto questo mese","Raccolta del venerdì","Altre donazioni","Spese totali","Entrate totali","famiglie hanno pagato"},
 {"Beschikbaar saldo","Deze maand ontvangen","Vrijdagcollecte","Overige donaties","Totale uitgaven","Totale inkomsten","gezinnen betaald"},
 {"উপলব্ধ ব্যালেন্স","এই মাসে সংগ্রহ","শুক্রবারের সংগ্রহ","অন্যান্য অনুদান","মোট ব্যয়","মোট আয়","পরিবার পরিশোধ করেছে"}
 };
 @Override public void onCreate(Bundle state){super.onCreate(state);getWindow().setStatusBarColor(GREEN);auth=FirebaseAuth.getInstance();db=FirebaseFirestore.getInstance();
  languageIndex=getPreferences(Context.MODE_PRIVATE).getInt("language",0);if(languageIndex<0||languageIndex>=LANGUAGES.length)languageIndex=0;
  FirebaseUser u=auth.getCurrentUser();if(u==null)loginScreen();else u.reload().addOnCompleteListener(this,t->{FirebaseUser c=auth.getCurrentUser();if(t.isSuccessful()&&c!=null&&c.isEmailVerified())dashboard();else{auth.signOut();loginScreen();}});
 }
 private GradientDrawable shape(int c){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(16));return d;}
 private GradientDrawable heroShape(){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{Color.rgb(12,75,65),Color.rgb(22,105,86)});d.setCornerRadius(dp(22));return d;}
 private GradientDrawable outline(){GradientDrawable d=shape(Color.WHITE);d.setStroke(1,Color.rgb(211,224,219));return d;}
 private LinearLayout.LayoutParams margins(){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,8,0,8);return p;}
 private void screen(String id,String title,String subtitle){page=id;ScrollView s=new ScrollView(this);s.setFillViewport(true);s.setBackgroundColor(Color.rgb(243,247,245));root=new LinearLayout(this);root.setOrientation(1);root.setPadding(22,22,22,32);s.addView(root);setContentView(s);TextView h=new TextView(this);h.setText(title);h.setTextSize(24);h.setTypeface(null,Typeface.BOLD);h.setTextColor(Color.WHITE);h.setGravity(Gravity.CENTER);h.setPadding(15,25,15,25);h.setBackground(heroShape());root.addView(h,margins());text(subtitle);}
 private void text(String s){TextView t=new TextView(this);t.setText(s);t.setTextSize(16);t.setTextColor(Color.rgb(25,65,54));t.setPadding(10,12,10,12);root.addView(t,margins());}
 private EditText field(String hint,int type){EditText e=new EditText(this);e.setHint(hint);e.setInputType(type);e.setSingleLine(true);e.setTextSize(16);e.setPadding(18,17,18,17);e.setBackground(outline());root.addView(e,margins());return e;}
 private void button(String s,int c,View.OnClickListener a){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(15);b.setTextColor(Color.WHITE);b.setBackground(shape(c));b.setMinimumHeight(54);b.setOnClickListener(a);root.addView(b,margins());}
 private void message(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 private String val(EditText e){return e.getText().toString().trim();}
 private String err(Exception e){return e==null||e.getLocalizedMessage()==null?"Please retry":e.getLocalizedMessage();}
 private String uid(){return auth.getUid()==null?"":auth.getUid();}
 private boolean selected(){if(masjidId.isEmpty()){message("Select your Masjid first");chooseMasjid();return false;}return true;}
 private boolean manager(){return role.equals("admin")||role.equals("treasurer");}
 private String amount(long n){return ("INR".equals(currency)?"₹":currency+" ")+BigDecimal.valueOf(n,2).toPlainString();}
 private Long parseAmount(String s){try{BigDecimal a=new BigDecimal(s).setScale(2);if(a.signum()<=0||a.compareTo(new BigDecimal("999999999999.99"))>0)return null;return a.movePointRight(2).longValueExact();}catch(Exception e){return null;}}
 private String month(){return new SimpleDateFormat("yyyy-MM",Locale.US).format(new Date());}
 private String viewedMonth(){return new SimpleDateFormat("yyyy-MM",Locale.US).format(selectedMonth.getTime());}
 private void home(){button("Back to Dashboard",GREEN,v->dashboard());}
 private void loginScreen(){screen("login","🕌 MASJID FUND","Worldwide Masjid Management | Secure Email Login");text("Assalamu Alaikum!");
  email=field("Email address",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);password=field("Password",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
  button("Login",GREEN,v->{String e=val(email),p=password.getText().toString();if(e.isEmpty()||p.isEmpty()){message("Enter email and password");return;}auth.signInWithEmailAndPassword(e,p).addOnCompleteListener(this,t->{if(!t.isSuccessful()){message(err(t.getException()));return;}FirebaseUser u=auth.getCurrentUser();if(u==null){loginScreen();return;}u.reload().addOnCompleteListener(this,r->{if(r.isSuccessful()&&u.isEmailVerified())dashboard();else{auth.signOut();message("Verify your email first");loginScreen();}});});});
  button("Create Account",BLUE,v->{String e=val(email),p=password.getText().toString();if(e.isEmpty()||p.length()<6){message("Enter email and password of at least 6 characters");return;}auth.createUserWithEmailAndPassword(e,p).addOnCompleteListener(this,t->{if(!t.isSuccessful()){message(err(t.getException()));return;}FirebaseUser u=auth.getCurrentUser();if(u!=null)u.sendEmailVerification().addOnCompleteListener(this,r->{message(r.isSuccessful()?"Verification email sent":err(r.getException()));auth.signOut();loginScreen();});});});
  button("Forgot Password",ORANGE,v->{String e=val(email);if(e.isEmpty()){message("Enter email");return;}auth.sendPasswordResetEmail(e).addOnCompleteListener(this,t->message(t.isSuccessful()?"Password reset email requested":err(t.getException())));});
  button("Resend Verification Email",PURPLE,v->{String e=val(email),p=password.getText().toString();if(e.isEmpty()||p.isEmpty()){message("Enter email and password");return;}auth.signInWithEmailAndPassword(e,p).addOnCompleteListener(this,t->{if(!t.isSuccessful()){message(err(t.getException()));return;}FirebaseUser u=auth.getCurrentUser();if(u!=null)u.sendEmailVerification().addOnCompleteListener(this,r->{message(r.isSuccessful()?"Verification email sent":err(r.getException()));auth.signOut();loginScreen();});});});text("Mobile OTP remains disabled pending crash investigation.");
 }
 // Dashboard matches the compact green/white reference layout.
 private TextView makeText(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
 private void dashboard(){
  page="dashboard";
  LinearLayout shell=new LinearLayout(this);shell.setOrientation(LinearLayout.VERTICAL);
  shell.setBackgroundColor(Color.rgb(242,246,244));
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);
  root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(18,18,18,18);
  scroll.addView(root);
  shell.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  addBottomNavigation(shell);
  setContentView(shell);

  LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);
  TextView brand=makeText("⌂  "+(masjidName.isEmpty()?"Masjid Maintenance Fund":masjidName),16,Color.rgb(4,57,46),true);
  brand.setMaxLines(2);brand.setOnClickListener(v->managementMenu());
  top.addView(brand,new LinearLayout.LayoutParams(0,-2,1f));
  TextView badge=makeText(role.isEmpty()?"USER":role.toUpperCase(Locale.US),10,GREEN,true);
  badge.setPadding(7,7,7,7);badge.setBackground(outline());top.addView(badge);
  Spinner lang=new Spinner(this);
  ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,LANGUAGES);
  lang.setAdapter(adapter);lang.setSelection(languageIndex);
  LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(dp(112),dp(44));sp.setMargins(dp(5),0,0,0);
  top.addView(lang,sp);
  lang.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
   public void onNothingSelected(android.widget.AdapterView<?> p){}
   public void onItemSelected(android.widget.AdapterView<?> p,View v,int position,long id){
    if(position!=languageIndex){languageIndex=position;
     getPreferences(Context.MODE_PRIVATE).edit().putInt("language",position).apply();dashboard();}
   }
  });
  root.addView(top,margins());
  TextView greeting=makeText("Assalamu Alaikum  •  Your community, your trust",12,Color.rgb(91,121,109),false);greeting.setPadding(dp(3),dp(4),0,0);root.addView(greeting);

  LinearLayout monthRow=new LinearLayout(this);monthRow.setGravity(Gravity.CENTER_VERTICAL);
  monthRow.setPadding(0,dp(9),0,dp(7));
  TextView prev=monthArrow("‹");prev.setOnClickListener(v->{selectedMonth.add(Calendar.MONTH,-1);dashboard();});
  monthRow.addView(prev,new LinearLayout.LayoutParams(dp(38),dp(40)));
  TextView monthTitle=makeText(new SimpleDateFormat("MMMM yyyy",Locale.ENGLISH).format(selectedMonth.getTime()),17,Color.BLACK,true);
  monthTitle.setGravity(Gravity.CENTER);monthRow.addView(monthTitle,new LinearLayout.LayoutParams(0,dp(40),1));
  TextView next=monthArrow("›");next.setOnClickListener(v->{selectedMonth.add(Calendar.MONTH,1);dashboard();});
  monthRow.addView(next,new LinearLayout.LayoutParams(dp(38),dp(40)));
  root.addView(monthRow,margins());

  LinearLayout summary=new LinearLayout(this);summary.setOrientation(LinearLayout.VERTICAL);
  root.addView(summary,margins());
  if(masjidId.isEmpty()){
   LinearLayout empty=new LinearLayout(this);empty.setOrientation(1);empty.setPadding(18,24,18,24);
   empty.setBackground(heroShape());
   TextView msg=makeText("Select your Masjid to load its financial summary.",16,Color.WHITE,false);
   empty.addView(msg);summary.addView(empty);
   button("Select / Join Masjid",BLUE,v->chooseMasjid());
  }else loadSummary(summary,masjidId,viewedMonth());
  button("Add → Members",GREEN,v->members());
  TextView menuLink=makeText("☰  All management options",12,GREEN,false);menuLink.setGravity(Gravity.CENTER);menuLink.setPadding(8,8,8,8);menuLink.setOnClickListener(v->managementMenu());root.addView(menuLink);
 }
 private int dp(int value){return (int)(value*getResources().getDisplayMetrics().density+0.5f);}
 private TextView monthArrow(String symbol){
  TextView t=makeText(symbol,24,GREEN,true);t.setGravity(Gravity.CENTER);
  t.setBackground(outline());t.setClickable(true);t.setFocusable(true);return t;
 }
 private void addBottomNavigation(LinearLayout shell){
  LinearLayout bar=new LinearLayout(this);bar.setOrientation(LinearLayout.HORIZONTAL);
  bar.setPadding(dp(3),dp(5),dp(3),dp(4));bar.setBackgroundColor(Color.WHITE);
  addNavItem(bar,"⌂","Home",()->dashboard());
  addNavItem(bar,"▣","Monthly",()->paymentRegister());
  addNavItem(bar,"☾","Friday",()->transactionForm("friday_collections"));
  addNavItem(bar,"♡","Other chanda",()->donations());
  addNavItem(bar,"▤","Spent",()->transactionForm("expenses"));
  addNavItem(bar,"♧","Members",()->members());
  shell.addView(bar,new LinearLayout.LayoutParams(-1,dp(62)));
 }
 private void addNavItem(LinearLayout bar,String icon,String title,Runnable action){
  LinearLayout item=new LinearLayout(this);item.setOrientation(1);item.setGravity(Gravity.CENTER);
  TextView symbol=makeText(icon,23,GREEN,false);symbol.setGravity(Gravity.CENTER);
  TextView caption=makeText(title,10,GREEN,false);caption.setGravity(Gravity.CENTER);
  caption.setSingleLine(true);caption.setTextSize(9);
  item.addView(symbol);item.addView(caption);
  item.setClickable(true);item.setFocusable(true);item.setContentDescription(title);
  item.setOnClickListener(v->action.run());
  bar.addView(item,new LinearLayout.LayoutParams(0,-1,1));
 }
 private void managementMenu(){screen("menu","🕌 MANAGEMENT MENU",masjidName.isEmpty()?"Select a Masjid first":masjidName);
  button("Register New Masjid",GREEN,v->registerMasjid());button("Select / Join Masjid",BLUE,v->chooseMasjid());
  button("Members & Committee",PURPLE,v->members());button("Fixed Monthly Contribution",GOLD,v->monthlyScreen());
  button("Paid / Not Paid Register",GREEN,v->paymentRegister());button("Donations",BLUE,v->donations());
  button("Friday Collections & Expenses",ORANGE,v->otherTransactions());button("Financial Reports",RED,v->reports());
  button("Administration",PURPLE,v->administration());
  text("Your Firebase UID (share privately with administrator):\n"+uid());
  button("Logout",Color.DKGRAY,v->{auth.signOut();masjidId="";role="";loginScreen();});home();
 }
 private void loadSummary(LinearLayout target,String id,String period){target.removeAllViews();target.addView(makeText("Loading financial summary...",14,GREEN,false));
  String[] collections={"donations","contributions","friday_collections","expenses","payments","members"};
  long[] all=new long[5],monthly=new long[5];int[] counts={0,0};boolean[] failed={false};AtomicInteger completed=new AtomicInteger(0);
  for(int i=0;i<6;i++){final int k=i;db.collection("masjids").document(id).collection(collections[i]).get().addOnSuccessListener(q->{
    if(k==5){counts[1]=q.size();}else{long total=0,inPeriod=0;for(QueryDocumentSnapshot d:q){
      if(k==4&&!"paid".equals(d.getString("status")))continue;
      Long a=d.getLong("amountMinor");if(a==null||a<0)continue;
      try{total=Math.addExact(total,a);boolean matches=false;
        if(k==4){matches=period.equals(d.getString("month"));if(matches)counts[0]++;}
        else{com.google.firebase.Timestamp ts=d.getTimestamp("createdAt");matches=ts!=null&&period.equals(new SimpleDateFormat("yyyy-MM",Locale.US).format(ts.toDate()));}
        if(matches)inPeriod=Math.addExact(inPeriod,a);
      }catch(ArithmeticException ex){failed[0]=true;}
    }all[k]=total;monthly[k]=inPeriod;}
    if(completed.incrementAndGet()==6)renderSummary(target,id,period,all,monthly,counts,failed[0]);
   }).addOnFailureListener(e->{failed[0]=true;if(completed.incrementAndGet()==6)renderSummary(target,id,period,all,monthly,counts,true);});}
 }
 private void renderSummary(LinearLayout target,String id,String period,long[] all,long[] monthly,int[] counts,boolean failed){
  if(!"dashboard".equals(page)||!id.equals(masjidId)||!period.equals(viewedMonth()))return;
  target.removeAllViews();if(failed){target.addView(makeText("Unable to load all financial data. Please reopen dashboard.",15,RED,false));return;}
  try{long income=Math.addExact(Math.addExact(Math.addExact(all[0],all[1]),all[2]),all[4]);long balance=Math.subtractExact(income,all[3]);
    long collected=Math.addExact(Math.addExact(Math.addExact(monthly[0],monthly[1]),monthly[2]),monthly[4]);
    String[] labels=LABELS[languageIndex];
    LinearLayout greenCard=new LinearLayout(this);greenCard.setOrientation(1);greenCard.setPadding(20,22,20,20);greenCard.setBackground(heroShape());greenCard.setElevation(dp(5));
    LinearLayout columns=new LinearLayout(this);columns.setOrientation(0);
    LinearLayout left=new LinearLayout(this);left.setOrientation(1);left.addView(makeText(labels[0],13,Color.WHITE,false));left.addView(makeText(amount(balance),27,Color.WHITE,true));left.addView(makeText("All time",12,Color.rgb(193,226,215),false));
    LinearLayout right=new LinearLayout(this);right.setOrientation(1);right.setPadding(12,0,0,0);right.addView(makeText(labels[1],13,Color.WHITE,false));right.addView(makeText(amount(collected),27,Color.WHITE,true));
    columns.addView(left,new LinearLayout.LayoutParams(0,-2,1));columns.addView(right,new LinearLayout.LayoutParams(0,-2,1));greenCard.addView(columns);
    ProgressBar progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setMax(Math.max(1,counts[1]));progress.setProgress(Math.min(counts[0],counts[1]));
    LinearLayout.LayoutParams progressParams=margins();progressParams.topMargin=20;greenCard.addView(progress,progressParams);
    progress.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.rgb(221,188,104)));
    progress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(80,145,127)));
    TextView paid=makeText(counts[0]+" of "+counts[1]+" "+labels[6]+"   ›",13,Color.WHITE,true);paid.setPadding(0,7,0,0);greenCard.addView(paid);
    greenCard.setOnClickListener(v->showPayments(period));target.addView(greenCard,margins());
    LinearLayout row=new LinearLayout(this);row.setOrientation(0);
    long[] values={monthly[2],monthly[0],monthly[3]};
    for(int i=0;i<3;i++){LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(10,15,7,15);card.setBackground(outline());card.setElevation(dp(2));
      card.addView(makeText(labels[i+2],12,GREEN,false));card.addView(makeText(amount(values[i]),17,i==0?GOLD:Color.BLACK,true));
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-2,1);cp.setMargins(3,0,3,0);row.addView(card,cp);}
    target.addView(row,margins());
    TextView note=makeText("Selected month: "+period+" | Total income (all time): "+amount(income)+" | Expenses this month: "+amount(monthly[3]),12,GREEN,false);target.addView(note,margins());
    // This month uses payment month for monthly contributions and createdAt for other records.
    // Balance is all-time, without opening balances. Avoid duplicate legacy contributions.
  }catch(ArithmeticException e){target.addView(makeText("Financial totals exceed supported range.",15,RED,false));}
 }
 private void registerMasjid(){screen("register","🕌 REGISTER MASJID","The registering account becomes the administrator.");
  EditText name=field("Masjid Name",1),country=field("Country",1),state=field("State / Province",1),city=field("City",1),address=field("Address",1),phone=field("Contact number",3),cur=field("Currency code: INR / USD / AED",1);cur.setText("INR");
  button("Save Masjid",GREEN,v->{String n=val(name),c=val(country),ct=val(city),cc=val(cur).toUpperCase(Locale.US);
   if(n.isEmpty()||c.isEmpty()||ct.isEmpty()||!cc.matches("[A-Z]{3}")||n.length()>150||c.length()>100||ct.length()>100||val(state).length()>100||val(address).length()>500||val(phone).length()>30){message("Check Masjid details and currency");return;}
   DocumentReference ref=db.collection("masjids").document();Map<String,Object> m=new HashMap<>();m.put("name",n);m.put("country",c);m.put("state",val(state));m.put("city",ct);m.put("address",val(address));m.put("phone",val(phone));m.put("currency",cc);m.put("adminUid",uid());m.put("createdAt",FieldValue.serverTimestamp());
   ref.set(m).addOnSuccessListener(x->{masjidId=ref.getId();masjidName=n;currency=cc;role="admin";monthlyMinor=0;message("Masjid registered. Save ID: "+masjidId);dashboard();}).addOnFailureListener(e->message(err(e)));
  });home();
 }
 private void chooseMasjid(){screen("choose","🏛 SELECT MASJID","Administrators: select from your Masjids. Members: enter your Masjid ID.");
  EditText id=field("Masjid ID",1);button("Open Masjid by ID",BLUE,v->{String requested=val(id);if(requested.isEmpty()){message("Enter Masjid ID");return;}loadMasjid(requested);});
  button("My Registered Masjids",GREEN,v->{db.collection("masjids").whereEqualTo("adminUid",uid()).get().addOnSuccessListener(q->{screen("choose","🏛 MY MASJIDS","Select a Masjid");if(q.isEmpty())text("No Masjids registered by this account.");for(QueryDocumentSnapshot d:q){String n=d.getString("name");button(n==null?d.getId():n,GREEN,w->loadMasjid(d.getId()));}home();}).addOnFailureListener(e->message(err(e)));});home();
 }
 private void loadMasjid(String id){db.collection("masjids").document(id).get().addOnSuccessListener(d->{if(!d.exists()){message("Masjid not found or access denied");return;}
  String n=d.getString("name"),c=d.getString("currency"),owner=d.getString("adminUid");if(uid().equals(owner)){selectMasjid(id,n,c,"admin");return;}
  db.collection("masjids").document(id).collection("members").document(uid()).get().addOnSuccessListener(m->{if(!m.exists()){message("Not enrolled. Give your Firebase UID to the Masjid administrator.");return;}String r=m.getString("role");selectMasjid(id,n,c,"treasurer".equals(r)?"treasurer":"member");}).addOnFailureListener(e->message(err(e)));
 }).addOnFailureListener(e->message("Cannot open Masjid: "+err(e)));}
 private void selectMasjid(String id,String n,String c,String r){masjidId=id;masjidName=n==null?"Masjid":n;currency=c==null?"INR":c;role=r;monthlyMinor=0;
  db.collection("masjids").document(id).collection("settings").document("monthly").get().addOnSuccessListener(d->{Long v=d.getLong("amountMinor");monthlyMinor=v==null?0:v;dashboard();}).addOnFailureListener(e->dashboard());}
 private void members(){if(!selected())return;screen("members","👥 MASJID MEMBERS",masjidName+" | All registered members");
  if("admin".equals(role)){text("Ask the member to log in and copy their Firebase UID from Management Menu. Use that UID to enroll them.");EditText memberUid=field("Member Firebase UID",1),name=field("Member full name",1),designation=field("Designation (e.g. Treasurer)",1);
   button("Add General Member",PURPLE,v->addMember(val(memberUid),val(name),val(designation),"member"));button("Assign Treasurer",GOLD,v->addMember(val(memberUid),val(name),val(designation),"treasurer"));}
  button("View Member Directory",BLUE,v->memberDirectory());home();
 }
 private void addMember(String id,String name,String designation,String r){if(id.isEmpty()||id.length()>128||name.isEmpty()||name.length()>150||designation.length()>80||id.equals(uid())){message("Check member UID, name and designation");return;}
  Map<String,Object> m=new HashMap<>();m.put("userId",id);m.put("name",name);m.put("designation",designation);m.put("role",r);m.put("joinedAt",FieldValue.serverTimestamp());db.collection("masjids").document(masjidId).collection("members").document(id).set(m).addOnSuccessListener(x->{message("Member saved");members();}).addOnFailureListener(e->message(err(e)));
 }
 private void memberDirectory(){if(!selected())return;screen("directory","👥 MEMBER DIRECTORY",masjidName);db.collection("masjids").document(masjidId).collection("members").get().addOnSuccessListener(q->{screen("directory","👥 MEMBER DIRECTORY","Total enrolled: "+q.size());for(QueryDocumentSnapshot d:q){String n=d.getString("name"),des=d.getString("designation"),r=d.getString("role");text((n==null?"Member":n)+" | "+(des==null?"":des)+" | "+(r==null?"member":r));}home();}).addOnFailureListener(e->message(err(e)));}
 private void monthlyScreen(){if(!selected())return;screen("monthly","💵 MONTHLY CONTRIBUTION",masjidName);text("Current fixed amount: "+(monthlyMinor==0?"Not set":amount(monthlyMinor)));
  if(manager()){EditText a=field("New fixed amount (e.g. 500.00)",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);button("Set Monthly Amount",GOLD,v->{Long x=parseAmount(val(a));if(x==null){message("Enter valid positive amount, maximum 2 decimals");return;}Map<String,Object> m=new HashMap<>();m.put("amountMinor",x);m.put("updatedBy",uid());m.put("updatedAt",FieldValue.serverTimestamp());db.collection("masjids").document(masjidId).collection("settings").document("monthly").set(m).addOnSuccessListener(z->{monthlyMinor=x;message("Amount updated. Existing payment records remain unchanged.");monthlyScreen();}).addOnFailureListener(e->message(err(e)));});}
  text("Changes affect new payment confirmations. Previously recorded amounts are preserved.");button("View Paid / Not Paid Register",BLUE,v->paymentRegister());home();
 }
 private void paymentRegister(){if(!selected())return;screen("payments","✅ PAID / NOT PAID",masjidName+" | "+currency);EditText period=field("Month (YYYY-MM)",1);period.setText(viewedMonth());button("View Monthly Register",BLUE,v->{String m=val(period);if(!m.matches("[0-9]{4}-(0[1-9]|1[0-2])")){message("Use YYYY-MM");return;}showPayments(m);});home();}
 private void showPayments(String period){if(!selected())return;screen("payments","📅 "+period,masjidName+" | Paid / Not Paid");text("Loading member payments...");
  db.collection("masjids").document(masjidId).collection("members").get().addOnSuccessListener(members->{db.collection("masjids").document(masjidId).collection("payments").whereEqualTo("month",period).get().addOnSuccessListener(payments->{
   Map<String,DocumentSnapshot> paid=new HashMap<>();for(QueryDocumentSnapshot p:payments){String member=p.getString("memberUid");if(member!=null)paid.put(member,p);}screen("payments","📅 "+period,masjidName+" | "+members.size()+" enrolled members");int yes=0,no=0;
   for(QueryDocumentSnapshot member:members){String memberUid=member.getId(),name=member.getString("name");if(name==null)name="Member";final String displayName=name;DocumentSnapshot p=paid.get(memberUid);boolean isPaid=p!=null&&"paid".equals(p.getString("status"));if(isPaid)yes++;else no++;Long paidAmount=p==null?null:p.getLong("amountMinor");text(name+"\n"+(isPaid?"✅ PAID | "+amount(paidAmount==null?0:paidAmount):"❌ NOT PAID"));if(manager()){if(!isPaid)button("Mark Paid: "+displayName,GREEN,v->updatePayment(period,memberUid,displayName,true));else button("Mark Not Paid: "+displayName,RED,v->updatePayment(period,memberUid,displayName,false));}}
   text("Paid members: "+yes+" | Not paid: "+no);text("The administrator's own account is not included unless enrolled as a member.");home();
  }).addOnFailureListener(e->message("Payments unavailable: "+err(e)));}).addOnFailureListener(e->message("Members unavailable: "+err(e)));
 }
 private void updatePayment(String period,String memberUid,String name,boolean markPaid){if(!manager())return;if(markPaid&&monthlyMinor<=0){message("Set the fixed monthly amount first");return;}
  new android.app.AlertDialog.Builder(this).setTitle(markPaid?"Confirm payment received":"Confirm payment reversal").setMessage(name+" | "+period+(markPaid?" | "+amount(monthlyMinor):" | Set to Not Paid")+"\nOnly confirm actual receipts. Changes are not yet audit-logged.").setNegativeButton("Cancel",null).setPositiveButton("Confirm",(dialog,which)->{
   String key=period+"_"+memberUid;DocumentReference ref=db.collection("masjids").document(masjidId).collection("payments").document(key);
   db.runTransaction(tx->{DocumentSnapshot old=tx.get(ref);Map<String,Object> data=new HashMap<>();data.put("memberUid",memberUid);data.put("month",period);data.put("status",markPaid?"paid":"unpaid");Long oldAmount=old.getLong("amountMinor");data.put("amountMinor",markPaid?(old.exists()&&"paid".equals(old.getString("status"))&&oldAmount!=null?oldAmount:monthlyMinor):0L);data.put("updatedBy",uid());data.put("updatedAt",FieldValue.serverTimestamp());tx.set(ref,data);return null;}).addOnSuccessListener(x->showPayments(period)).addOnFailureListener(e->message("Payment update failed: "+err(e)));
  }).show();
 }
 private void donations(){if(!selected())return;screen("donations","💰 DONATIONS",masjidName+" | Member-visible records");if(manager()){EditText donor=field("Donor name (or Anonymous)",1),a=field("Amount",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL),purpose=field("Purpose",1);
  button("Save Donation",GREEN,v->{Long minor=parseAmount(val(a));String n=val(donor),p=val(purpose);if(minor==null||n.isEmpty()||n.length()>150||p.length()>200){message("Check donor, amount and purpose");return;}Map<String,Object> data=new HashMap<>();data.put("description",n);data.put("reference",p);data.put("amountMinor",minor);data.put("currency",currency);data.put("createdBy",uid());data.put("createdAt",FieldValue.serverTimestamp());db.collection("masjids").document(masjidId).collection("donations").add(data).addOnSuccessListener(x->{message("Donation saved");donations();}).addOnFailureListener(e->message(err(e)));});}
  button("View Donations",BLUE,v->donationList());home();}
 private void donationList(){if(!selected())return;screen("donationList","💰 DONATION REGISTER",masjidName);db.collection("masjids").document(masjidId).collection("donations").get().addOnSuccessListener(q->{screen("donationList","💰 DONATION REGISTER",masjidName);long total=0;for(QueryDocumentSnapshot d:q){Long a=d.getLong("amountMinor");if(a==null)continue;try{total=Math.addExact(total,a);}catch(ArithmeticException ex){message("Total too large");return;}String n=d.getString("description");text((n==null?"Donor":n)+" | "+amount(a));}text("Total donations: "+amount(total));home();}).addOnFailureListener(e->message(err(e)));}
 private void otherTransactions(){if(!selected())return;screen("other","🧾 OTHER FINANCES",masjidName);button("Friday Collections",BLUE,v->transactionForm("friday_collections"));button("Other Expenses",ORANGE,v->transactionForm("expenses"));button("Legacy Monthly Contributions",PURPLE,v->transactionForm("contributions"));text("Legacy monthly entries are shown separately from the new Paid/Not Paid register. Avoid entering the same payment twice.");home();}
 private void transactionForm(String category){if(!selected())return;screen("transaction",category.replace('_',' ').toUpperCase(Locale.US),masjidName);if(!manager()){text("Only administrators and treasurers can record transactions.");home();return;}
  EditText desc=field("Description",1),amt=field("Amount",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL),ref=field("Reference",1);button("Save",GREEN,v->{Long a=parseAmount(val(amt));if(a==null||val(desc).isEmpty()||val(desc).length()>200||val(ref).length()>200){message("Check description and amount");return;}Map<String,Object> data=new HashMap<>();data.put("description",val(desc));data.put("amountMinor",a);data.put("reference",val(ref));data.put("currency",currency);data.put("createdBy",uid());data.put("createdAt",FieldValue.serverTimestamp());db.collection("masjids").document(masjidId).collection(category).add(data).addOnSuccessListener(x->{message("Saved");otherTransactions();}).addOnFailureListener(e->message(err(e)));});home();}
 private void reports(){if(!selected())return;screen("reports","📊 FINANCIAL REPORT",masjidName);text("Loading saved financial records...");String[] collections={"donations","contributions","friday_collections","expenses","payments"};long[] sums=new long[5];AtomicInteger done=new AtomicInteger(0);boolean[] failed={false};
  for(int i=0;i<5;i++){final int k=i;db.collection("masjids").document(masjidId).collection(collections[i]).get().addOnSuccessListener(q->{long s=0;for(QueryDocumentSnapshot d:q){if(k==4&&!"paid".equals(d.getString("status")))continue;Long a=d.getLong("amountMinor");if(a!=null)try{s=Math.addExact(s,a);}catch(ArithmeticException ex){failed[0]=true;}}sums[k]=s;if(done.incrementAndGet()==5)renderReport(sums,failed[0]);}).addOnFailureListener(e->{failed[0]=true;if(done.incrementAndGet()==5)renderReport(sums,true);});}}
 private void renderReport(long[] s,boolean failed){screen("reports","📊 FINANCIAL REPORT",masjidName);if(failed){text("Unable to calculate all totals. Check permissions and retry.");home();return;}try{long income=Math.addExact(Math.addExact(Math.addExact(s[0],s[1]),s[2]),s[4]);long balance=Math.subtractExact(income,s[3]);text("Donations: "+amount(s[0]));text("Legacy monthly contributions: "+amount(s[1]));text("Friday collections: "+amount(s[2]));text("Confirmed new monthly payments: "+amount(s[4]));text("TOTAL INCOME: "+amount(income));text("EXPENSES: "+amount(s[3]));text("AVAILABLE BALANCE: "+amount(balance));text("Totals cover all saved periods. Do not duplicate new monthly payments in legacy contributions. Opening balances are excluded.");}catch(ArithmeticException ex){text("Total exceeds supported range.");}home();}
 private void administration(){if(!selected())return;screen("admin","⚙️ ADMINISTRATION",masjidName);text("Masjid ID: "+masjidId+"\nYour role: "+role+"\nCurrency: "+currency);if("admin".equals(role)){EditText name=field("New Masjid name",1);button("Change Masjid Name",GREEN,v->{String n=val(name);if(n.isEmpty()||n.length()>150){message("Enter a name of up to 150 characters");return;}db.collection("masjids").document(masjidId).update("name",n).addOnSuccessListener(x->{masjidName=n;message("Name updated");administration();}).addOnFailureListener(e->message(err(e)));});text("To assign Treasurer: Members & Committee > enter their Firebase UID > Assign Treasurer.");}button("Monthly Contribution Settings",GOLD,v->monthlyScreen());home();}
 @Override public void onBackPressed(){if(page.equals("login")||page.equals("dashboard"))super.onBackPressed();else dashboard();}
}
