package com.trezzo.giveaway.views.activity.auth;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.trezzo.giveaway.R;
import com.trezzo.giveaway.databinding.ActivityLoginBinding;
import com.trezzo.giveaway.views.activity.MainActivity;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    Animation slideDown;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        // ********* UI ELEMENTS *********

        slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_down);

        binding.btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if("auth@trezzo.com".equals(binding.editEmail.getText().toString()) && "auth@trezzo.com".equals(binding.editPass.getText().toString())) {

                    SharedPreferences sharedPref = getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPref.edit();
                    editor.putString("userid", "1");
                    editor.putString("inviteCode", "8PTY503");
                    editor.putString("userName", "Trezzo");
                    editor.putString("emailID", "auth@trezzo.com");
                    editor.putString("testlogin", "1");
                    editor.apply();

                    Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                    startActivity(intent);
                    finish();

                }else{

                    showErrorMessage("Invalid username or password. Please try again.");
                }
            }
        });

    }

    // ********* ERROR MESSAGE *********

    private void showErrorMessage(String content) {

        binding.alertError.errorNotify.setAnimation(slideDown);
        int color = ContextCompat.getColor(this, R.color.apptheme); // or Color.parseColor("#FF0000")
        ViewCompat.setBackgroundTintList(binding.alertError.errorNotify, ColorStateList.valueOf(color));
        binding.alertError.errorNotify.setVisibility(View.VISIBLE);
        binding.alertError.errorMessage.setText(content);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                binding.alertError.errorNotify.setVisibility(View.GONE);
            }
        }, 4000);
    }
}