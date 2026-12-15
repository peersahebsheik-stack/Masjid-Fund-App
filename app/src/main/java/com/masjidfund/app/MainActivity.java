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

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(GREEN);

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

    // COLOURFUL SCREEN DESIGN

    private GradientDrawable background(
            int color,
            int radius) {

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

    private void screen(
            String page,
            String title,
            String subtitle) {

        currentPage = page;

        ScrollView scroll =
                new ScrollView(this);

        scroll.setFillViewport(true);

        scroll.setBackgroundColor(
                Color.rgb(244, 248, 250)
        );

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
            int type) {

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
                background(
                        Color.WHITE,
                        18
                )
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
            View.OnClickListener listener) {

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

    // LOGIN SCREEN

    private void showLogin() {

        screen(
                "login",
                "MASJID FUND APP",
                "Secure Worldwide Mosque Management"
        );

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

        button(
                "Login",
                GREEN,
                v -> login()
        );

        button(
                "Create New Account",
                BLUE,
                v -> register()
        );

        button(
                "Forgot Password",
                ORANGE,
                v -> resetPassword()
        );

        button(
                "Resend Verification Email",
                PURPLE,
                v -> resendVerification()
        );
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
                                    }
                            );
                }
        );
    }

    // COLOURFUL DASHBOARD

    private void showDashboard() {

        screen(
                "dashboard",
                "MASJID FUND",
                "Worldwide Mosque Management"
        );

        FirebaseUser user =
                auth.getCurrentUser();

        if (user != null) {

            label(
                    "Welcome\n" +
                    user.getEmail()
            );
        }

        label(
                "Manage Masjid Registration, Donations, Expenses, Members and Reports"
        );

        button(
                "Register New Masjid",
                GREEN,
                v -> showMasjidRegistration()
        );

        button(
                "Donations",
                BLUE,
                v -> showDonations()
        );

        button(
                "Expenses",
                ORANGE,
                v -> showExpenses()
        );

        button(
                "Members & Committee",
                PURPLE,
                v -> showMembers()
        );

        button(
                "Reports & Masjid People",
                GOLD,
                v -> showReports()
        );

        button(
                "Administration",
                RED,
                v -> showAdministration()
        );

        button(
                "Logout",
                Color.DKGRAY,
                v -> {

                    auth.signOut();
                    showLogin();
                }
        );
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
            String phone) {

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
                                    "Masjid Name:\n" +
                                    name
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

    // MEMBERS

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

    // BACK BUTTON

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
