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

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends Activity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private LinearLayout layout;
    private EditText emailInput;
    private EditText passwordInput;

    private String currentPage = "login";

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
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(DARK_GREEN);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            showLogin();
            return;
        }

        user.reload().addOnCompleteListener(
            this,
            task -> {
                FirebaseUser current =
                    auth.getCurrentUser();

                if (task.isSuccessful()
                    && current != null
                    && current.isEmailVerified()) {

                    showDashboard();

                } else {
                    auth.signOut();
                    showLogin();
                }
            }
        );
    }

    // COMMON BACKGROUND DESIGN

    private GradientDrawable background(
        int color,
        int radius
    ) {
        GradientDrawable shape =
            new GradientDrawable();

        shape.setColor(color);
        shape.setCornerRadius(radius);

        return shape;
    }

    private LinearLayout.LayoutParams params() {

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(
                -1,
                -2
            );

        p.setMargins(0, 8, 0, 8);

        return p;
    }

    // COMMON SCREEN

    private void screen(
        String page,
        String title,
        String subtitle
    ) {

        currentPage = page;

        ScrollView scroll =
            new ScrollView(this);

        scroll.setFillViewport(true);
        scroll.setBackgroundColor(LIGHT_BG);

        layout = new LinearLayout(this);

        layout.setOrientation(
            LinearLayout.VERTICAL
        );

        layout.setPadding(
            28, 32, 28, 45
        );

        scroll.addView(layout);

        setContentView(scroll);

        TextView heading =
            new TextView(this);

        heading.setText(title);
        heading.setTextSize(27);

        heading.setTypeface(
            null,
            Typeface.BOLD
        );

        heading.setTextColor(Color.WHITE);
        heading.setGravity(Gravity.CENTER);

        heading.setPadding(
            18, 30, 18, 30
        );

        heading.setBackground(
            background(GREEN, 24)
        );

        layout.addView(
            heading,
            params()
        );

        label(subtitle);
    }

    private void label(String text) {

        TextView view =
            new TextView(this);

        view.setText(text);
        view.setTextSize(16);

        view.setTextColor(
            Color.rgb(45, 55, 65)
        );

        view.setPadding(
            10, 15, 10, 15
        );

        layout.addView(
            view,
            params()
        );
    }

    private EditText field(
        String hint,
        int type
    ) {

        EditText input =
            new EditText(this);

        input.setHint(hint);
        input.setInputType(type);
        input.setSingleLine(true);
        input.setTextSize(16);

        input.setPadding(
            20, 18, 20, 18
        );

        input.setBackground(
            background(Color.WHITE, 18)
        );

        layout.addView(
            input,
            params()
        );

        return input;
    }

    private void button(
        String text,
        int color,
        View.OnClickListener listener
    ) {

        Button b = new Button(this);

        b.setText(text);
        b.setTextSize(16);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);

        b.setBackground(
            background(color, 20)
        );

        b.setPadding(
            12, 18, 12, 18
        );

        b.setOnClickListener(listener);

        layout.addView(
            b,
            params()
        );
    }

    private void toast(String text) {

        Toast.makeText(
            this,
            text,
            Toast.LENGTH_LONG
        ).show();
    }

    private String value(EditText input) {

        return input.getText()
            .toString()
            .trim();
    }

    private String errorMessage(Exception error) {

        if (error == null ||
            error.getLocalizedMessage() == null) {

            return "Please try again";
        }

        return error.getLocalizedMessage();
    }

    // LUXURY 3D LOGIN SCREEN

    private void showLogin() {

        currentPage = "login";

        ScrollView scroll =
            new ScrollView(this);

        scroll.setFillViewport(true);

        scroll.setBackgroundColor(
            Color.rgb(242, 248, 245)
        );

        layout = new LinearLayout(this);

        layout.setOrientation(
            LinearLayout.VERTICAL
        );

        layout.setPadding(
            26, 35, 26, 35
        );

        scroll.addView(layout);
        setContentView(scroll);

        // PREMIUM MASJID HEADER

        LinearLayout header =
            new LinearLayout(this);

        header.setOrientation(
            LinearLayout.VERTICAL
        );

        header.setGravity(Gravity.CENTER);

        header.setPadding(
            20, 35, 20, 35
        );

        GradientDrawable headerBg =
            new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[] {
                    Color.rgb(3, 60, 47),
                    Color.rgb(10, 120, 87),
                    Color.rgb(27, 166, 115)
                }
            );

        headerBg.setCornerRadius(35);

        header.setBackground(headerBg);
        header.setElevation(14f);

        TextView mosque =
            new TextView(this);

        mosque.setText("🕌");
        mosque.setTextSize(65);
        mosque.setGravity(Gravity.CENTER);

        header.addView(mosque);

        TextView title =
            new TextView(this);

        title.setText("MASJID FUND");
        title.setTextSize(30);

        title.setTypeface(
            null,
            Typeface.BOLD
        );

        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);

        header.addView(title);

        TextView subtitle =
            new TextView(this);

        subtitle.setText(
            "WORLDWIDE MASJID MANAGEMENT"
        );

        subtitle.setTextSize(12);

        subtitle.setTextColor(
            Color.rgb(255, 220, 125)
        );

        subtitle.setGravity(Gravity.CENTER);

        subtitle.setPadding(
            0, 12, 0, 0
        );

        header.addView(subtitle);

        layout.addView(
            header,
            params()
        );

        // WELCOME MESSAGE

        TextView welcome =
            new TextView(this);

        welcome.setText(
            "Assalamu Alaikum!"
        );

        welcome.setTextSize(24);

        welcome.setTypeface(
            null,
            Typeface.BOLD
        );

        welcome.setTextColor(DARK_GREEN);
        welcome.setGravity(Gravity.CENTER);

        welcome.setPadding(
            10, 25, 10, 5
        );

        layout.addView(welcome);

        TextView message =
            new TextView(this);

        message.setText(
            "Welcome Back\n" +
            "Sign in to manage your Masjid"
        );

        message.setTextSize(15);

        message.setTextColor(
            Color.rgb(85, 100, 95)
        );

        message.setGravity(Gravity.CENTER);

        message.setPadding(
            10, 5, 10, 20
        );

        layout.addView(message);

        // EMAIL FIELD

        emailInput = field(
            "Email Address",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        emailInput.setElevation(5f);
        emailInput.setMinimumHeight(65);

        // PASSWORD FIELD

        passwordInput = field(
            "Password",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        passwordInput.setElevation(5f);
        passwordInput.setMinimumHeight(65);

        // LUXURY LOGIN BUTTONS

        luxuryLoginButton(
            "🔐  Secure Login",
            GREEN,
            v -> login()
        );

        luxuryLoginButton(
            "✨  Create New Account",
            BLUE,
            v -> register()
        );

        luxuryLoginButton(
            "🔑  Forgot Password",
            ORANGE,
            v -> resetPassword()
        );

        luxuryLoginButton(
            "📧  Resend Verification Email",
            PURPLE,
            v -> resendVerification()
        );

        // FOOTER

        TextView footer =
            new TextView(this);

        footer.setText(
            "Secure • Transparent • Worldwide"
        );

        footer.setTextSize(13);
        footer.setTextColor(DARK_GREEN);
        footer.setGravity(Gravity.CENTER);

        footer.setPadding(
            10, 25, 10, 10
        );

        layout.addView(footer);
    }

    // LUXURY LOGIN BUTTON DESIGN

    private void luxuryLoginButton(
        String text,
        int color,
        View.OnClickListener listener
    ) {

        Button loginButton =
            new Button(this);

        loginButton.setText(text);
        loginButton.setTextSize(16);
        loginButton.setAllCaps(false);
        loginButton.setTextColor(Color.WHITE);

        GradientDrawable bg =
            new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[] {
                    lightenColor(color),
                    color
                }
            );

        bg.setCornerRadius(25);

        loginButton.setBackground(bg);
        loginButton.setElevation(9f);
        loginButton.setMinimumHeight(65);

        loginButton.setPadding(
            12, 15, 12, 15
        );

        loginButton.setOnClickListener(listener);

        LinearLayout.LayoutParams p =
            params();

        p.setMargins(0, 10, 0, 10);

        layout.addView(loginButton, p);
    }

    // FIREBASE LOGIN

    private void login() {

        String email = value(emailInput);

        String password =
            passwordInput.getText().toString();

        if (email.isEmpty() ||
            password.isEmpty()) {

            toast("Enter email and password");
            return;
        }

        auth.signInWithEmailAndPassword(
            email,
            password
        ).addOnCompleteListener(
            this,
            task -> {

                if (!task.isSuccessful()) {

                    toast(
                        "Login failed: " +
                        errorMessage(
                            task.getException()
                        )
                    );

                    return;
                }

                FirebaseUser user =
                    auth.getCurrentUser();

                if (user == null) {
                    toast("User not found");
                    return;
                }

                user.reload().addOnCompleteListener(
                    this,
                    reloadTask -> {

                        if (reloadTask.isSuccessful()
                            && user.isEmailVerified()) {

                            showDashboard();

                        } else {

                            auth.signOut();

                            toast(
                                "Please verify your email first"
                            );

                            showLogin();
                        }
                    }
                );
            }
        );
    }

    // ACCOUNT REGISTRATION

    private void register() {

        String email = value(emailInput);

        String password =
            passwordInput.getText().toString();

        if (email.isEmpty() ||
            password.length() < 6) {

            toast(
                "Enter valid email and password of at least 6 characters"
            );

            return;
        }

        auth.createUserWithEmailAndPassword(
            email,
            password
        ).addOnCompleteListener(
            this,
            task -> {

                if (!task.isSuccessful()) {

                    toast(
                        "Registration failed: " +
                        errorMessage(
                            task.getException()
                        )
                    );

                    return;
                }

                FirebaseUser user =
                    auth.getCurrentUser();

                if (user == null) {
                    toast("Registration error");
                    return;
                }

                user.sendEmailVerification()
                    .addOnCompleteListener(
                        this,
                        result -> {

                            if (result.isSuccessful()) {

                                toast(
                                    "Verification email sent"
                                );

                            } else {

                                toast(
                                    "Account created. Please resend verification."
                                );
                            }

                            auth.signOut();
                            showLogin();
                        }
                    );
            }
        );
    }

    // PASSWORD RESET

    private void resetPassword() {

        String email = value(emailInput);

        if (email.isEmpty()) {
            toast("Enter email address");
            return;
        }

        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener(
                this,
                task -> {

                    if (task.isSuccessful()) {

                        toast(
                            "Password reset email requested"
                        );

                    } else {

                        toast(
                            "Password reset failed: " +
                            errorMessage(
                                task.getException()
                            )
                        );
                    }
                }
            );
    }

    // RESEND VERIFICATION

    private void resendVerification() {

        String email = value(emailInput);

        String password =
            passwordInput.getText().toString();

        if (email.isEmpty() ||
            password.isEmpty()) {

            toast("Enter email and password");
            return;
        }

        auth.signInWithEmailAndPassword(
            email,
            password
        ).addOnCompleteListener(
            this,
            task -> {

                if (!task.isSuccessful()) {
                    toast("Authentication failed");
                    return;
                }

                FirebaseUser user =
                    auth.getCurrentUser();

                if (user == null) {
                    auth.signOut();
                    return;
                }

                user.sendEmailVerification()
                    .addOnCompleteListener(
                        this,
                        result -> {

                            toast(
                                result.isSuccessful()
                                ? "Verification email sent"
                                : "Unable to send verification email"
                            );

                            auth.signOut();
                            showLogin();
                        }
                    );
            }
        );
    }

    // LUXURY 3D COLOURFUL DASHBOARD

    private void showDashboard() {

        currentPage = "dashboard";

        ScrollView scroll =
            new ScrollView(this);

        scroll.setFillViewport(true);
        scroll.setBackgroundColor(LIGHT_BG);

        layout = new LinearLayout(this);

        layout.setOrientation(
            LinearLayout.VERTICAL
        );

        layout.setPadding(
            22, 28, 22, 35
        );

        scroll.addView(layout);

        setContentView(scroll);

        // PREMIUM GREEN GRADIENT HEADER

        LinearLayout header =
            new LinearLayout(this);

        header.setOrientation(
            LinearLayout.VERTICAL
        );

        header.setGravity(Gravity.CENTER);

        header.setPadding(
            20, 32, 20, 32
        );

        GradientDrawable headerBg =
            new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[] {
                    Color.rgb(4, 65, 51),
                    Color.rgb(12, 126, 91),
                    Color.rgb(28, 159, 111)
                }
            );

        headerBg.setCornerRadius(35);

        header.setBackground(headerBg);
        header.setElevation(14f);

        TextView mosque =
            new TextView(this);

        mosque.setText("🕌");
        mosque.setTextSize(48);
        mosque.setGravity(Gravity.CENTER);

        header.addView(mosque);

        TextView title =
            new TextView(this);

        title.setText("MASJID FUND");
        title.setTextSize(29);
        title.setTextColor(Color.WHITE);

        title.setTypeface(
            null,
            Typeface.BOLD
        );

        title.setGravity(Gravity.CENTER);

        header.addView(title);

        TextView subtitle =
            new TextView(this);

        subtitle.setText(
            "WORLDWIDE MASJID MANAGEMENT"
        );

        subtitle.setTextSize(12);

        subtitle.setTextColor(
            Color.rgb(255, 224, 137)
        );

        subtitle.setGravity(Gravity.CENTER);

        subtitle.setPadding(
            0, 10, 0, 0
        );

        header.addView(subtitle);

        layout.addView(
            header,
            params()
        );

        // WELCOME CARD

        FirebaseUser user =
            auth.getCurrentUser();

        TextView welcome =
            new TextView(this);

        welcome.setText(
            "Assalamu Alaikum!\n" +
            (
                user != null &&
                user.getEmail() != null
                ? user.getEmail()
                : "Welcome"
            )
        );

        welcome.setTextSize(17);

        welcome.setTypeface(
            null,
            Typeface.BOLD
        );

        welcome.setTextColor(DARK_GREEN);

        welcome.setPadding(
            22, 24, 22, 24
        );

        welcome.setBackground(
            background(Color.WHITE, 24)
        );

        welcome.setElevation(7f);

        layout.addView(
            welcome,
            params()
        );

        // SECTION TITLE

        TextView section =
            new TextView(this);

        section.setText(
            "MANAGEMENT DASHBOARD"
        );

        section.setTextSize(19);

        section.setTypeface(
            null,
            Typeface.BOLD
        );

        section.setTextColor(DARK_GREEN);

        section.setPadding(
            8, 24, 8, 12
        );

        layout.addView(section);

        // DASHBOARD ROWS

        LinearLayout row1 =
            new LinearLayout(this);

        row1.setOrientation(
            LinearLayout.HORIZONTAL
        );

        LinearLayout row2 =
            new LinearLayout(this);

        row2.setOrientation(
            LinearLayout.HORIZONTAL
        );

        LinearLayout row3 =
            new LinearLayout(this);

        row3.setOrientation(
            LinearLayout.HORIZONTAL
        );

        // REGISTER MASJID

        addDashboardCard(
            row1,
            "🕌",
            "Register\nMasjid",
            GREEN,
            v -> showMasjidRegistration()
        );

        // DONATIONS

        addDashboardCard(
            row1,
            "💰",
            "Donations",
            BLUE,
            v -> showDonations()
        );

        // EXPENSES

        addDashboardCard(
            row2,
            "🧾",
            "Expenses",
            ORANGE,
            v -> showExpenses()
        );

        // MEMBERS

        addDashboardCard(
            row2,
            "👥",
            "Members &\nCommittee",
            PURPLE,
            v -> showMembers()
        );

        // REPORTS

        addDashboardCard(
            row3,
            "📊",
            "Reports &\nPeople",
            GOLD,
            v -> showReports()
        );

        // ADMINISTRATION

        addDashboardCard(
            row3,
            "⚙️",
            "Administration",
            RED,
            v -> showAdministration()
        );

        layout.addView(row1);
        layout.addView(row2);
        layout.addView(row3);

        // FOOTER

        TextView footer =
            new TextView(this);

        footer.setText(
            "Secure • Transparent • Worldwide"
        );

        footer.setTextSize(13);
        footer.setGravity(Gravity.CENTER);
        footer.setTextColor(DARK_GREEN);

        footer.setPadding(
            10, 24, 10, 12
        );

        layout.addView(footer);

        button(
            "Logout",
            Color.rgb(50, 60, 70),
            v -> {
                auth.signOut();
                showLogin();
            }
        );
    }

    // LUXURY 3D DASHBOARD CARD

    private void addDashboardCard(
        LinearLayout row,
        String icon,
        String title,
        int color,
        View.OnClickListener listener
    ) {

        LinearLayout card =
            new LinearLayout(this);

        card.setOrientation(
            LinearLayout.VERTICAL
        );

        card.setGravity(Gravity.CENTER);

        card.setPadding(
            8, 22, 8, 22
        );

        GradientDrawable bg =
            new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[] {
                    lightenColor(color),
                    color
                }
            );

        bg.setCornerRadius(28);

        card.setBackground(bg);
        card.setElevation(12f);
        card.setMinimumHeight(165);

        LinearLayout.LayoutParams cp =
            new LinearLayout.LayoutParams(
                0,
                -2,
                1f
            );

        cp.setMargins(
            6, 10, 6, 10
        );

        card.setLayoutParams(cp);

        TextView iconView =
            new TextView(this);

        iconView.setText(icon);
        iconView.setTextSize(35);
        iconView.setGravity(Gravity.CENTER);

        card.addView(iconView);

        TextView titleView =
            new TextView(this);

        titleView.setText(title);
        titleView.setTextSize(15);

        titleView.setTypeface(
            null,
            Typeface.BOLD
        );

        titleView.setTextColor(Color.WHITE);
        titleView.setGravity(Gravity.CENTER);

        titleView.setPadding(
            3, 14, 3, 0
        );

        card.addView(titleView);

        card.setClickable(true);
        card.setFocusable(true);

        card.setContentDescription(
            title.replace("\n", " ")
        );

        card.setOnClickListener(listener);

        row.addView(card);
    }

    // GRADIENT COLOUR EFFECT

    private int lightenColor(int color) {

        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);

        r = Math.min(255, r + 45);
        g = Math.min(255, g + 45);
        b = Math.min(255, b + 45);

        return Color.rgb(r, g, b);
    }

    // PERMANENT MASJID REGISTRATION

    private void showMasjidRegistration() {

        screen(
            "registration",
            "REGISTER MASJID",
            "Worldwide Masjid Registration"
        );

        EditText name = field(
            "Masjid Name",
            InputType.TYPE_CLASS_TEXT
        );

        EditText country = field(
            "Country",
            InputType.TYPE_CLASS_TEXT
        );

        EditText state = field(
            "State / Province",
            InputType.TYPE_CLASS_TEXT
        );

        EditText city = field(
            "City",
            InputType.TYPE_CLASS_TEXT
        );

        EditText address = field(
            "Full Address",
            InputType.TYPE_CLASS_TEXT
        );

        EditText phone = field(
            "Contact Number",
            InputType.TYPE_CLASS_PHONE
        );

        button(
            "Register Masjid",
            GREEN,
            v -> {

                FirebaseUser user =
                    auth.getCurrentUser();

                if (user == null) {
                    toast("Please login first");
                    return;
                }

                String masjidName = value(name);
                String masjidCountry = value(country);
                String masjidState = value(state);
                String masjidCity = value(city);
                String masjidAddress = value(address);
                String masjidPhone = value(phone);

                if (masjidName.isEmpty()
                    || masjidCountry.isEmpty()
                    || masjidCity.isEmpty()) {

                    toast(
                        "Enter Masjid Name, Country and City"
                    );

                    return;
                }

                user.reload().addOnCompleteListener(
                    this,
                    reloadTask -> {

                        if (!reloadTask.isSuccessful()
                            || !user.isEmailVerified()) {

                            toast(
                                "Please verify your email first"
                            );

                            return;
                        }

                        user.getIdToken(true)
                            .addOnCompleteListener(
                                this,
                                tokenTask -> {

                                    if (!tokenTask.isSuccessful()) {

                                        toast(
                                            "Authentication refresh failed"
                                        );

                                        return;
                                    }

                                    saveMasjid(
                                        user,
                                        masjidName,
                                        masjidCountry,
                                        masjidState,
                                        masjidCity,
                                        masjidAddress,
                                        masjidPhone
                                    );
                                }
                            );
                    }
                );
            }
        );

        back();
    }

    // SAVE MASJID TO FIRESTORE

    private void saveMasjid(
        FirebaseUser user,
        String name,
        String country,
        String state,
        String city,
        String address,
        String phone
    ) {

        String masjidId =
            db.collection("masjids")
                .document()
                .getId();

        Map<String, Object> data =
            new HashMap<>();

        data.put("name", name);
        data.put("country", country);
        data.put("state", state);
        data.put("city", city);
        data.put("address", address);
        data.put("phone", phone);

        data.put(
            "adminUid",
            user.getUid()
        );

        data.put(
            "createdAt",
            FieldValue.serverTimestamp()
        );

        db.collection("masjids")
            .document(masjidId)
            .set(data)
            .addOnSuccessListener(
                unused -> {

                    screen(
                        "registrationSuccess",
                        "REGISTRATION SUCCESSFUL",
                        "Your Masjid has been registered"
                    );

                    label(
                        "Masjid Name:\n" + name
                    );

                    label(
                        "Your Unique Masjid ID:\n" +
                        masjidId
                    );

                    label(
                        "Please save this Masjid ID for future reference."
                    );

                    button(
                        "Back to Dashboard",
                        GREEN,
                        v -> showDashboard()
                    );
                }
            )
            .addOnFailureListener(
                error -> {

                    toast(
                        "Registration failed: " +
                        errorMessage(error)
                    );
                }
            );
    }

    // DONATIONS

    private void showDonations() {

        screen(
            "donations",
            "DONATIONS",
            "Donation Management"
        );

        EditText donor = field(
            "Donor Name",
            InputType.TYPE_CLASS_TEXT
        );

        EditText amount = field(
            "Donation Amount",
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        EditText purpose = field(
            "Donation Purpose",
            InputType.TYPE_CLASS_TEXT
        );

        button(
            "Review Donation",
            BLUE,
            v -> {

                if (value(donor).isEmpty()
                    || !positiveAmount(value(amount))) {

                    toast(
                        "Enter donor name and positive amount"
                    );

                    return;
                }

                toast(
                    "Donation form checked. Database saving will be enabled next."
                );
            }
        );

        label(
            "Donation records are not saved in this version."
        );

        back();
    }

    // EXPENSES

    private void showExpenses() {

        screen(
            "expenses",
            "EXPENSES",
            "Expense Management"
        );

        EditText description = field(
            "Expense Description",
            InputType.TYPE_CLASS_TEXT
        );

        EditText amount = field(
            "Expense Amount",
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        button(
            "Review Expense",
            ORANGE,
            v -> {

                if (value(description).isEmpty()
                    || !positiveAmount(value(amount))) {

                    toast(
                        "Enter expense details and positive amount"
                    );

                    return;
                }

                toast(
                    "Expense form checked. Database saving will be enabled next."
                );
            }
        );

        label(
            "Expense records are not saved in this version."
        );

        back();
    }

    // AMOUNT VALIDATION

    private boolean positiveAmount(String input) {

        try {

            double amount =
                Double.parseDouble(input);

            return !Double.isNaN(amount)
                && !Double.isInfinite(amount)
                && amount > 0;

        } catch (NumberFormatException error) {

            return false;
        }
    }

    // MEMBERS AND COMMITTEE

    private void showMembers() {

        screen(
            "members",
            "MASJID PEOPLE",
            "Committee and General Members"
        );

        EditText name = field(
            "Member Name",
            InputType.TYPE_CLASS_TEXT
        );

        EditText designation = field(
            "Designation",
            InputType.TYPE_CLASS_TEXT
        );

        EditText phone = field(
            "Mobile Number",
            InputType.TYPE_CLASS_PHONE
        );

        button(
            "Review Member",
            PURPLE,
            v -> {

                if (value(name).isEmpty()
                    || value(designation).isEmpty()) {

                    toast(
                        "Enter member name and designation"
                    );

                    return;
                }

                toast(
                    "Member form checked. Database saving will be enabled next."
                );
            }
        );

        label(
            "Member records will appear after secure database integration."
        );

        back();
    }

    // REPORTS

    private void showReports() {

        screen(
            "reports",
            "MASJID REPORTS",
            "Financial and People Reports"
        );

        label(
            "FINANCIAL SUMMARY\n\n" +
            "Total Donations: Not available\n\n" +
            "Total Expenses: Not available\n\n" +
            "Available Balance: Not available"
        );

        label(
            "MASJID PEOPLE REPORT\n\n" +
            "President\n" +
            "Vice-President\n" +
            "Secretary\n" +
            "Treasurer\n" +
            "Committee Members\n" +
            "General Members\n" +
            "Donors"
        );

        label(
            "Actual member details and financial figures will appear after secure Firestore integration."
        );

        back();
    }

    // ADMINISTRATION

    private void showAdministration() {

        screen(
            "administration",
            "ADMINISTRATION",
            "Masjid Management"
        );

        label(
            "Planned User Roles:\n\n" +
            "Administrator\n" +
            "President\n" +
            "Vice-President\n" +
            "Secretary\n" +
            "Treasurer\n" +
            "Committee Members\n" +
            "General Members"
        );

        label(
            "The registering user's UID is stored as the initial administrator. Role management will be enabled after secure permissions are implemented."
        );

        back();
    }

    // BACK TO DASHBOARD

    private void back() {

        button(
            "Back to Dashboard",
            GREEN,
            v -> showDashboard()
        );
    }

    @Override
    public void onBackPressed() {

        if ("login".equals(currentPage)
            || "dashboard".equals(currentPage)) {

            super.onBackPressed();
            return;
        }

        showDashboard();
    }
}
