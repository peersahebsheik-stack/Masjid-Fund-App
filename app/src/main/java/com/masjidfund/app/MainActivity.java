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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(
            Color.rgb(20, 95, 65)
        );

        auth = FirebaseAuth.getInstance();

        FirebaseUser user = auth.getCurrentUser();

        if (user != null) {
            user.reload().addOnCompleteListener(task -> {
                if (task.isSuccessful()
                        && auth.getCurrentUser() != null
                        && auth.getCurrentUser().isEmailVerified()) {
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
        heading.setTextColor(
            Color.rgb(20, 95, 65)
        );
        heading.setGravity(Gravity.CENTER);

        layout.addView(heading);

        TextView subtitle = new TextView(this);
        subtitle.setText(
            "Secure Mosque Fund Management"
        );
        subtitle.setTextSize(15);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 15, 0, 35);

        layout.addView(subtitle);
    }

    private EditText addInput(
            String hint,
            int inputType) {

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
        button.setOnClickListener(listener);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );

        params.setMargins(0, 15, 0, 0);

        layout.addView(button, params);
    }

    private void message(String text) {
        Toast.makeText(
            this,
            text,
            Toast.LENGTH_LONG
        ).show();
    }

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
                                "Account created, but verification email failed. Please retry."
                            );
                        }

                        auth.signOut();
                    });
            });
    }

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

                    message(
                        "Password reset email requested"
                    );

                } else {

                    message(
                        "Unable to process password reset"
                    );
                }
            });
    }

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

                            message(
                                "Verification email sent"
                            );

                        } else {

                            message(
                                "Unable to send verification email"
                            );
                        }

                        auth.signOut();
                    });
            });
    }

    private void showDashboard() {

        createScreen("MASJID FUND DASHBOARD");

        FirebaseUser user = auth.getCurrentUser();

        if (user != null) {

            TextView welcome = new TextView(this);

            welcome.setText(
                "Welcome\n" + user.getEmail()
            );

            welcome.setTextSize(18);
            welcome.setGravity(Gravity.CENTER);
            welcome.setPadding(0, 20, 0, 30);

            layout.addView(welcome);
        }

        TextView info = new TextView(this);

        info.setText(
            "Login Successful!\n\n" +
            "Welcome to Masjid Fund App.\n\n" +
            "Your account is authenticated with Firebase.\n\n" +
            "Masjid registration, donations, expenses, " +
            "committee management and financial reports " +
            "will be added in the next development phase."
        );

        info.setTextSize(17);
        info.setGravity(Gravity.CENTER);

        layout.addView(info);

        addButton("Logout", v -> {
            auth.signOut();
            showLogin();
        });
    }
}
