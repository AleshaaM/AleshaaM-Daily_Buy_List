package com.example.dailybuylist1.activities;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.dailybuylist1.R;
import com.example.dailybuylist1.SoundUtils;
import com.example.dailybuylist1.fragments.ThemeSelectorDialogFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private NavController navController;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(updateBaseContextLocale(newBase));
    }

    private Context updateBaseContextLocale(Context context) {
        Locale locale = new Locale("ar");
        Locale.setDefault(locale);
        Configuration config = context.getResources().getConfiguration();
        config.setLocale(locale);
        return context.createConfigurationContext(config);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SoundUtils.init(getApplicationContext());
        SharedPreferences prefs = getSharedPreferences("app_settings", MODE_PRIVATE);



        boolean isDark = prefs.getBoolean("dark_mode", false);

        AppCompatDelegate.setDefaultNightMode(
                isDark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
        applyTheme(); // يستدعي setTheme
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        applyWindowInsets();


        //  ربط العناصر
        Toolbar toolbar = findViewById(R.id.toolbar);
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        //  إعداد شريط الأدوات
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        // إعداد التنقل
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        navController = navHostFragment.getNavController();
        NavigationUI.setupWithNavController(bottomNav, navController);
        NavigationUI.setupWithNavController(bottomNav, navController);


// ✅ تطبيق الألوان الديناميكية على أيقونات ونصوص BottomNavigationView
        applyDynamicColorsToBottomNav(bottomNav);
    }

    private void applyDynamicColorsToBottomNav(BottomNavigationView bottomNav) {
        // استخراج اللون الأساسي من الثيم الحالي
        TypedValue typedSecondary = new TypedValue();
       getTheme().resolveAttribute(com.google.android.material.R.attr.colorSecondary, typedSecondary, true);
        int secondaryColor = typedSecondary.data;

        // استخراج لون مناسب للعناصر غير النشطة (مثل colorOnSurface)
        TypedValue typedOnSurface = new TypedValue();
        getTheme().resolveAttribute(com.google.android.material.R.attr.colorSecondary, typedSecondary, true);
        int normalColor = typedOnSurface.data;

        // جعل اللون العادي شفافًا قليلاً (60% معتم) حتى لا يطغى على النشط
        int unselectedColor = (normalColor & 0x80FFFFFF) | 0x4D000000; // 40% معتم

        // حالات الألوان
        int[][] states = new int[][]{
                new int[]{android.R.attr.state_checked},
                new int[]{-android.R.attr.state_checked}
        };
        int[] colors = new int[]{
                secondaryColor,
                unselectedColor
        };

        ColorStateList colorStateList = new ColorStateList(states, colors);
        bottomNav.setItemIconTintList(colorStateList);
        bottomNav.setItemTextColor(colorStateList);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_item, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.mode) {
            SoundUtils.playClickSound();
            new ThemeSelectorDialogFragment().show(getSupportFragmentManager(), "ThemeSelector");
            return true;
        } else if (id == R.id.info) {
            showAboutDialog();
            SoundUtils.playClickSound();
            return true;
        } else if (id == R.id.exit) {
            finish();
            SoundUtils.playClickSound();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void applyTheme() {
        SharedPreferences prefs = getSharedPreferences("app_settings", MODE_PRIVATE);
        String theme = prefs.getString("theme_color", "pink");
        boolean isDark = prefs.getBoolean("dark_mode", false);

        if (isDark) {
            switch (theme) {
                case "purple": setTheme(R.style.Theme_App_Purple); break;
                case "blue": setTheme(R.style.Theme_App_Blue); break;
                case "green": setTheme(R.style.Theme_App_Green); break;
                default: setTheme(R.style.Theme_App_Light); break;
            }
        } else {
            switch (theme) {
                case "purple": setTheme(R.style.Theme_App_Purple); break;
                case "blue": setTheme(R.style.Theme_App_Blue); break;
                case "green": setTheme(R.style.Theme_App_Green); break;
                default: setTheme(R.style.Theme_App_Light); break;
            }
        }
    }

    private void showAboutDialog() {
        try {
            String appName = getString(R.string.app_name);
            String versionName;
            try {
                versionName = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            } catch (Exception e) {
                versionName = "1.0";
            }

            View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_about, null);
            TextView tvAppName = dialogView.findViewById(R.id.tv_app_name);
            TextView tvAppVersion = dialogView.findViewById(R.id.tv_app_version);

            if (tvAppName == null || tvAppVersion == null) {
                Toast.makeText(this, "خطأ: معرفات TextViews غير موجودة في dialog_about.xml", Toast.LENGTH_LONG).show();
                return;
            }

            tvAppName.setText(appName);
            tvAppVersion.setText("الإصدار " + versionName);

            AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.MyDialogTheme);
            builder.setView(dialogView);
            builder.setPositiveButton("حسنًا", null);
            builder.show();
        } catch (Exception e) {
            Toast.makeText(this, "حدث خطأ: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void applyWindowInsets() {
        // الحصول على الحاوية الجذرية التي تحتوي المحتوى
        View rootView = findViewById(android.R.id.content);
        if (rootView == null) return;

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            // استخراج ارتفاع شريط الحالة
            int statusBarHeight = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;

            // تطبيقه كحشوة علوية فقط إذا كان هناك شريط حالة مرئي
            v.setPadding(0, statusBarHeight, 0, 0);

            return insets; // نعيد الـ insets ليستمر النظام في التعامل معها
        });
    }

}