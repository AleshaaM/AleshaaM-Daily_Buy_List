package com.example.dailybuylist1.fragments;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dailybuylist1.DatabaseHelper;
import com.example.dailybuylist1.models.Purchase;
import com.example.dailybuylist1.adapters.PurchaseAdapter;
import com.example.dailybuylist1.R;
import com.example.dailybuylist1.SoundUtils;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PurchasesFragment extends Fragment {

    private RecyclerView rvTodayPurchases;
    private PurchaseAdapter purchaseAdapter;
    private FloatingActionButton fabAdd;
    private DatabaseHelper dbHelper;

    private List<Purchase> allPurchases;
    private List<Purchase> purchaseList;

    private SharedPreferences filterPrefs;
    private Button activeTabButton = null;
    private int selectedColor;
    private int unselectedColor;

    private Spinner spCategory;
    private Button btnDate, btnAll;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_purchases, container, false);



        dbHelper = new DatabaseHelper(requireContext());
        filterPrefs = requireContext().getSharedPreferences("filter_prefs", Context.MODE_PRIVATE);

        // استخراج الألوان من الثيم
        TypedValue typedValue = new TypedValue();
        requireContext().getTheme().resolveAttribute(com.google.android.material.R.attr.colorSecondary, typedValue, true);
        selectedColor = typedValue.data;
        unselectedColor = (selectedColor & 0x00FFFFFF) | 0x4D000000;

        // إعداد RecyclerView
        rvTodayPurchases = view.findViewById(R.id.rv_today_purchases);
        rvTodayPurchases.setLayoutManager(new LinearLayoutManager(getContext()));

        // تحميل جميع المشتريات
        allPurchases = dbHelper.getAllPurchases();
        purchaseList = new ArrayList<>(allPurchases);

        purchaseAdapter = new PurchaseAdapter();
        purchaseAdapter.setPurchases(purchaseList);
        rvTodayPurchases.setAdapter(purchaseAdapter);

        // زر الإضافة العائم
        FloatingActionButton fabAdd = view.findViewById(R.id.fab_add_purchase);
        fabAdd.setOnClickListener(v -> {
            SoundUtils.playClickSound();
            showAddDialog();
        });

        // إعداد التبويبات  (زرين + Spinner)
        btnDate = view.findViewById(R.id.btn_date);
        btnAll = view.findViewById(R.id.btn_all);
        spCategory = view.findViewById(R.id.sp_category);

        // تلوين الأزرار
        setTabColor(btnDate, unselectedColor);
        setTabColor(btnAll, unselectedColor);

        // ملء الـ Spinner من قاعدة البيانات
        List<String> categoryNames = new ArrayList<>();
        categoryNames.add("كل التصنيفات"); // الخيار الافتراضي
        categoryNames.addAll(dbHelper.getAllCategoryNames());
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, categoryNames);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(spinnerAdapter);

        // مستمعات الأزرار
        btnDate.setOnClickListener(v -> {
            resetTabSelection(view);
            setActiveTab(btnDate);
            showDatePicker();
        });

        btnAll.setOnClickListener(v -> {
            resetTabSelection(view);
            setActiveTab(btnAll);
            spCategory.setSelection(0);
            applyFilter(null, null);
        });

        // مستمع الـ Spinner
        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    // "كل التصنيفات" -> عرض الكل
                    applyFilter(null, null);
                } else {
                    String selectedCategory = categoryNames.get(position);
                    resetTabSelection(getView());
                    applyFilter("category", selectedCategory);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // استعادة آخر فلتر محفوظ
        restoreSavedFilter();

        return view;
    }

    /*
     * تطبيق فلتر معين (تاريخ، تصنيف، عرض الكل).
      يحفظ الفلتر في SharedPreferences لاستعادته لاحقاً.
      @param type نوع الفلتر ("date", "category", "all")
      @param value القيمة المرتبطة (تاريخ أو اسم تصنيف)
     */
    private void applyFilter(String type, String value) {
        if ("category".equals(type)) {
            saveFilterPreference("category", value);
            filterPurchases(value);
        } else if ("date".equals(type)) {
            saveFilterPreference("date", value);
            List<Purchase> dateFiltered = dbHelper.getPurchasesByDate(value);
            purchaseList = new ArrayList<>(dateFiltered);
            purchaseAdapter.setPurchases(purchaseList);
        } else {
            // null: عرض الكل
            saveFilterPreference("all", null);
            filterPurchases(null);
        }
    }

    private void applyDateFilter(String dateStr) {
        applyFilter("date", dateStr);
    }

    private void applyCategoryFilter(String categoryName) {
        applyFilter("category", categoryName);
    }

    /*
      تصفية القائمة حسب اسم التصنيف (أو عرض الكل إذا null).
     * @param categoryName اسم التصنيف أو null لعرض الكل
     */
    private void filterPurchases(String categoryName) {
        if (categoryName == null) {
            purchaseList = new ArrayList<>(allPurchases);
        } else {
            purchaseList = new ArrayList<>();
            for (Purchase p : allPurchases) {
                if (p.getCategory().equals(categoryName)) {
                    purchaseList.add(p);
                }
            }
        }
        purchaseAdapter.setPurchases(purchaseList);
    }

    // ========== حفظ واستعادة التفضيلات ==========
    private void saveFilterPreference(String type, String value) {
        filterPrefs.edit()
                .putString("filter_type", type)
                .putString("filter_value", value)
                .apply();
    }

    /*
      استعادة آخر فلتر من SharedPreferences عند إعادة فتح الجزء.
      تُستدعى في onCreateView بعد تحميل البيانات.
     */
    private void restoreSavedFilter() {
        String type = filterPrefs.getString("filter_type", null);
        String value = filterPrefs.getString("filter_value", null);
        if (type == null) return;

        View view = getView();
        if (view == null) return;

        switch (type) {
            case "category":
                // تحديد التصنيف في الـ Spinner
                String[] categories = getResources().getStringArray(R.array.categories);
                for (int i = 0; i < categories.length; i++) {
                    if (categories[i].equals(value)) {
                        spCategory.setSelection(i + 1); // +1 لأن أول عنصر هو "كل التصنيفات"
                        break;
                    }
                }
                filterPurchases(value);
                break;
            case "date":
                List<Purchase> dateFiltered = dbHelper.getPurchasesByDate(value);
                purchaseList = new ArrayList<>(dateFiltered);
                purchaseAdapter.setPurchases(purchaseList);
                setActiveTab(btnDate);
                break;
            default:
                // "all"
                spCategory.setSelection(0);
                filterPurchases(null);
                setActiveTab(btnAll);
                break;
        }
    }

    // ========== أدوات التبويبات ==========
    private void resetTabSelection(View view) {
        if (view == null) return;
        if (activeTabButton != null) {
            setTabColor(activeTabButton, unselectedColor);
        }
        setTabColor(btnDate, unselectedColor);
        setTabColor(btnAll, unselectedColor);
        activeTabButton = null;
    }

    private void setActiveTab(Button btn) {
        if (activeTabButton != null) {
            setTabColor(activeTabButton, unselectedColor);
        }
        setTabColor(btn, selectedColor);
        activeTabButton = btn;
    }

    private void setTabColor(Button btn, int color) {
        btn.setBackgroundTintList(ColorStateList.valueOf(color));
        btn.setTextColor(Color.WHITE);
    }

    // ========== منتقي التاريخ ==========
    private void showDatePicker() {
        Calendar now = Calendar.getInstance();
        new DatePickerDialog(requireContext(), (picker, year, month, day) -> {
            String dateStr = String.format(Locale.US, "%d-%02d-%02d", year, month + 1, day);
            // إلغاء اختيار الـ Spinner
            spCategory.setSelection(0);
            applyDateFilter(dateStr);
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).show();
    }

    /*
      عرض حوار إضافة مشتريات (يستخدم التخطيط dialog_add_purchase.xml).
      يتم تحميل التصنيفات ديناميكياً من قاعدة البيانات.
      عند النجاح: تشغيل صوت، تحديث القائمة، إغلاق الحوار.
     */
    private void showAddDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_purchase, null);

        TextInputEditText etName = dialogView.findViewById(R.id.dialog_item_name);
        TextInputEditText etPrice = dialogView.findViewById(R.id.dialog_price);
        TextInputEditText etQuantity = dialogView.findViewById(R.id.dialog_quantity);
        Button btnDate = dialogView.findViewById(R.id.dialog_date_button);
        Spinner spCategory = dialogView.findViewById(R.id.dialog_category);
        Button btnSave = dialogView.findViewById(R.id.dialog_save);
        Button btnCancel = dialogView.findViewById(R.id.dialog_cancel);

        // ✅ تحميل التصنيفات ديناميكياً من قاعدة البيانات
        List<String> categoryNames = dbHelper.getAllCategoryNames();
        if (categoryNames.isEmpty()) {
            categoryNames.add("أخرى"); // تصنيف افتراضي إن كانت القاعدة فارغة
        }
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, categoryNames);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(spinnerAdapter);

        final Long[] selectedDateLong = {System.currentTimeMillis()};
        SimpleDateFormat sdfDisplay = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        btnDate.setText(sdfDisplay.format(new Date(selectedDateLong[0])));

        btnDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog datePicker = new DatePickerDialog(getContext(),
                    (view, year, month, dayOfMonth) -> {
                        Calendar selected = Calendar.getInstance();
                        selected.set(year, month, dayOfMonth);
                        selectedDateLong[0] = selected.getTimeInMillis();
                        btnDate.setText(sdfDisplay.format(selected.getTime()));
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH));
            datePicker.show();
        });

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();
            String quantityStr = etQuantity.getText().toString().trim();
            // ✅ الحصول على التصنيف المختار من القائمة الديناميكية
            String category = spCategory.getSelectedItem() != null ?
                    spCategory.getSelectedItem().toString() : "";

            if (name.isEmpty() || priceStr.isEmpty() || quantityStr.isEmpty() || category.isEmpty()) {
                Toast.makeText(getContext(), "الرجاء ملء جميع الحقول", Toast.LENGTH_SHORT).show();
                return;
            }

            double price = Double.parseDouble(priceStr);
            int quantity = Integer.parseInt(quantityStr);
            long dateLong = selectedDateLong[0];

            Purchase newPurchase = new Purchase(name, category, price, quantity);
            newPurchase.setDate(dateLong);

            int catId = dbHelper.getCategoryId(category);
            if (catId != -1) {
                newPurchase.setCategoryId(catId);
            }

            long newId = dbHelper.addPurchase(newPurchase);
            newPurchase.setId(newId);

            allPurchases.add(0, newPurchase);
            purchaseList = new ArrayList<>(allPurchases);
            purchaseAdapter.setPurchases(purchaseList);
            rvTodayPurchases.scrollToPosition(0);
            Toast.makeText(getContext(), "تمت الإضافة بنجاح", Toast.LENGTH_SHORT).show();
            SoundUtils.playClickSound();
            dialog.dismiss();
        });

        dialog.show();
    }
}