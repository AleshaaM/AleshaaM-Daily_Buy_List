package com.example.dailybuylist1.fragments;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;

import com.example.dailybuylist1.R;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class ThemeSelectorDialogFragment extends BottomSheetDialogFragment {

    private static final String PREFS_NAME = "app_settings";
    private static final String KEY_THEME_COLOR = "theme_color";
    private static final String KEY_DARK_MODE = "dark_mode";
    private SwitchCompat switchDarkMode;
    private ImageView colorPink, colorPurple, colorBlue, colorGreen;
    private String selectedColor = "pink"; // الافتراضي وردي
    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        return new BottomSheetDialog(requireContext(), getTheme());
    }
    /*
      تهيئة واجهة الحوار: ربط SwitchCompat، ImageViews الدوائر، أزرار تطبيق/إلغاء.
      قراءة الإعدادات المحفوظة مسبقاً وتطبيقها على عناصر التحكم.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_theme_selector, container, false);

        // ربط العناصر
        switchDarkMode = view.findViewById(R.id.switch_dark_mode);
        colorPink = view.findViewById(R.id.color_pink);
        colorPurple = view.findViewById(R.id.color_purple);
        colorBlue = view.findViewById(R.id.color_blue);
        colorGreen = view.findViewById(R.id.color_green);
        Button btnCancel = view.findViewById(R.id.btn_cancel);
        Button btnApply = view.findViewById(R.id.btn_apply);

        // قراءة الإعدادات الحالية
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean isDark = prefs.getBoolean(KEY_DARK_MODE, false);
        selectedColor = prefs.getString(KEY_THEME_COLOR, "pink");

        // تعيين حالة السويتش
        switchDarkMode.setChecked(isDark);
        highlightSelectedColor();

        // اختيار اللون
        View.OnClickListener colorListener = v -> {
            int id = v.getId();
            if (id == R.id.color_pink) selectedColor = "pink";
            else if (id == R.id.color_purple) selectedColor = "purple";
            else if (id == R.id.color_blue) selectedColor = "blue";
            else if (id == R.id.color_green) selectedColor = "green";
            highlightSelectedColor();
        };
        colorPink.setOnClickListener(colorListener);
        colorPurple.setOnClickListener(colorListener);
        colorBlue.setOnClickListener(colorListener);
        colorGreen.setOnClickListener(colorListener);

        // زر إلغاء
        btnCancel.setOnClickListener(v -> dismiss());

        // زر تطبيق
        btnApply.setOnClickListener(v -> {
            boolean darkMode = switchDarkMode.isChecked();
            int nightMode = darkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;

            // حفظ الإعدادات
            prefs.edit()
                    .putString(KEY_THEME_COLOR, selectedColor)
                    .putBoolean(KEY_DARK_MODE, darkMode)
                    .apply();

            // تطبيق الوضع الداكن فوراً
            AppCompatDelegate.setDefaultNightMode(nightMode);

            // إعادة تشغيل النشاط لتطبيق اللون الجديد والوضع الداكن
            if (getActivity() != null) {
                getActivity().recreate();
            }
            dismiss();
        });

        return view;
    }

    private void highlightSelectedColor() {
        colorPink.setAlpha(selectedColor.equals("pink") ? 1.0f : 0.5f);
        colorPurple.setAlpha(selectedColor.equals("purple") ? 1.0f : 0.5f);
        colorBlue.setAlpha(selectedColor.equals("blue") ? 1.0f : 0.5f);
        if (colorGreen != null) colorGreen.setAlpha(selectedColor.equals("green") ? 1.0f : 0.5f);
    }
}