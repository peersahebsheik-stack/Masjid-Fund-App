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

public class MainActivity extends Activity {
    private FirebaseAuth auth;
    private LinearLayout content;
    private EditText emailInput, passwordInput;
    private String currentPage = "login";
    private static final int GREEN = Color.rgb(15, 111, 83);
    private static final int BLUE = Color.rgb(38, 101, 208);
    private static final int ORANGE = Color.rgb(218, 111, 25);
    private static final int PURPLE = Color.rgb(123, 70, 180);
    private static final int GOLD = Color.rgb(161, 113, 14);
    private static final int RED = Color.rgb(174, 57, 69);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(GREEN);
        auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) { showLogin(); return; }
        user.reload().addOnCompleteListener(this, task -> {
            FirebaseUser current = auth.getCurrentUser();
            if (task.isSuccessful() && current != null && current.isEmailVerified()) showDashboard();
            else { auth.signOut(); showLogin(); }
        });
    }

    private GradientDrawable background(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    private void screen(String page, String title, String subtitle) {
        currentPage = page;
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.rgb(244, 248, 250));
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(28, 32, 28, 45);
        scroll.addView(content);
        setContentView(scroll);
        TextView header = new TextView(this);
        header.setText(title);
        header.setTextSize(27);
        header.setTypeface(null, Typeface.BOLD);
        header.setTextColor(Color.WHITE);
        header.setGravity(Gravity.CENTER);
        header.setPadding(18, 30, 18, 12);
        header.setBackground(background(GREEN, 24));
        content.addView(header, fullWidth(0, 0));
        TextView sub = new TextView(this);
        sub.setText(subtitle);
        sub.setTextSize(15);
        sub.setTextColor(Color.DKGRAY);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(10, 18, 10, 20);
        content.addView(sub, fullWidth(0, 0));
    }

    private LinearLayout.LayoutParams fullWidth(int top, int bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, top, 0, bottom);
        return p;
    }

    private void label(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(16);
        t.setTextColor(Color.rgb(45, 55, 65));
        t.setPadding(10, 12, 10, 12);
        content.addView(t, fullWidth(0, 8));
    }

    private EditText field(String hint, int type) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setInputType(type);
        e.setSingleLine(true);
        e.setTextSize(16);
        e.setPadding(20, 18, 20, 18);
        e.setBackground(background(Color.WHITE, 18));
        content.addView(e, fullWidth(5, 12));
        return e;
    }

    private void button(String text, int color, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(16);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setBackground(background(color, 20));
        b.setPadding(12, 18, 12, 18);
        b.setOnClickListener(click);
        content.addView(b, fullWidth(7, 7));
    }

    private void toast(String text) { Toast.makeText(this, text, Toast.LENGTH_LONG).show(); }
    private String value(EditText input) { return input.getText().toString().trim(); }

    private void showLogin() {
        screen("login", "MASJID FUND APP", "Secure email login");
        emailInput = field("Email address", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        passwordInput = field("Password", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        button("Login", GREEN, v -> login());
        button("Create account", BLUE, v -> register());
        button("Forgot password", ORANGE, v -> resetPassword());
        button("Resend verification email", PURPLE, v -> resendVerification());
    }

    private void login() {
        String email = value(emailInput), password = passwordInput.getText().toString();
        if (email.isEmpty() || password.isEmpty()) { toast("Enter email and password"); return; }
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(this, task -> {
            if (!task.isSuccessful()) { toast("Login failed: " + safeError(task.getException())); return; }
            FirebaseUser user = auth.getCurrentUser();
            if (user == null) { toast("User not found"); return; }
            user.reload().addOnCompleteListener(this, reload -> {
                if (reload.isSuccessful() && user.isEmailVerified()) showDashboard();
                else { auth.signOut(); toast(reload.isSuccessful() ? "Verify your email before logging in" : "Could not check verification; try again"); }
            });
        });
    }

    private String safeError(Exception e) {
        return e == null ? "Please try again" : (e.getLocalizedMessage() == null ? "Please try again" : e.getLocalizedMessage());
    }

    private void register() {
        String email = value(emailInput), password = passwordInput.getText().toString();
        if (email.isEmpty() || password.length() < 6) { toast("Enter email and a password of at least 6 characters"); return; }
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(this, task -> {
            if (!task.isSuccessful()) { toast("Registration failed: " + safeError(task.getException())); return; }
            FirebaseUser user = auth.getCurrentUser();
            if (user == null) { toast("Registration error"); return; }
            user.sendEmailVerification().addOnCompleteListener(this, result -> {
                toast(result.isSuccessful() ? "Verification email sent. Check your inbox." : "Account created. Use resend verification to retry.");
                auth.signOut();
            });
        });
    }

    private void resetPassword() {
        String email = value(emailInput);
        if (email.isEmpty()) { toast("Enter your email address"); return; }
        auth.sendPasswordResetEmail(email).addOnCompleteListener(this, task ->
            toast(task.isSuccessful() ? "If eligible, a reset email will arrive" : "Reset failed: " + safeError(task.getException())));
    }

    private void resendVerification() {
        String email = value(emailInput), password = passwordInput.getText().toString();
        if (email.isEmpty() || password.isEmpty()) { toast("Enter email and password"); return; }
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(this, task -> {
            if (!task.isSuccessful()) { toast("Authentication failed: " + safeError(task.getException())); return; }
            FirebaseUser user = auth.getCurrentUser();
            if (user == null) { auth.signOut(); return; }
            user.sendEmailVerification().addOnCompleteListener(this, result -> {
                toast(result.isSuccessful() ? "Verification email sent" : "Unable to send verification email");
                auth.signOut();
            });
        });
    }

    private void showDashboard() {
        screen("dashboard", "MASJID FUND", "Colourful worldwide mosque management");
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) label("Welcome, " + user.getEmail());
        label("Select a section below. Database saving will be enabled after secure Masjid permissions are configured.");
        button("Masjid Registration", GREEN, v -> showMasjidRegistration());
        button("Donations", BLUE, v -> showDonations());
        button("Expenses", ORANGE, v -> showExpenses());
        button("Members & Committee", PURPLE, v -> showMembers());
        button("Reports & Masjid People", GOLD, v -> showReports());
        button("Administration", RED, v -> showAdministration());
        button("Logout", Color.DKGRAY, v -> { auth.signOut(); showLogin(); });
    }

    private void showMasjidRegistration() {
        screen("registration", "REGISTER MASJID", "Registration form preview");
        EditText name = field("Masjid name", InputType.TYPE_CLASS_TEXT);
        EditText country = field("Country", InputType.TYPE_CLASS_TEXT);
        EditText state = field("State / Province", InputType.TYPE_CLASS_TEXT);
        EditText city = field("City", InputType.TYPE_CLASS_TEXT);
        EditText address = field("Address", InputType.TYPE_CLASS_TEXT);
        EditText phone = field("Contact number", InputType.TYPE_CLASS_PHONE);
        label("The verified registering user will become the initial administrator after secure database registration is implemented.");
        button("Review Registration", GREEN, v -> {
            if (value(name).isEmpty() || value(country).isEmpty() || value(city).isEmpty()) {
                toast("Enter Masjid name, country and city"); return;
            }
            label("Preview: " + value(name) + " | " + value(city) + ", " + value(state) + ", " + value(country) + "\n" + value(address) + "\n" + value(phone));
            toast("Preview only. Nothing has been saved to Firestore.");
        });
        back();
    }

    private void showDonations() {
        screen("donations", "DONATIONS", "Record donations securely");
        EditText donor = field("Donor name", InputType.TYPE_CLASS_TEXT);
        EditText amount = field("Donation amount", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText purpose = field("Donation purpose", InputType.TYPE_CLASS_TEXT);
        button("Review Donation", BLUE, v -> {
            if (value(donor).isEmpty() || !positiveAmount(value(amount))) { toast("Enter donor name and a positive amount"); return; }
            toast("Form checked. Saving is disabled until Firestore permissions are ready.");
        });
        label("Donations are not saved in this version.");
        back();
    }

    private boolean positiveAmount(String input) {
        try { double n = Double.parseDouble(input); return !Double.isNaN(n) && !Double.isInfinite(n) && n > 0; }
        catch (NumberFormatException ex) { return false; }
    }

    private void showExpenses() {
        screen("expenses", "EXPENSES", "Track mosque expenses");
        EditText description = field("Expense description", InputType.TYPE_CLASS_TEXT);
        EditText amount = field("Expense amount", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        button("Review Expense", ORANGE, v -> {
            if (value(description).isEmpty() || !positiveAmount(value(amount))) { toast("Enter description and a positive amount"); return; }
            toast("Form checked. Saving is disabled until Firestore permissions are ready.");
        });
        label("Expenses are not saved in this version.");
        back();
    }

    private void showMembers() {
        screen("members", "MASJID PEOPLE", "Committee and general members");
        EditText name = field("Member name", InputType.TYPE_CLASS_TEXT);
        EditText designation = field("Designation (President, Treasurer, Member...)", InputType.TYPE_CLASS_TEXT);
        EditText phone = field("Phone (optional)", InputType.TYPE_CLASS_PHONE);
        button("Review Member", PURPLE, v -> {
            if (value(name).isEmpty() || value(designation).isEmpty()) { toast("Enter name and designation"); return; }
            toast("Form checked. Saving is disabled until Firestore permissions are ready.");
        });
        label("Member records will appear here after secure database integration. Phone numbers will be restricted to authorised users.");
        back();
    }

    private void showReports() {
        screen("reports", "MASJID REPORTS", "Financial and people reports");
        label("FINANCIAL SUMMARY\nTotal donations: Not available\nTotal expenses: Not available\nBalance: Not available");
        label("MASJID PEOPLE\nPresident / Vice-President\nSecretary / Treasurer\nCommittee members\nGeneral members\nDonors\nMembership status");
        label("Reports will display actual records only after Masjid-specific Firestore permissions and saving are implemented. Private contact details will require authorisation.");
        back();
    }

    private void showAdministration() {
        screen("administration", "ADMINISTRATION", "Masjid roles and access");
        label("Planned roles: Administrator, President, Secretary, Treasurer, Committee Member and General Member.");
        label("Role assignment and member access are not active yet. No user can grant themselves a role from this screen.");
        back();
    }

    private void back() { button("Back to Dashboard", GREEN, v -> showDashboard()); }

    @Override public void onBackPressed() {
        if ("login".equals(currentPage)) { super.onBackPressed(); return; }
        if ("dashboard".equals(currentPage)) { super.onBackPressed(); return; }
        showDashboard();
    }
}
