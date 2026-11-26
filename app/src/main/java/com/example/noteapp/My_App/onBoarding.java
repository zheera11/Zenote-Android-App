package com.example.noteapp.My_App;



import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager.widget.ViewPager;

import com.example.noteapp.R;

import java.util.Locale;

public class onBoarding extends AppCompatActivity {

    Button skip_btn;
    ViewPager view_pager;
    Button next_btn;
    Button start_btn;
    LinearLayout linear_layout;
    SliderAdapter sliderAdapter;
    TextView[] dots;
    Animation animation;
    int current_position;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Initialize views here to avoid shadowing and NullPointerException
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        // Load language preference before setting content view
        SharedPreferences sharedPreferences = getSharedPreferences("my_language", MODE_PRIVATE);
        String language = sharedPreferences.getString("language", "en");
        applyLocale(language);


        setContentView(R.layout.activity_on_boarding);
        skip_btn = findViewById(R.id.skip_btn);
        view_pager = findViewById(R.id.view_pager);
        next_btn = findViewById(R.id.next_btn);
        start_btn = findViewById(R.id.start_btn);
        linear_layout = findViewById(R.id.do_list);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sliderAdapter = new SliderAdapter(this);
        view_pager.setAdapter(sliderAdapter);

        addDots(0);
        view_pager.addOnPageChangeListener(changeListener);
    }



    public void skip(View view) {
        Intent intent = new Intent(onBoarding.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }


    public void next(View view) {
        view_pager.setCurrentItem(current_position + 1);
    }

    public void addDots(int position) {
        dots = new TextView[3];
        linear_layout.removeAllViews();

        for (int i = 0; i < dots.length; i++) {
            dots[i] = new TextView(this);
            dots[i].setText(Html.fromHtml("&#8226;"));
            dots[i].setTextSize(35);
            linear_layout.addView(dots[i]);
        }

        if (dots.length > 0 && position < dots.length) {
            dots[position].setTextColor(getResources().getColor(R.color.blue));
        }
    }

    ViewPager.OnPageChangeListener changeListener = new ViewPager.OnPageChangeListener() {
        @Override
        public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
        }

        @Override
        public void onPageSelected(int position) {
            addDots(position);
            current_position = position;

            if (position == 0) {
                skip_btn.setVisibility(View.VISIBLE);
                next_btn.setVisibility(View.VISIBLE);
                start_btn.setVisibility(View.INVISIBLE);
            } else if (position == 1) {
                skip_btn.setVisibility(View.VISIBLE);
                next_btn.setVisibility(View.VISIBLE);
                start_btn.setVisibility(View.INVISIBLE);
            } else {
                skip_btn.setVisibility(View.INVISIBLE);
                next_btn.setVisibility(View.INVISIBLE);
                animation = AnimationUtils.loadAnimation(onBoarding.this, R.anim.image_anim);
                start_btn.setVisibility(View.VISIBLE);
                start_btn.setAnimation(animation);
            }
        }

        @Override
        public void onPageScrollStateChanged(int state) {
        }
    };



    public void changeLanguage(View view) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.title_warning);
        builder.setMessage(R.string.message_warning);
        builder.setPositiveButton(R.string.yes, (dialogInterface, i) -> {
            SharedPreferences sharedPreferences = getSharedPreferences("my_language", MODE_PRIVATE);
            String language = sharedPreferences.getString("language", "en");
            String newLanguage = language.equals("en") ? "ku" : "en";
            setLocale(newLanguage);
            restartApp();
        });
        builder.setNegativeButton(R.string.no, (dialogInterface, i) -> {
            dialogInterface.dismiss();
        });
        AlertDialog dialog = builder.create();
        dialog.show();

    }


    private void applyLocale(String language) {
        Locale locale = new Locale(language);
        Locale.setDefault(locale);
        Resources resources = getResources();
        Configuration configuration = resources.getConfiguration();
        configuration.setLocale(locale);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            configuration.setLayoutDirection(locale);
        }
        resources.updateConfiguration(configuration, resources.getDisplayMetrics());
    }

    private void setLocale(String language) {
        SharedPreferences sharedPreferences = getSharedPreferences("my_language", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("language", language);
        editor.apply();
        applyLocale(language);
    }

    private void restartApp() {
        Intent intent = new Intent(this, onBoarding.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }


}