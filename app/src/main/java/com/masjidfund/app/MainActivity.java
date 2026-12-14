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

    private void message(String text
