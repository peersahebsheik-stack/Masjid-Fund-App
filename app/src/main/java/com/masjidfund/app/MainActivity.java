package com.masjidfund.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.Locale;
import java.math.BigDecimal;

public class MainActivity extends Activity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private LinearLayout layout;

    private EditText emailInput;
    private EditText passwordInput;

    private String currentPage = "login";
    private String selectedMasjidId = "";
    private String selectedMasjidName = "";
    private String selectedCurrency = "INR";

    private static final int GREEN =
        Color.rgb(15, 111, 83);
    private static final int BLUE =
        Color.rgb(38, 101, 208);
    private static final int ORANGE =
        Color.rgb(218, 111, 25);
    private static final int PURPLE =
        Color.rgb(123, 70, 180);
    private static final int GOLD =
        Color.rgb(161, 113, 14);
    private static final int RED =
        Color.rgb(174, 57, 69);
    private static final int DARK_GREEN =
        Color.rgb(7, 77, 60);
    private static final int LIGHT_BG =
        Color.rgb(244, 248, 247);

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        getWindow().setStatusBarColor(DARK_GREEN);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            showLogin();
        } else {
            checkUser();
        }
    }

    private void checkUser() {
        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            showLogin();
            return;
        }

        user.reload().addOnCompleteListener(this, task -> {
            FirebaseUser current = auth.getCurrentUser();

            if (task.isSuccessful()
                && current != null
                && current.isEmailVerified()) {
                showDashboard();
            } else {
                auth.signOut();
                showLogin();
            }
        });
    }

    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private GradientDrawable gradient(int color) {
        GradientDrawable d = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{
                lighten(color),
                color
            }
        );
        d.setCornerRadius(28);
        return d;
    }

    private int lighten(int color) {
        return Color.rgb(
            Math.min(255, Color.red(color) + 45),
            Math.min(255, Color.green(color) + 45),
            Math.min(255, Color.blue(color) + 45)
        );
    }

    private LinearLayout.LayoutParams lp() {
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 9, 0, 9);
        return p;
    }

    private void startScreen(String page) {
        currentPage = page;

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(LIGHT_BG);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 28, 24, 40);

        scroll.addView(layout);
        setContentView(scroll);
    }

    private void screen(
        String page,
        String title,
        String subtitle
    ) {
        startScreen(page);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER);
        header.setPadding(18, 26, 18, 26);
        header.setBackground(gradient(GREEN));
        header.setElevation(9f);

        TextView heading = new TextView(this);
        heading.setText(title);
        heading.setTextSize(25);
        heading.setTextColor(Color.WHITE);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setGravity(Gravity.CENTER);

        header.addView(heading);
        layout.addView(header, lp());

        label(subtitle);
    }

    private void label(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(16);
        t.setTextColor(DARK_GREEN);
        t.setPadding(12, 14, 12, 14);
        layout.addView(t, lp());
    }

    private void heading(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(20);
        t.setTypeface(null, Typeface.BOLD);
        t.setTextColor(DARK_GREEN);
        t.setPadding(8, 18, 8, 10);
        layout.addView(t, lp());
    }

    private EditText field(String hint, int type) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setInputType(type);
        e.setSingleLine(true);
        e.setTextSize(16);
        e.setPadding(20, 18, 20, 18);
        e.setBackground(bg(Color.WHITE, 20));
        e.setElevation(4f);
        layout.addView(e, lp());
        return e;
    }

    private void button(
        String text,
        int color,
        View.OnClickListener action
    ) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(16);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setBackground(gradient(color));
        b.setElevation(7f);
        b.setMinimumHeight(60);
        b.setOnClickListener(action);
        layout.addView(b, lp());
    }

    private void toast(String message) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show();
    }

    private String val(EditText e) {
        return e.getText().toString().trim();
    }

    private String error(Exception e) {
        if (e == null || e.getLocalizedMessage() == null) {
            return "Please try again";
        }
        return e.getLocalizedMessage();
    }

    private void back() {
        button(
            "Back to Dashboard",
            GREEN,
            v -> showDashboard()
        );
    }

    private boolean requireMasjid() {
        if (selectedMasjidId.isEmpty()) {
            toast("Please select a Masjid first");
            showMasjidList();
            return false;
        }
        return true;
    }

    private boolean validMoney(String text) {
        try {
            BigDecimal n = new BigDecimal(text);
            return n.compareTo(BigDecimal.ZERO) > 0
                && n.scale() <= 2
                && n.compareTo(
                    new BigDecimal("999999999999.99")
                ) <= 0;
        } catch (Exception e) {
            return false;
        }
    }

    private String money(double amount) {
        return selectedCurrency + " " +
            String.format(Locale.US, "%,.2f", amount);
    }

    private boolean signedIn() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null && user.isEmailVerified();
    }

    // EMAIL LOGIN

    private void showLogin() {
        startScreen("login");

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER);
        header.setPadding(20, 35, 20, 35);
        header.setBackground(gradient(GREEN));
        header.setElevation(12f);

        TextView mosque = new TextView(this);
        mosque.setText("🕌");
        mosque.setTextSize(60);
        mosque.setGravity(Gravity.CENTER);
        header.addView(mosque);

        TextView title = new TextView(this);
        title.setText("MASJID FUND");
        title.setTextSize(30);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        header.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("WORLDWIDE MASJID MANAGEMENT");
        subtitle.setTextSize(12);
        subtitle.setTextColor(Color.rgb(255, 225, 140));
        subtitle.setGravity(Gravity.CENTER);
        header.addView(subtitle);

        layout.addView(header, lp());

        heading("Assalamu Alaikum!");
        label("Secure Masjid Management Login");

        emailInput = field(
            "Email Address",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        passwordInput = field(
            "Password",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        button("🔐 Login", GREEN, v -> login());
        button("Create Account", BLUE, v -> register());
        button("Forgot Password", ORANGE,
            v -> resetPassword());
        button("Resend Verification Email", PURPLE,
            v -> resendVerification());

        label("Mobile OTP login temporarily unavailable.");
    }

    private void login() {
        String email = val(emailInput);
        String password = passwordInput.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            toast("Enter email and password");
            return;
        }

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this, task -> {
                if (task.isSuccessful()) {
                    checkUser();
                } else {
                    toast("Login failed: " +
                        error(task.getException()));
                }
            });
    }

    private void register() {
        String email = val(emailInput);
        String password = passwordInput.getText().toString();

        if (email.isEmpty() || password.length() < 6) {
            toast("Enter email and password of at least 6 characters");
            return;
        }

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this, task -> {
                if (!task.isSuccessful()) {
                    toast(error(task.getException()));
                    return;
                }

                FirebaseUser user = auth.getCurrentUser();

                if (user == null) {
                    toast("Registration failed");
                    return;
                }

                user.sendEmailVerification()
                    .addOnCompleteListener(this, result -> {
                        toast(result.isSuccessful()
                            ? "Verification email sent"
                            : "Please request verification again");
                        auth.signOut();
                        showLogin();
                    });
            });
    }

    private void resetPassword() {
        String email = val(emailInput);

        if (email.isEmpty()) {
            toast("Enter email address");
            return;
        }

        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener(this, task ->
                toast(task.isSuccessful()
                    ? "Password reset email requested"
                    : error(task.getException()))
            );
    }

    private void resendVerification() {
        String email = val(emailInput);
        String password = passwordInput.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            toast("Enter email and password");
            return;
        }

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this, task -> {
                if (!task.isSuccessful()) {
                    toast(error(task.getException()));
                    return;
                }

                FirebaseUser user = auth.getCurrentUser();

                if (user == null) {
                    auth.signOut();
                    return;
                }

                user.sendEmailVerification()
                    .addOnCompleteListener(this, result -> {
                        toast(result.isSuccessful()
                            ? "Verification email sent"
                            : error(result.getException()));
                        auth.signOut();
                        showLogin();
                    });
            });
    }

    // COLOURFUL DASHBOARD

    private void showDashboard() {
        startScreen("dashboard");

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER);
        header.setPadding(18, 28, 18, 28);
        header.setBackground(gradient(GREEN));
        header.setElevation(12f);

        TextView icon = new TextView(this);
        icon.setText("🕌");
        icon.setTextSize(50);
        icon.setGravity(Gravity.CENTER);
        header.addView(icon);

        TextView title = new TextView(this);
        title.setText("MASJID FUND");
        title.setTextSize(28);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        header.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Worldwide Masjid Management");
        sub.setTextSize(14);
        sub.setTextColor(Color.WHITE);
        sub.setGravity(Gravity.CENTER);
        header.addView(sub);

        layout.addView(header, lp());

        FirebaseUser user = auth.getCurrentUser();

        label("Assalamu Alaikum!\n" +
            (user != null ? user.getEmail() : ""));

        if (selectedMasjidId.isEmpty()) {
            label("No Masjid selected");
        } else {
            label("Selected Masjid: " +
                selectedMasjidName + "\nCurrency: " +
                selectedCurrency);
        }

        heading("MANAGEMENT DASHBOARD");

        LinearLayout r1 = row();
        LinearLayout r2 = row();
        LinearLayout r3 = row();
        LinearLayout r4 = row();

        card(r1, "🕌", "Register\nMasjid", GREEN,
            v -> showMasjidRegistration());

        card(r1, "🏛", "My\nMasjids", BLUE,
            v -> showMasjidList());

        card(r2, "👥", "Members &\nCommittee", PURPLE,
            v -> showMembers());

        card(r2, "💰", "Donations", GOLD,
            v -> showTransactionForm("donations"));

        card(r3, "📅", "Monthly\nContributions", GREEN,
            v -> showTransactionForm("contributions"));

        card(r3, "🕌", "Friday\nCollections", BLUE,
            v -> showTransactionForm("friday_collections"));

        card(r4, "🧾", "Expenses", ORANGE,
            v -> showTransactionForm("expenses"));

        card(r4, "📊", "Reports", RED,
            v -> showReports());

        layout.addView(r1);
        layout.addView(r2);
        layout.addView(r3);
        layout.addView(r4);

        button("Administration", PURPLE,
            v -> showAdministration());

        button("Logout", Color.DKGRAY, v -> {
            auth.signOut();
            selectedMasjidId = "";
            selectedMasjidName = "";
            showLogin();
        });
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        return r;
    }

    private void card(
        LinearLayout row,
        String icon,
        String title,
        int color,
        View.OnClickListener action
    ) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(8, 20, 8, 20);
        box.setMinimumHeight(155);
        box.setBackground(gradient(color));
        box.setElevation(10f);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0, -2, 1f);
        p.setMargins(6, 10, 6, 10);

        TextView i = new TextView(this);
        i.setText(icon);
        i.setTextSize(34);
        i.setGravity(Gravity.CENTER);
        box.addView(i);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(15);
        t.setTypeface(null, Typeface.BOLD);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        t.setPadding(4, 12, 4, 0);
        box.addView(t);

        box.setClickable(true);
        box.setFocusable(true);
        box.setContentDescription(title.replace("\n", " "));
        box.setOnClickListener(action);

        row.addView(box, p);
    }

    // MASJID REGISTRATION

    private void showMasjidRegistration() {
        screen(
            "registration",
            "🕌 REGISTER MASJID",
            "Create a permanent Masjid record"
        );

        EditText name = field("Masjid Name",
            InputType.TYPE_CLASS_TEXT);
        EditText country = field("Country",
            InputType.TYPE_CLASS_TEXT);
        EditText state = field("State / Province",
            InputType.TYPE_CLASS_TEXT);
        EditText city = field("City",
            InputType.TYPE_CLASS_TEXT);
        EditText address = field("Full Address",
            InputType.TYPE_CLASS_TEXT);
        EditText phone = field("Contact Number",
            InputType.TYPE_CLASS_PHONE);
        EditText currency = field(
            "ISO Currency Code, e.g. INR, USD, AED",
            InputType.TYPE_CLASS_TEXT
        );

        currency.setText("INR");

        button("Register Masjid", GREEN, v -> {
            FirebaseUser user = auth.getCurrentUser();

            if (user == null || !signedIn()) {
                toast("Verified email login required");
                return;
            }

            String n = val(name);
            String c = val(country);
            String s = val(state);
            String cityValue = val(city);
            String a = val(address);
            String p = val(phone);
            String cur = val(currency)
                .toUpperCase(Locale.US);

            if (n.isEmpty() || c.isEmpty()
                || cityValue.isEmpty()
                || n.length() > 150
                || c.length() > 100
                || s.length() > 100
                || cityValue.length() > 100
                || a.length() > 500
                || p.length() > 30
                || !cur.matches("[A-Z]{3}")) {
                toast("Check required details and currency code");
                return;
            }

            Map<String, Object> data = new HashMap<>();
            data.put("name", n);
            data.put("country", c);
            data.put("state", s);
            data.put("city", cityValue);
            data.put("address", a);
            data.put("phone", p);
            data.put("currency", cur);
            data.put("adminUid", user.getUid());
            data.put("createdAt", FieldValue.serverTimestamp());

            db.collection("masjids")
                .add(data)
                .addOnSuccessListener(ref -> {
                    selectedMasjidId = ref.getId();
                    selectedMasjidName = n;
                    selectedCurrency = cur;

                    screen(
                        "success",
                        "REGISTRATION SUCCESSFUL",
                        "Your Masjid has been saved"
                    );

                    label("Masjid: " + n);
                    label("Unique Masjid ID:\n" +
                        selectedMasjidId);
                    label("Save this ID for reference.");
                    back();
                })
                .addOnFailureListener(e ->
                    toast("Registration failed: " + error(e))
                );
        });

        back();
    }

    // SELECT REGISTERED MASJID

    private void showMasjidList() {
        screen(
            "masjidList",
            "🏛 MY MASJIDS",
            "Select the Masjid you want to manage"
        );

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            showLogin();
            return;
        }

        label("Loading registered Masjids...");

        db.collection("masjids")
            .whereEqualTo("adminUid", user.getUid())
            .get()
            .addOnSuccessListener(snapshot -> {
                screen(
                    "masjidList",
                    "🏛 MY MASJIDS",
                    "Select your Masjid"
                );

                if (snapshot.isEmpty()) {
                    label("No registered Masjid found.");
                }

                for (QueryDocumentSnapshot doc : snapshot) {
                    String id = doc.getId();
                    String name = doc.getString("name");
                    String currency = doc.getString("currency");

                    if (name == null) name = "Masjid";
                    if (currency == null) currency = "INR";

                    final String selectedName = name;
                    final String selectedCode = currency;

                    button(
                        "🕌 " + name,
                        GREEN,
                        v -> {
                            selectedMasjidId = id;
                            selectedMasjidName = selectedName;
                            selectedCurrency = selectedCode;
                            showDashboard();
                        }
                    );
                }

                back();
            })
            .addOnFailureListener(e -> {
                toast("Unable to load Masjids: " + error(e));
            });
    }

    // MEMBER REGISTRATION

    private void showMembers() {
        if (!requireMasjid()) return;

        screen(
            "members",
            "👥 MASJID PEOPLE",
            selectedMasjidName
        );

        heading("Register Member");

        EditText name = field(
            "Full Name",
            InputType.TYPE_CLASS_TEXT
        );

        EditText role = field(
            "Designation / Role",
            InputType.TYPE_CLASS_TEXT
        );

        EditText phone = field(
            "Mobile Number",
            InputType.TYPE_CLASS_PHONE
        );

        EditText email = field(
            "Email Address (optional)",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        label(
            "Examples: President, Vice-President, " +
            "General Secretary, Treasurer, " +
            "Committee Member, General Member"
        );

        button("Save Member", PURPLE, v -> {
            String n = val(name);
            String r = val(role);
            String p = val(phone);
            String e = val(email);

            if (n.isEmpty() || r.isEmpty()
                || n.length() > 150
                || r.length() > 80
                || p.length() > 30
                || e.length() > 254) {
                toast("Check member name and designation");
                return;
            }

            Map<String, Object> data = new HashMap<>();
            data.put("name", n);
            data.put("role", r);
            data.put("phone", p);
            data.put("email", e);
            data.put("createdAt", FieldValue.serverTimestamp());
            data.put("createdBy", auth.getUid());

            db.collection("masjids")
                .document(selectedMasjidId)
                .collection("members")
                .add(data)
                .addOnSuccessListener(ref -> {
                    toast("Member saved successfully");
                    showMembers();
                })
                .addOnFailureListener(err ->
                    toast("Save failed: " + error(err))
                );
        });

        button("View All Members", BLUE,
            v -> showMemberReport());

        back();
    }

    // PEOPLE REPORT

    private void showMemberReport() {
        if (!requireMasjid()) return;

        screen(
            "peopleReport",
            "👥 PEOPLE REPORT",
            selectedMasjidName
        );

        label("Loading members...");

        db.collection("masjids")
            .document(selectedMasjidId)
            .collection("members")
            .get()
            .addOnSuccessListener(snapshot -> {
                screen(
                    "peopleReport",
                    "👥 PEOPLE REPORT",
                    selectedMasjidName
                );

                label("Total Members: " + snapshot.size());

                if (snapshot.isEmpty()) {
                    label("No members registered.");
                }

                int number = 1;

                for (QueryDocumentSnapshot doc : snapshot) {
                    String name = doc.getString("name");
                    String role = doc.getString("role");
                    String phone = doc.getString("phone");

                    label(
                        number++ + ". " +
                        (name == null ? "" : name) +
                        "\nDesignation: " +
                        (role == null ? "" : role) +
                        "\nPhone: " +
                        (phone == null ? "" : phone)
                    );
                }

                back();
            })
            .addOnFailureListener(e ->
                toast("Unable to load members: " + error(e))
            );
    }

    // FINANCIAL ENTRY

    private void showTransactionForm(String category) {
        if (!requireMasjid()) return;

        String title;

        switch (category) {
            case "donations":
                title = "DONATIONS";
                break;
            case "contributions":
                title = "MONTHLY CONTRIBUTIONS";
                break;
            case "friday_collections":
                title = "FRIDAY COLLECTIONS";
                break;
            default:
                title = "EXPENSES";
        }

        screen(
            "transaction",
            "💰 " + title,
            selectedMasjidName + " | " + selectedCurrency
        );

        EditText description = field(
            "Name / Description",
            InputType.TYPE_CLASS_TEXT
        );

        EditText amount = field(
            "Amount (" + selectedCurrency + ")",
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        EditText reference = field(
            "Reference / Month / Purpose (optional)",
            InputType.TYPE_CLASS_TEXT
        );

        label(
            "All saved transactions will appear " +
            "in the financial report."
        );

        button("Save Transaction", GREEN, v -> {
            String desc = val(description);
            String amountText = val(amount);
            String ref = val(reference);

            if (desc.isEmpty() || desc.length() > 200
                || ref.length() > 200
                || !validMoney(amountText)) {
                toast("Enter valid description and amount");
                return;
            }

            BigDecimal value = new BigDecimal(amountText);
            long amountMinor = value.movePointRight(2)
                .longValueExact();

            Map<String, Object> data = new HashMap<>();

            data.put("description", desc);
            data.put("amountMinor", amountMinor);
            data.put("reference", ref);
            data.put("currency", selectedCurrency);
            data.put("createdBy", auth.getUid());
            data.put(
                "createdAt",
                FieldValue.serverTimestamp()
            );

            db.collection("masjids")
                .document(selectedMasjidId)
                .collection(category)
                .add(data)
                .addOnSuccessListener(doc -> {
                    toast("Transaction saved successfully");
                    showTransactionForm(category);
                })
                .addOnFailureListener(e ->
                    toast("Save failed: " + error(e))
                );
        });

        back();
    }

    // FINANCIAL REPORTS

    private void showReports() {
        if (!requireMasjid()) return;

        screen(
            "reports",
            "📊 FINANCIAL REPORT",
            selectedMasjidName
        );

        label("Loading actual financial records...");

        String[] categories = {
            "donations",
            "contributions",
            "friday_collections",
            "expenses"
        };

        long[] totals = new long[4];
        int[] counts = new int[4];
        int[] completed = {0};
        boolean[] failed = {false};

        for (int i = 0; i < categories.length; i++) {
            final int index = i;

            db.collection("masjids")
                .document(selectedMasjidId)
                .collection(categories[index])
                .get()
                .addOnSuccessListener(snapshot -> {
                    long sum = 0;
                    int count = 0;

                    for (QueryDocumentSnapshot doc : snapshot) {
                        Long amount = doc.getLong("amountMinor");

                        if (amount != null) {
                            try {
                                sum = Math.addExact(sum, amount);
                                count++;
                            } catch (ArithmeticException ex) {
                                failed[0] = true;
                            }
                        }
                    }

                    totals[index] = sum;
                    counts[index] = count;
                    completed[0]++;

                    if (completed[0] == 4) {
                        renderFinancialReport(
                            totals,
                            counts,
                            failed[0]
                        );
                    }
                })
                .addOnFailureListener(e -> {
                    failed[0] = true;
                    completed[0]++;

                    if (completed[0] == 4) {
                        renderFinancialReport(
                            totals,
                            counts,
                            true
                        );
                    }
                });
        }
    }

    private String minorMoney(long minor) {
        return selectedCurrency + " " +
            BigDecimal.valueOf(minor, 2)
                .toPlainString();
    }

    private void renderFinancialReport(
        long[] totals,
        int[] counts,
        boolean failed
    ) {
        screen(
            "reports",
            "📊 FINANCIAL REPORT",
            selectedMasjidName
        );

        if (failed) {
            label(
                "Some records could not be loaded. " +
                "Totals are unavailable. Please retry."
            );
            button("Retry Report", BLUE,
                v -> showReports());
            back();
            return;
        }

        try {
            long income = Math.addExact(
                Math.addExact(totals[0], totals[1]),
                totals[2]
            );

            long balance = Math.subtractExact(
                income,
                totals[3]
            );

            heading("INCOME");

            label(
                "Donations: " + minorMoney(totals[0]) +
                "\nRecords: " + counts[0]
            );

            label(
                "Monthly Contributions: " +
                minorMoney(totals[1]) +
                "\nRecords: " + counts[1]
            );

            label(
                "Friday Collections: " +
                minorMoney(totals[2]) +
                "\nRecords: " + counts[2]
            );

            heading("TOTAL INCOME");
            label(minorMoney(income));

            heading("TOTAL EXPENSES");
            label(minorMoney(totals[3]));

            heading("AVAILABLE BALANCE");
            label(minorMoney(balance));

            label(
                "Balance is calculated from saved " +
                "income and expense transactions. " +
                "Opening balances are not included."
            );

        } catch (ArithmeticException e) {
            label("Financial total exceeds supported range.");
        }

        button(
            "View All Masjid People",
            PURPLE,
            v -> showMemberReport()
        );

        back();
    }

    // ADMINISTRATION

    private void showAdministration() {
        if (!requireMasjid()) return;

        screen(
            "administration",
            "⚙️ ADMINISTRATION",
            selectedMasjidName
        );

        FirebaseUser user = auth.getCurrentUser();

        label(
            "Masjid ID:\n" + selectedMasjidId
        );

        label(
            "Administrator:\n" +
            (user == null ? "" : user.getEmail())
        );

        label(
            "Currency: " + selectedCurrency
        );

        label(
            "This version restricts Masjid data " +
            "management to its registering administrator."
        );

        label(
            "Committee roles are recorded as member " +
            "details. Additional login permissions " +
            "for committee members are not enabled yet."
        );

        button(
            "Change Selected Masjid",
            BLUE,
            v -> showMasjidList()
        );

        back();
    }

    @Override
    public void onBackPressed() {
        if ("login".equals(currentPage)
            || "dashboard".equals(currentPage)) {
            super.onBackPressed();
        } else {
            showDashboard();
        }
    }
}
