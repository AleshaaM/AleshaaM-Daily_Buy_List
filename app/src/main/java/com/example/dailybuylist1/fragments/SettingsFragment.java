package com.example.dailybuylist1.fragments;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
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
import com.example.dailybuylist1.adapters.PurchaseManageAdapter;
import com.example.dailybuylist1.R;
import com.example.dailybuylist1.SoundUtils;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SettingsFragment extends Fragment {

    private RecyclerView rvManagePurchases;
    private PurchaseManageAdapter manageAdapter;
    private List<Purchase> purchaseList;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        dbHelper = new DatabaseHelper(requireContext());

        rvManagePurchases = view.findViewById(R.id.rv_categories);
        rvManagePurchases.setLayoutManager(new LinearLayoutManager(getContext()));

        // تحميل جميع المشتريات
        purchaseList = dbHelper.getAllPurchases();

        manageAdapter = new PurchaseManageAdapter(new PurchaseManageAdapter.OnPurchaseActionListener() {
            @Override
            public void onEditClick(Purchase purchase, int position) {
                showEditDialog(purchase, position);
            }

            @Override
            public void onDeleteClick(Purchase purchase, int position) {
                new AlertDialog.Builder(requireContext())
                        .setTitle("حذف المشتريات")
                        .setMessage("هل أنت متأكد من حذف " + purchase.getItemName() + "؟")
                        .setPositiveButton("نعم", (dialog, which) -> {
                            dbHelper.deletePurchase(purchase.getId());
                            purchaseList.remove(position);
                            manageAdapter.setPurchases(purchaseList);
                            Toast.makeText(getContext(), "تم الحذف", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("لا", null)
                        .show();
            }
        });

        manageAdapter.setPurchases(purchaseList);
        rvManagePurchases.setAdapter(manageAdapter);

        // زر إضافة مشتريات
        Button btnAdd = view.findViewById(R.id.btn_add_purchase);
        btnAdd.setOnClickListener(v -> showAddDialog());

        // زر إضافة تصنيف
        Button btnAddCategory = view.findViewById(R.id.btn_add_new_category);
        btnAddCategory.setOnClickListener(v -> showAddCategoryDialog());

        return view;
    }

    /*
      حوار إضافة منتج جديد – يستخدم نفس تخطيط dialog_add_purchase.
      بعد الإضافة، يتم تحديث القائمة مباشرة (purchaseList).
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

        // تحميل التصنيفات ديناميكياً من قاعدة البيانات
        List<String> categoryNames = dbHelper.getAllCategoryNames();
        if (categoryNames.isEmpty()) {
            categoryNames.add("أخرى");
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
            new DatePickerDialog(getContext(),
                    (view, year, month, dayOfMonth) -> {
                        Calendar selected = Calendar.getInstance();
                        selected.set(year, month, dayOfMonth);
                        selectedDateLong[0] = selected.getTimeInMillis();
                        btnDate.setText(sdfDisplay.format(selected.getTime()));
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();
            String quantityStr = etQuantity.getText().toString().trim();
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

            // تحديث القائمة مباشرة
            purchaseList.add(0, newPurchase);
            manageAdapter.setPurchases(purchaseList);
            rvManagePurchases.scrollToPosition(0);
            Toast.makeText(getContext(), "تمت الإضافة بنجاح", Toast.LENGTH_SHORT).show();
            SoundUtils.playClickSound();

            dialog.dismiss();
        });

        dialog.show();
    }

    /*
      حوار تعديل منتج – يملأ الحقول بالقيم الحالية.
      عند الحفظ: تحديث الكائن في القائمة وتحديث قاعدة البيانات.
      @param purchase المنتج المراد تعديله
      @param position موقعه في القائمة
     */
    private void showEditDialog(Purchase purchase, int position) {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_edit_purchase, null);

        TextInputEditText etName = dialogView.findViewById(R.id.dialog_item_name);
        TextInputEditText etPrice = dialogView.findViewById(R.id.dialog_price);
        TextInputEditText etQuantity = dialogView.findViewById(R.id.dialog_quantity);
        Button btnDate = dialogView.findViewById(R.id.dialog_date_button);
        Spinner spCategory = dialogView.findViewById(R.id.dialog_category);
        Button btnSave = dialogView.findViewById(R.id.dialog_save);
        Button btnCancel = dialogView.findViewById(R.id.dialog_cancel);

        // تحميل التصنيفات ديناميكياً
        List<String> categoryNames = dbHelper.getAllCategoryNames();
        if (categoryNames.isEmpty()) {
            categoryNames.add("أخرى");
        }
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, categoryNames);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(spinnerAdapter);

        etName.setText(purchase.getItemName());
        etPrice.setText(String.valueOf(purchase.getPrice()));
        etQuantity.setText(String.valueOf(purchase.getQuantity()));

        SimpleDateFormat sdfDisplay = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        btnDate.setText(sdfDisplay.format(new Date(purchase.getDate())));

        // تحديد التصنيف الحالي في الـ Spinner
        int index = categoryNames.indexOf(purchase.getCategory());
        if (index != -1) {
            spCategory.setSelection(index);
        }

        btnDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(purchase.getDate());
            new DatePickerDialog(getContext(),
                    (view, year, month, dayOfMonth) -> {
                        Calendar selected = Calendar.getInstance();
                        selected.set(year, month, dayOfMonth);
                        purchase.setDate(selected.getTimeInMillis());
                        btnDate.setText(sdfDisplay.format(selected.getTime()));
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String newName = etName.getText().toString().trim();
            String newPriceStr = etPrice.getText().toString().trim();
            String newQuantityStr = etQuantity.getText().toString().trim();
            String newCategory = spCategory.getSelectedItem().toString();

            if (newName.isEmpty() || newPriceStr.isEmpty() || newQuantityStr.isEmpty()) {
                Toast.makeText(getContext(), "الرجاء ملء جميع الحقول", Toast.LENGTH_SHORT).show();
                return;
            }

            double newPrice = Double.parseDouble(newPriceStr);
            int newQuantity = Integer.parseInt(newQuantityStr);

            purchase.setItemName(newName);
            purchase.setPrice(newPrice);
            purchase.setQuantity(newQuantity);
            purchase.setCategory(newCategory);

            int newCatId = dbHelper.getCategoryId(newCategory);
            if (newCatId != -1) {
                purchase.setCategoryId(newCatId);
            }

            dbHelper.updatePurchase(purchase);

            purchaseList.set(position, purchase);
            manageAdapter.setPurchases(purchaseList);
            Toast.makeText(getContext(), "تم التعديل بنجاح", Toast.LENGTH_SHORT).show();
            SoundUtils.playClickSound();
            dialog.dismiss();
        });

        dialog.show();
    }

    /*
      حوار بسيط لإضافة تصنيف جديد باستخدام EditText.
      بعد الإضافة يتم إعلام المستخدم .
     */
    private void showAddCategoryDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        final EditText input = new EditText(getContext());
        input.setHint("اسم التصنيف");
        input.setMinHeight(48);
        builder.setTitle("إضافة تصنيف جديد");
        builder.setView(input);

        builder.setPositiveButton("إضافة", (dialog, which) -> {
            String name = input.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(getContext(), "الرجاء إدخال اسم التصنيف", Toast.LENGTH_SHORT).show();
                return;
            }
            if (dbHelper.getCategoryId(name) != -1) {
                Toast.makeText(getContext(), "هذا التصنيف موجود بالفعل", Toast.LENGTH_SHORT).show();
                return;
            }
            long result = dbHelper.addCategory(name);
            if (result != -1) {
                Toast.makeText(getContext(), "تمت إضافة التصنيف بنجاح", Toast.LENGTH_SHORT).show();
                SoundUtils.playClickSound();
            } else {
                Toast.makeText(getContext(), "فشل في إضافة التصنيف", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("إلغاء", null);
        builder.show();
    }
}