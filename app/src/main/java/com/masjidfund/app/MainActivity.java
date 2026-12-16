package com.masjidfund.app;

import android.app.Activity;
import android.os.Bundle;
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
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MainActivity extends Activity {
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private LinearLayout root;
    private EditText email, password;
    private String page="login", masjidId="", masjidName="", currency="INR", role="";
    private long monthlyMinor=0;
    private static final int GREEN=Color.rgb(12,111,82), BLUE=Color.rgb(38,101,208),
        PURPLE=Color.rgb(123,70,180), GOLD=Color.rgb(161,113,14),
        ORANGE=Color.rgb(218,111,25), RED=Color.rgb(174,57,69);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(GREEN);
        auth=FirebaseAuth.getInstance(); db=FirebaseFirestore.getInstance();
        FirebaseUser u=auth.getCurrentUser();
        if(u==null) loginScreen(); else u.reload().addOnCompleteListener(this,t->{
            FirebaseUser current=auth.getCurrentUser();
            if(t.isSuccessful() && current!=null && current.isEmailVerified()) dashboard();
            else {auth.signOut();loginScreen();}
        });
    }
    private GradientDrawable shape(int color) {
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{lighter(color),color}); d.setCornerRadius(26); return d;
    }
    private int lighter(int c){return Color.rgb(Math.min(255,Color.red(c)+35),Math.min(255,Color.green(c)+35),Math.min(255,Color.blue(c)+35));}
    private LinearLayout.LayoutParams margins(){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,8,0,8);return p;}
    private void screen(String id,String title,String subtitle){
        page=id; ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.rgb(244,248,247));
        root=new LinearLayout(this);root.setOrientation(1);root.setPadding(24,28,24,38);
        scroll.addView(root);setContentView(scroll);
        TextView h=new TextView(this);h.setText(title);h.setTextSize(26);h.setTypeface(null,Typeface.BOLD);
        h.setTextColor(Color.WHITE);h.setGravity(Gravity.CENTER);h.setPadding(15,30,15,30);
        h.setBackground(shape(GREEN));h.setElevation(9);root.addView(h,margins());
        text(subtitle);
    }
    private void text(String s){TextView t=new TextView(this);t.setText(s);t.setTextSize(16);t.setTextColor(Color.rgb(25,65,54));t.setPadding(10,12,10,12);root.addView(t,margins());}
    private EditText field(String hint,int type){EditText e=new EditText(this);e.setHint(hint);e.setInputType(type);e.setSingleLine(true);
        e.setTextSize(16);e.setPadding(18,17,18,17);GradientDrawable d=new GradientDrawable();d.setColor(Color.WHITE);d.setCornerRadius(18);e.setBackground(d);e.setElevation(4);root.addView(e,margins());return e;}
    private void button(String s,int color,View.OnClickListener action){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(16);b.setTextColor(Color.WHITE);
        b.setBackground(shape(color));b.setElevation(6);b.setMinimumHeight(60);b.setOnClickListener(action);root.addView(b,margins());}
    private void message(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    private String val(EditText e){return e.getText().toString().trim();}
    private String err(Exception e){return e==null||e.getLocalizedMessage()==null?"Please retry":e.getLocalizedMessage();}
    private String uid(){return auth.getUid()==null?"":auth.getUid();}
    private boolean selected(){if(masjidId.isEmpty()){message("Select your Masjid first");chooseMasjid();return false;}return true;}
    private boolean manager(){return role.equals("admin")||role.equals("treasurer");}
    private String amount(long minor){return currency+" "+BigDecimal.valueOf(minor,2).toPlainString();}
    private Long parseAmount(String s){try{BigDecimal a=new BigDecimal(s).setScale(2);if(a.signum()<=0||a.compareTo(new BigDecimal("999999999999.99"))>0)return null;return a.movePointRight(2).longValueExact();}catch(Exception e){return null;}}
    private String month(){return new SimpleDateFormat("yyyy-MM",Locale.US).format(new Date());}
    private void home(){button("Back to Dashboard",GREEN,v->dashboard());}

    private void loginScreen(){
        screen("login","🕌 MASJID FUND","Worldwide Masjid Management | Secure Email Login");
        text("Assalamu Alaikum!");
        email=field("Email address",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        password=field("Password",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        button("Login",GREEN,v->{String e=val(email),p=password.getText().toString();if(e.isEmpty()||p.isEmpty()){message("Enter email and password");return;}
            auth.signInWithEmailAndPassword(e,p).addOnCompleteListener(this,t->{if(!t.isSuccessful()){message(err(t.getException()));return;}
                FirebaseUser u=auth.getCurrentUser();if(u==null){loginScreen();return;}
                u.reload().addOnCompleteListener(this,r->{if(r.isSuccessful()&&u.isEmailVerified())dashboard();else{auth.signOut();message("Verify your email first");loginScreen();}});
            });});
        button("Create Account",BLUE,v->{String e=val(email),p=password.getText().toString();if(e.isEmpty()||p.length()<6){message("Enter email and password of at least 6 characters");return;}
            auth.createUserWithEmailAndPassword(e,p).addOnCompleteListener(this,t->{if(!t.isSuccessful()){message(err(t.getException()));return;}
                FirebaseUser u=auth.getCurrentUser();if(u!=null)u.sendEmailVerification().addOnCompleteListener(this,r->{message(r.isSuccessful()?"Verification email sent":err(r.getException()));auth.signOut();loginScreen();});
            });});
        button("Forgot Password",ORANGE,v->{String e=val(email);if(e.isEmpty()){message("Enter email");return;}auth.sendPasswordResetEmail(e).addOnCompleteListener(this,t->message(t.isSuccessful()?"Password reset email requested":err(t.getException())));});
        button("Resend Verification Email",PURPLE,v->{String e=val(email),p=password.getText().toString();if(e.isEmpty()||p.isEmpty()){message("Enter email and password");return;}
            auth.signInWithEmailAndPassword(e,p).addOnCompleteListener(this,t->{if(!t.isSuccessful()){message(err(t.getException()));return;}FirebaseUser u=auth.getCurrentUser();if(u!=null)u.sendEmailVerification().addOnCompleteListener(this,r->{message(r.isSuccessful()?"Verification email sent":err(r.getException()));auth.signOut();loginScreen();});});});
        text("Mobile OTP is temporarily disabled while its crash is investigated.");
    }

    private void dashboard(){
        screen("dashboard","🕌 MASJID FUND","Luxury Colourful Management Dashboard");
        FirebaseUser u=auth.getCurrentUser();text("Assalamu Alaikum!\n"+(u==null?"":u.getEmail()));
        text("Your Firebase UID (share privately with your Masjid administrator to join):\n"+uid());
        text(masjidId.isEmpty()?"No Masjid selected":"Selected: "+masjidName+" | "+currency+" | Role: "+role);
        button("🕌 Register New Masjid",GREEN,v->registerMasjid());
        button("🏛 Select / Join Masjid",BLUE,v->chooseMasjid());
        button("👥 Members & Committee",PURPLE,v->members());
        button("💵 Fixed Monthly Contribution",GOLD,v->monthlyScreen());
        button("✅ Paid / Not Paid Register",GREEN,v->paymentRegister());
        button("💰 Donations",BLUE,v->donations());
        button("🧾 Other Collections & Expenses",ORANGE,v->otherTransactions());
        button("📊 Financial Reports",RED,v->reports());
        button("⚙️ Masjid Administration",PURPLE,v->administration());
        button("Logout",Color.DKGRAY,v->{auth.signOut();masjidId="";role="";loginScreen();});
    }

    private void registerMasjid(){
        screen("register","🕌 REGISTER MASJID","The registering account becomes the administrator.");
        EditText name=field("Masjid Name",1),country=field("Country",1),state=field("State / Province",1),city=field("City",1),address=field("Address",1),phone=field("Contact number",3),cur=field("Currency code: INR / USD / AED",1);
        cur.setText("INR");
        button("Save Masjid",GREEN,v->{String n=val(name),c=val(country),ct=val(city),cc=val(cur).toUpperCase(Locale.US);
            if(n.isEmpty()||c.isEmpty()||ct.isEmpty()||!cc.matches("[A-Z]{3}")||n.length()>150||c.length()>100||ct.length()>100||val(state).length()>100||val(address).length()>500||val(phone).length()>30){message("Check Masjid details and currency");return;}
            DocumentReference ref=db.collection("masjids").document();
            Map<String,Object> m=new HashMap<>();m.put("name",n);m.put("country",c);m.put("state",val(state));m.put("city",ct);m.put("address",val(address));m.put("phone",val(phone));m.put("currency",cc);m.put("adminUid",uid());m.put("createdAt",FieldValue.serverTimestamp());
            ref.set(m).addOnSuccessListener(x->{masjidId=ref.getId();masjidName=n;currency=cc;role="admin";monthlyMinor=0;message("Masjid registered. Save ID: "+masjidId);dashboard();}).addOnFailureListener(e->message(err(e)));
        });home();
    }

    private void chooseMasjid(){
        screen("choose","🏛 SELECT MASJID","Administrators: select from your Masjids. Members: enter your Masjid ID.");
        EditText id=field("Masjid ID",1);
        button("Open Masjid by ID",BLUE,v->{String requested=val(id);if(requested.isEmpty()){message("Enter Masjid ID");return;}loadMasjid(requested);});
        button("My Registered Masjids",GREEN,v->{db.collection("masjids").whereEqualTo("adminUid",uid()).get().addOnSuccessListener(q->{
            screen("choose","🏛 MY MASJIDS","Select a Masjid");if(q.isEmpty())text("No Masjids registered by this account.");
            for(QueryDocumentSnapshot d:q){String n=d.getString("name");button(n==null?d.getId():n,GREEN,w->loadMasjid(d.getId()));}home();
        }).addOnFailureListener(e->message(err(e)));});home();
    }
    private void loadMasjid(String id){
        db.collection("masjids").document(id).get().addOnSuccessListener(d->{if(!d.exists()){message("Masjid not found or access denied");return;}
            String n=d.getString("name"),c=d.getString("currency"),owner=d.getString("adminUid");
            if(uid().equals(owner)){selectMasjid(id,n,c,"admin");return;}
            db.collection("masjids").document(id).collection("members").document(uid()).get().addOnSuccessListener(m->{
                if(!m.exists()){message("Not enrolled. Give your Firebase UID to the Masjid administrator.");return;}
                String r=m.getString("role");selectMasjid(id,n,c,"treasurer".equals(r)?"treasurer":"member");
            }).addOnFailureListener(e->message(err(e)));
        }).addOnFailureListener(e->message("Cannot open Masjid: "+err(e)));
    }
    private void selectMasjid(String id,String n,String c,String r){masjidId=id;masjidName=n==null?"Masjid":n;currency=c==null?"INR":c;role=r;monthlyMinor=0;
        db.collection("masjids").document(id).collection("settings").document("monthly").get().addOnSuccessListener(d->{Long v=d.getLong("amountMinor");monthlyMinor=v==null?0:v;dashboard();}).addOnFailureListener(e->dashboard());}

    private void members(){
        if(!selected())return;
        screen("members","👥 MASJID MEMBERS",masjidName+" | All registered members");
        if("admin".equals(role)){
            text("Ask the member to log in and copy their Firebase UID from the dashboard. Use that UID to enroll them.");
            EditText memberUid=field("Member Firebase UID",1),name=field("Member full name",1),designation=field("Designation (e.g. Treasurer)",1);
            button("Add General Member",PURPLE,v->addMember(val(memberUid),val(name),val(designation),"member"));
            button("Assign Treasurer",GOLD,v->addMember(val(memberUid),val(name),val(designation),"treasurer"));
        }
        button("View Member Directory",BLUE,v->memberDirectory());home();
    }
    private void addMember(String id,String name,String designation,String r){
        if(id.isEmpty()||id.length()>128||name.isEmpty()||name.length()>150||designation.length()>80||id.equals(uid())){message("Check member UID, name and designation");return;}
        Map<String,Object> m=new HashMap<>();m.put("userId",id);m.put("name",name);m.put("designation",designation);m.put("role",r);m.put("joinedAt",FieldValue.serverTimestamp());
        db.collection("masjids").document(masjidId).collection("members").document(id).set(m)
            .addOnSuccessListener(x->{message("Member saved");members();}).addOnFailureListener(e->message(err(e)));
    }
    private void memberDirectory(){if(!selected())return;screen("directory","👥 MEMBER DIRECTORY",masjidName);
        db.collection("masjids").document(masjidId).collection("members").get().addOnSuccessListener(q->{
            screen("directory","👥 MEMBER DIRECTORY","Total enrolled: "+q.size());
            for(QueryDocumentSnapshot d:q){String n=d.getString("name"),des=d.getString("designation"),r=d.getString("role");
                text((n==null?"Member":n)+" | "+(des==null?"":des)+" | "+(r==null?"member":r));}
            home();
        }).addOnFailureListener(e->message(err(e)));}

    private void monthlyScreen(){if(!selected())return;
        screen("monthly","💵 MONTHLY CONTRIBUTION",masjidName);
        text("Current fixed amount: "+(monthlyMinor==0?"Not set":amount(monthlyMinor)));
        if(manager()){
            EditText a=field("New fixed amount (e.g. 500.00)",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
            button("Set Monthly Amount",GOLD,v->{Long x=parseAmount(val(a));if(x==null){message("Enter valid positive amount, maximum 2 decimals");return;}
                Map<String,Object> m=new HashMap<>();m.put("amountMinor",x);m.put("updatedBy",uid());m.put("updatedAt",FieldValue.serverTimestamp());
                db.collection("masjids").document(masjidId).collection("settings").document("monthly").set(m)
                    .addOnSuccessListener(z->{monthlyMinor=x;message("Amount updated. Existing payment records remain unchanged.");monthlyScreen();})
                    .addOnFailureListener(e->message(err(e)));
            });
        }
        text("Changes affect new payment confirmations. Previously recorded amounts are preserved.");
        button("View Paid / Not Paid Register",BLUE,v->paymentRegister());home();
    }

    private void paymentRegister(){if(!selected())return;
        screen("payments","✅ PAID / NOT PAID",masjidName+" | "+currency);
        EditText period=field("Month (YYYY-MM)",1);period.setText(month());
        button("View Monthly Register",BLUE,v->{String m=val(period);if(!m.matches("[0-9]{4}-(0[1-9]|1[0-2])")){message("Use YYYY-MM");return;}showPayments(m);});home();
    }
    private void showPayments(String period){if(!selected())return;
        screen("payments","📅 "+period,masjidName+" | Paid / Not Paid");
        text("Loading member payments...");
        db.collection("masjids").document(masjidId).collection("members").get().addOnSuccessListener(members->{
            db.collection("masjids").document(masjidId).collection("payments").whereEqualTo("month",period).get().addOnSuccessListener(payments->{
                Map<String,DocumentSnapshot> paid=new HashMap<>();
                for(QueryDocumentSnapshot p:payments) {String member=p.getString("memberUid");if(member!=null)paid.put(member,p);}
                screen("payments","📅 "+period,masjidName+" | "+members.size()+" enrolled members");
                int yes=0,no=0;
                for(QueryDocumentSnapshot member:members){String memberUid=member.getId(),name=member.getString("name");if(name==null)name="Member";
                    final String displayName=name;
                    DocumentSnapshot p=paid.get(memberUid);boolean isPaid=p!=null&&"paid".equals(p.getString("status"));
                    if(isPaid)yes++;else no++;
                    Long paidAmount=p==null?null:p.getLong("amountMinor");
                    text(name+"\n"+(isPaid?"✅ PAID | "+amount(paidAmount==null?0:paidAmount):"❌ NOT PAID"));
                    if(manager()){
                        if(!isPaid)button("Mark Paid: "+displayName,GREEN,v->updatePayment(period,memberUid,displayName,true));
                        else button("Mark Not Paid: "+displayName,RED,v->updatePayment(period,memberUid,displayName,false));
                    }
                }
                text("Paid members: "+yes+" | Not paid: "+no);
                text("The administrator's own account is not included unless enrolled as a member.");
                home();
            }).addOnFailureListener(e->message("Payments unavailable: "+err(e)));
        }).addOnFailureListener(e->message("Members unavailable: "+err(e)));
    }
    private void updatePayment(String period,String memberUid,String name,boolean markPaid){
        if(!manager())return;
        if(markPaid&&monthlyMinor<=0){message("Set the fixed monthly amount first");return;}
        new android.app.AlertDialog.Builder(this)
            .setTitle(markPaid?"Confirm payment received":"Confirm payment reversal")
            .setMessage(name+" | "+period+(markPaid?" | "+amount(monthlyMinor):" | Set to Not Paid")+"\nOnly confirm actual receipts. Changes are not yet audit-logged.")
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Confirm",(dialog,which)->{
                String key=period+"_"+memberUid;
                DocumentReference ref=db.collection("masjids").document(masjidId).collection("payments").document(key);
                db.runTransaction(tx->{DocumentSnapshot old=tx.get(ref);
                    Map<String,Object> data=new HashMap<>();data.put("memberUid",memberUid);data.put("month",period);
                    data.put("status",markPaid?"paid":"unpaid");
                    Long oldAmount=old.getLong("amountMinor");
                    data.put("amountMinor",markPaid?(old.exists()&&"paid".equals(old.getString("status"))&&oldAmount!=null?oldAmount:monthlyMinor):0L);
                    data.put("updatedBy",uid());data.put("updatedAt",FieldValue.serverTimestamp());
                    tx.set(ref,data);return null;
                }).addOnSuccessListener(x->showPayments(period)).addOnFailureListener(e->message("Payment update failed: "+err(e)));
            }).show();
    }

    private void donations(){if(!selected())return;
        screen("donations","💰 DONATIONS",masjidName+" | Member-visible records");
        if(manager()){
            EditText donor=field("Donor name (or Anonymous)",1),amount=field("Amount",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL),purpose=field("Purpose",1);
            button("Save Donation",GREEN,v->{Long minor=parseAmount(val(amount));String n=val(donor),p=val(purpose);
                if(minor==null||n.isEmpty()||n.length()>150||p.length()>200){message("Check donor, amount and purpose");return;}
                Map<String,Object> data=new HashMap<>();data.put("description",n);data.put("reference",p);data.put("amountMinor",minor);
                data.put("currency",currency);data.put("createdBy",uid());data.put("createdAt",FieldValue.serverTimestamp());
                db.collection("masjids").document(masjidId).collection("donations").add(data)
                    .addOnSuccessListener(x->{message("Donation saved");donations();}).addOnFailureListener(e->message(err(e)));
            });
        }
        button("View Donations",BLUE,v->donationList());home();
    }
    private void donationList(){if(!selected())return;screen("donationList","💰 DONATION REGISTER",masjidName);
        db.collection("masjids").document(masjidId).collection("donations").get().addOnSuccessListener(q->{
            screen("donationList","💰 DONATION REGISTER",masjidName);long total=0;
            for(QueryDocumentSnapshot d:q){Long a=d.getLong("amountMinor");if(a==null)continue;
                try{total=Math.addExact(total,a);}catch(ArithmeticException ex){message("Total too large");return;}
                String n=d.getString("description");text((n==null?"Donor":n)+" | "+amount(a));}
            text("Total donations: "+amount(total));home();
        }).addOnFailureListener(e->message(err(e)));}

    private void otherTransactions(){if(!selected())return;
        screen("other","🧾 OTHER FINANCES",masjidName);
        button("Friday Collections",BLUE,v->transactionForm("friday_collections"));
        button("Other Expenses",ORANGE,v->transactionForm("expenses"));
        button("Legacy Monthly Contributions",PURPLE,v->transactionForm("contributions"));
        text("Legacy monthly entries are shown separately from the new Paid/Not Paid register. Avoid entering the same payment twice.");home();
    }
    private void transactionForm(String category){if(!selected())return;
        screen("transaction",category.replace('_',' ').toUpperCase(Locale.US),masjidName);
        if(!manager()){text("Only administrators and treasurers can record transactions.");home();return;}
        EditText desc=field("Description",1),amt=field("Amount",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL),ref=field("Reference",1);
        button("Save",GREEN,v->{Long a=parseAmount(val(amt));if(a==null||val(desc).isEmpty()||val(desc).length()>200||val(ref).length()>200){message("Check description and amount");return;}
            Map<String,Object> d=new HashMap<>();d.put("description",val(desc));d.put("amountMinor",a);d.put("reference",val(ref));d.put("currency",currency);d.put("createdBy",uid());d.put("createdAt",FieldValue.serverTimestamp());
            db.collection("masjids").document(masjidId).collection(category).add(d).addOnSuccessListener(x->{message("Saved");otherTransactions();}).addOnFailureListener(e->message(err(e)));
        });home();
    }

    private void reports(){if(!selected())return;
        screen("reports","📊 FINANCIAL REPORT",masjidName);
        text("Loading saved financial records...");
        String[] collections={"donations","contributions","friday_collections","expenses","payments"};
        long[] sums=new long[5];int[] done={0};boolean[] failed={false};
        for(int i=0;i<5;i++){final int k=i;
            db.collection("masjids").document(masjidId).collection(collections[i]).get()
                .addOnSuccessListener(q->{long s=0;for(QueryDocumentSnapshot d:q){
                    if(k==4&&!"paid".equals(d.getString("status")))continue;
                    Long a=d.getLong("amountMinor");if(a!=null)try{s=Math.addExact(s,a);}catch(ArithmeticException ex){failed[0]=true;}
                }sums[k]=s;done[0]++;if(done[0]==5)renderReport(sums,failed[0]);})
                .addOnFailureListener(e->{failed[0]=true;done[0]++;if(done[0]==5)renderReport(sums,true);});
        }
    }
    private void renderReport(long[] s,boolean failed){screen("reports","📊 FINANCIAL REPORT",masjidName);
        if(failed){text("Unable to calculate all totals. Check permissions and retry.");home();return;}
        try{long income=Math.addExact(Math.addExact(Math.addExact(s[0],s[1]),s[2]),s[4]);long balance=Math.subtractExact(income,s[3]);
            text("Donations: "+amount(s[0]));text("Legacy monthly contributions: "+amount(s[1]));
            text("Friday collections: "+amount(s[2]));text("Confirmed new monthly payments: "+amount(s[4]));
            text("TOTAL INCOME: "+amount(income));text("EXPENSES: "+amount(s[3]));text("AVAILABLE BALANCE: "+amount(balance));
            text("Totals cover all saved periods. Do not duplicate new monthly payments in legacy contributions. Opening balances are excluded.");
        }catch(ArithmeticException ex){text("Total exceeds supported range.");}home();
    }

    private void administration(){if(!selected())return;
        screen("admin","⚙️ ADMINISTRATION",masjidName);
        text("Masjid ID: "+masjidId+"\nYour role: "+role+"\nCurrency: "+currency);
        if("admin".equals(role)){
            EditText name=field("New Masjid name",1);
            button("Change Masjid Name",GREEN,v->{String n=val(name);if(n.isEmpty()||n.length()>150){message("Enter a name of up to 150 characters");return;}
                db.collection("masjids").document(masjidId).update("name",n).addOnSuccessListener(x->{masjidName=n;message("Name updated");administration();}).addOnFailureListener(e->message(err(e)));
            });
            text("To assign Treasurer: Members & Committee > enter their Firebase UID > Assign Treasurer.");
        }
        button("Monthly Contribution Settings",GOLD,v->monthlyScreen());home();
    }
    @Override public void onBackPressed(){if(page.equals("login")||page.equals("dashboard"))super.onBackPressed();else dashboard();}
}
