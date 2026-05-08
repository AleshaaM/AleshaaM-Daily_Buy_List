package com.example.dailybuylist1.fragments;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.dailybuylist1.models.Category;
import com.example.dailybuylist1.DatabaseHelper;
import com.example.dailybuylist1.R;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;


import java.util.ArrayList;
import java.util.Calendar;

import java.util.List;
import java.util.Locale;

public class StatsFragment extends Fragment {

    private TextView tvTotal;
    private LinearLayout containerCategories;
    private PieChart pieChart;
    private DatabaseHelper dbHelper;
    private SharedPreferences prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stats, container, false);
        dbHelper = new DatabaseHelper(requireContext());
        prefs = requireContext().getSharedPreferences("stats_prefs", Context.MODE_PRIVATE);

        tvTotal = view.findViewById(R.id.tv_total);
        containerCategories = view.findViewById(R.id.container_categories);
        pieChart = view.findViewById(R.id.pie_chart);

        Button btnDay = view.findViewById(R.id.btn_pick_day);
        Button btnMonth = view.findViewById(R.id.btn_pick_month);
        Button btnYear = view.findViewById(R.id.btn_pick_year);

        btnDay.setOnClickListener(v -> pickDay());
        btnMonth.setOnClickListener(v -> pickMonth());
        btnYear.setOnClickListener(v -> pickYear());

        // استعادة آخر اختيار
        loadSavedSelection();

        return view;
    }

    /*
      فتح DatePickerDialog لاختيار يوم، ثم حساب start/end timestamps
      وحفظ الاختيار في SharedPreferences وعرض النتائج.
     */
    private void pickDay() {
        Calendar now = Calendar.getInstance();
        new DatePickerDialog(requireContext(), (picker, year, month, day) -> {
            Calendar start = Calendar.getInstance();
            start.set(year, month, day, 0, 0, 0);
            long startMillis = start.getTimeInMillis();
            Calendar end = Calendar.getInstance();
            end.set(year, month, day, 23, 59, 59);
            long endMillis = end.getTimeInMillis();
            String dateStr = String.format(Locale.US, "%d-%02d-%02d", year, month + 1, day);
            saveAndLoad("day", dateStr, startMillis, endMillis);
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).show();
    }

    // ========== اختيار شهر ==========
    private void pickMonth() {
        Calendar now = Calendar.getInstance();
        new DatePickerDialog(requireContext(), (picker, year, month, day) -> {
            Calendar start = Calendar.getInstance();
            start.set(year, month, 1, 0, 0, 0);
            long startMillis = start.getTimeInMillis();
            Calendar end = Calendar.getInstance();
            end.set(year, month, start.getActualMaximum(Calendar.DAY_OF_MONTH), 23, 59, 59);
            long endMillis = end.getTimeInMillis();
            String monthStr = String.format(Locale.US, "%d-%02d", year, month + 1);
            saveAndLoad("month", monthStr, startMillis, endMillis);
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), 1).show();
    }

    // ========== اختيار سنة ==========
    private void pickYear() {
        Calendar now = Calendar.getInstance();
        new DatePickerDialog(requireContext(), (picker, year, month, day) -> {
            Calendar start = Calendar.getInstance();
            start.set(year, 0, 1, 0, 0, 0);
            long startMillis = start.getTimeInMillis();
            Calendar end = Calendar.getInstance();
            end.set(year, 11, 31, 23, 59, 59);
            long endMillis = end.getTimeInMillis();
            String yearStr = String.valueOf(year);
            saveAndLoad("year", yearStr, startMillis, endMillis);
        }, now.get(Calendar.YEAR), 0, 1).show();
    }

    /*
      حفظ الفترة (نوع، قيمة، startMillis، endMillis) في SharedPreferences
      ثم استدعاء loadStats.
     */
    private void saveAndLoad(String type, String value, long startMillis, long endMillis) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("period_type", type);
        editor.putString("period_value", value);
        editor.putLong("start_millis", startMillis);
        editor.putLong("end_millis", endMillis);
        editor.apply();
        loadStats(type, value, startMillis, endMillis);
    }

    /*
      استعادة الفترة المخزنة من SharedPreferences (إن وجدت)
      وتنفيذ loadStats عند بدء الجزء.
     */
    private void loadSavedSelection() {
        String type = prefs.getString("period_type", null);
        String value = prefs.getString("period_value", null);
        long start = prefs.getLong("start_millis", 0);
        long end = prefs.getLong("end_millis", 0);
        if (type != null && value != null && start > 0 && end > 0) {
            loadStats(type, value, start, end);
        }
    }

    /*
      استعلام قاعدة البيانات بناءً على نوع الفترة (يوم/شهر/سنة)
      لجلب الإجمالي وقائمة CategoryStat.
      @param type "day", "month", "year"
      @param value قيمة نصية (مثال "2025-03-15")
     */
    private void loadStats(String type, String value, long start, long end) {
        double total = 0;
        List<Category> cats = new ArrayList<>();
        String title = "";
        switch (type) {
            case "day":
                total = dbHelper.getDayTotal(start, end);
                cats = dbHelper.getDayCategories(start, end);
                title = "يوم " + value;
                break;
            case "month":
                total = dbHelper.getMonthTotal(start, end);
                cats = dbHelper.getMonthCategories(start, end);
                title = "شهر " + value;
                break;
            case "year":
                total = dbHelper.getYearTotal(start, end);
                cats = dbHelper.getYearCategories(start, end);
                title = "سنة " + value;
                break;
        }
        showResults(title, total, cats);
    }

    /*
      عرض النتائج: تحديث TextView الإجمالي، مسح حاوية التصنيفات وإعادة بنائها،
     رسم مخطط PieChart باستخدام MPAndroidChart.
     */
    private void showResults(String title, double total, List<Category> cats) {
        tvTotal.setText(String.format(Locale.US, "%s - الإجمالي: %s", title, formatPrice(total)));
        containerCategories.removeAllViews();

        if (cats.isEmpty()) {
            pieChart.clear();
            pieChart.setCenterText("لا توجد بيانات");
            TextView tv = new TextView(getContext());
            tv.setText("لا توجد مشتريات في هذه الفترة");
            tv.setTextSize(16);
            containerCategories.addView(tv);
            return;
        }
        ArrayList<PieEntry> entries = new ArrayList<>();
        for (Category cs : cats) {
            entries.add(new PieEntry((float) cs.getTotal(), cs.getCategory()));
        }
        PieDataSet dataSet = new PieDataSet(entries, "");
        ArrayList<Integer> colors = new ArrayList<>();
        colors.add(ContextCompat.getColor(requireContext(), R.color.secondary_pink));
        colors.add(ContextCompat.getColor(requireContext(), R.color.primary_blue));
        colors.add(ContextCompat.getColor(requireContext(), R.color.secondary_purple));
        colors.add(ContextCompat.getColor(requireContext(), R.color.secondary_blue));
        colors.add(ContextCompat.getColor(requireContext(), R.color.secondary_green));
        colors.add(ContextCompat.getColor(requireContext(), R.color.primary_purple));
        dataSet.setColors(colors);
        dataSet.setValueTextSize(12f);
        dataSet.setValueFormatter(new PercentFormatter(pieChart));
        PieData pieData = new PieData(dataSet);
        pieChart.setData(pieData);
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(40f);
        pieChart.setTransparentCircleRadius(45f);
        pieChart.setDrawEntryLabels(false);
        pieChart.setCenterText(title);
        pieChart.setCenterTextSize(16f);
        pieChart.animateY(1000);
        pieChart.invalidate();

        for (Category cs : cats) {
            TextView tv = new TextView(getContext());
            tv.setText(String.format(Locale.US, "%s: %s", cs.getCategory(), formatPrice(cs.getTotal())));
            tv.setTextSize(16);
            tv.setPadding(0, 8, 0, 8);
            containerCategories.addView(tv);
        }
    }

    private String formatPrice(double price) {
        java.text.DecimalFormat df = new java.text.DecimalFormat("0.##");
        return df.format(price) + " ل.س";
    }
}