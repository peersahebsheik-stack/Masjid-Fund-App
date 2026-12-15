package com.masjidfund.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.text.InputType;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends Activity {

    private FirebaseAuth auth;
    private LinearLayout layout;
    private EditText emailInput;
    private EditText passwordInput;

    private final int GREEN = Color.rgb(20, 95, 65);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(GREEN);

        auth = FirebaseAuth.getInstance();

        FirebaseUser user = auth.getCurrentUser();

        if (user != null) {
            user.reload().addOnCompleteListener(task -> {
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
        } else {
            showLogin();
        }
    }

    private void createScreen(String title) {

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(
                Color.rgb(245, 249, 246)
        );

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 60, 40, 40);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);

        scroll.addView(layout);
        setContentView(scroll);

        TextView heading = new TextView(this);
        heading.setText(title);
        heading.setTextSize(26);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setTextColor(GREEN);
        heading.setGravity(Gravity.CENTER);

        layout.addView(heading);

        TextView subtitle = new TextView(this);
        subtitle.setText("Secure Mosque Fund Management");
        subtitle.setTextSize(15);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 15, 0, 35);

        layout.addView(subtitle);
    }

    private EditText addInput(String hint, int inputType) {

        EditText input = new EditText(this);
        input.setHint(hint);
        input.setInputType(inputType);
        input.setSingleLine(true);

        layout.addView(input);

        return input;
    }

    private void addButton(
            String text,
            View.OnClickListener listener) {

        Button button = new Button(this);

        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(16);
        button.setOnClickListener(listener);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 15, 0, 0);

        layout.addView(button, params);
    }

    private void addText(String text) {

        TextView view = new TextView(this);

        view.setText(text);
        view.setTextSize(17);
        view.setTextColor(Color.DKGRAY);
        view.setGravity(Gravity.CENTER);
        view.setPadding(0, 20, 0, 25);

        layout.addView(view);
    }

    private void message(String text) {

        Toast.makeText(
                this,
                text,
                Toast.LENGTH_LONG
        ).show();
    }

    // LOGIN SCREEN

    private void showLogin() {

        createScreen("MASJID FUND APP");

        emailInput = addInput(
                "Email Address",
                InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        passwordInput = addInput(
                "Password",
                InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        addButton("Login", v -> login());

        addButton(
                "Create New Account",
                v -> register()
        );

        addButton(
                "Forgot Password",
                v -> resetPassword()
        );

        addButton(
                "Resend Verification Email",
                v -> resendVerification()
        );
    }

    // LOGIN

    private void login() {

        String email =
                emailInput.getText().toString().trim();

        String password =
                passwordInput.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            message("Enter email and password");
            return;
        }

        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (!task.isSuccessful()) {
                        message("Login failed. Check credentials.");
                        return;
                    }

                    FirebaseUser user = auth.getCurrentUser();

                    if (user == null) {
                        message("User not found");
                        return;
                    }

                    user.reload().addOnCompleteListener(
                            reloadTask -> {

                                if (reloadTask.isSuccessful()
                                        && user.isEmailVerified()) {

                                    showDashboard();

                                } else {

                                    message(
                                            "Please verify your email first"
                                    );

                                    auth.signOut();
                                }
                            }
                    );
                });
    }

    // REGISTER

    private void register() {

        String email =
                emailInput.getText().toString().trim();

        String password =
                passwordInput.getText().toString();

        if (email.isEmpty() || password.length() < 6) {

            message(
                    "Enter valid email and password of at least 6 characters"
            );

            return;
        }

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (!task.isSuccessful()) {
                        message("Registration failed");
                        return;
                    }

                    FirebaseUser user = auth.getCurrentUser();

                    if (user == null) {
                        message("Registration error");
                        return;
                    }

                    user.sendEmailVerification()
                            .addOnCompleteListener(result -> {

                                if (result.isSuccessful()) {

                                    message(
                                            "Verification email sent. Check your inbox."
                                    );

                                } else {

                                    message(
                                            "Account created, but verification email failed."
                                    );
                                }

                                auth.signOut();
                            });
                });
    }

    // RESET PASSWORD

    private void resetPassword() {

        String email =
                emailInput.getText().toString().trim();

        if (email.isEmpty()) {
            message("Enter your email address");
            return;
        }

        auth.sendPasswordResetEmail(email)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        message("Password reset email requested");

                    } else {

                        message("Unable to process password reset");
                    }
                });
    }

    // RESEND EMAIL VERIFICATION

    private void resendVerification() {

        String email =
                emailInput.getText().toString().trim();

        String password =
                passwordInput.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            message("Enter email and password");
            return;
        }

        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (!task.isSuccessful()) {
                        message("Authentication failed");
                        return;
                    }

                    FirebaseUser user = auth.getCurrentUser();

                    if (user == null) {
                        auth.signOut();
                        return;
                    }

                    user.sendEmailVerification()
                            .addOnCompleteListener(result -> {

                                if (result.isSuccessful()) {

                                    message("Verification email sent");

                                } else {

                                    message("Unable to send verification email");
                                }

                                auth.signOut();
                            });
                });
    }

    // DASHBOARD

    private void showDashboard() {

        createScreen("MASJID FUND DASHBOARD");

        FirebaseUser user = auth.getCurrentUser();

        if (user != null) {

            addText(
                    "Welcome\n" + user.getEmail()
            );
        }

        addText(
                "Manage Mosque Donations, Expenses, Members and Reports"
        );

        addButton(
                "Dashboard",
                v -> showDashboard()
        );

        addButton(
                "Donations",
                v -> showDonations()
        );

        addButton(
                "Expenses",
                v -> showExpenses()
        );

        addButton(
                "Members",
                v -> showMembers()
        );

        addButton(
                "Reports",
                v -> showReports()
        );

        addButton(
                "Logout",
                v -> {
                    auth.signOut();
                    showLogin();
                }
        );
    }

    // DONATIONS SCREEN

    private void showDonations() {

        createScreen("DONATION MANAGEMENT");

        addText(
                "Record and manage donations received by the Masjid."
        );

        addButton(
                "Add Donation",
                v -> showAddDonation()
        );

        addButton(
                "View Donations",
                v -> message("Donation records will be available after database integration.")
        );

        addButton(
                "Back to Dashboard",
                v -> showDashboard()
        );
    }

    private void showAddDonation() {

        createScreen("ADD DONATION");

        EditText donor = addInput(
                "Donor Name",
                InputType.TYPE_CLASS_TEXT
        );

        EditText amount = addInput(
                "Donation Amount",
                InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        EditText purpose = addInput(
                "Donation Purpose",
                InputType.TYPE_CLASS_TEXT
        );

        addButton(
                "Save Donation",
                v -> {

                    String name =
                            donor.getText().toString().trim();

                    String value =
                            amount.getText().toString().trim();

                    if (name.isEmpty() || value.isEmpty()) {

                        message("Enter donor name and amount");
                        return;
                    }

                    message(
                            "Donation form validated. Database saving is not yet enabled."
                    );
                }
        );

        addButton(
                "Back",
                v -> showDonations()
        );
    }

    // EXPENSES SCREEN

    private void showExpenses() {

        createScreen("EXPENSE MANAGEMENT");

        addText(
                "Record and manage Masjid expenses."
        );

        addButton(
                "Add Expense",
                v -> showAddExpense()
        );

        addButton(
                "View Expenses",
                v -> message("Expense records will be available after database integration.")
        );

        addButton(
                "Back to Dashboard",
                v -> showDashboard()
        );
    }

    private void showAddExpense() {

        createScreen("ADD EXPENSE");

        EditText description = addInput(
                "Expense Description",
                InputType.TYPE_CLASS_TEXT
        );

        EditText amount = addInput(
                "Expense Amount",
                InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        addButton(
                "Save Expense",
                v -> {

                    if (description.getText().toString().trim().isEmpty()
                            || amount.getText().toString().trim().isEmpty()) {

                        message("Enter expense details");
                        return;
                    }

                    message(
                            "Expense form validated. Database saving is not yet enabled."
                    );
                }
        );

        addButton(
                "Back",
                v -> showExpenses()
        );
    }

    // MEMBERS SCREEN

    private void showMembers() {

        createScreen("MEMBER MANAGEMENT");

        addText(
                "Manage Masjid committee members."
        );

        addButton(
                "Add Member",
                v -> showAddMember()
        );

        addButton(
                "View Members",
                v -> message("Member records will be available after database integration.")
        );

        addButton(
                "Back to Dashboard",
                v -> showDashboard()
        );
    }

    private void showAddMember() {

        createScreen("ADD MEMBER");

        EditText name = addInput(
                "Member Name",
                InputType.TYPE_CLASS_TEXT
        );

        EditText designation = addInput(
                "Designation",
                InputType.TYPE_CLASS_TEXT
        );

        EditText phone = addInput(
                "Mobile Number",
                InputType.TYPE_CLASS_PHONE
        );

        addButton(
                "Save Member",
                v -> {

                    if (name.getText().toString().trim().isEmpty()
                            || designation.getText().toString().trim().isEmpty()) {

                        message("Enter member name and designation");
                        return;
                    }

                    message(
                            "Member form validated. Database saving is not yet enabled."
                    );
                }
        );

        addButton(
                "Back",
                v -> showMembers()
        );
    }

    // REPORTS SCREEN

    private void showReports() {

        createScreen("FINANCIAL REPORTS");

        addText(
                "Masjid Financial Summary\n\n" +
                "Total Donations: Not available\n\n" +
                "Total Expenses: Not available\n\n" +
                "Available Balance: Not available\n\n" +
                "Connect a database to generate financial reports."
        );

        addButton(
                "Back to Dashboard",
                v -> showDashboard()
        );
    }

    @Override
    public void onBackPressed() {

        showDashboard();
    }
}
