package com.example.dailybuylist1;

// DatabaseHelper.java
//        إدارة قاعدة البيانات SQLite: إنشاء الجداول، الترقية، عمليات CRUD والإحصائيات.
//         العلاقة: categories (1) ←→ purchases (many)

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.dailybuylist1.models.Category;
import com.example.dailybuylist1.models.Purchase;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {


    private static final String DB_NAME = "purchases.db";
    private static final int DB_VERSION = 2;  // زدنا الإصدار لتجنب تعارض القديم
    // ثوابت أسماء الجداول والأعمدة
    // جدول المشتريات
    private static final String TABLE_PURCHASES = "purchases";
    private static final String COL_PUR_ID = "id";
    private static final String COL_PUR_ITEM_NAME = "item_name";
    private static final String COL_PUR_CATEGORY = "category";      // اسم التصنيف النصي
    private static final String COL_PUR_PRICE = "price";
    private static final String COL_PUR_QUANTITY = "quantity";
    private static final String COL_PUR_TOTAL_COST = "total_cost";
    private static final String COL_PUR_DATE = "date";
    private static final String COL_PUR_CATEGORY_ID = "category_id"; // FK

    // جدول الفئات
    private static final String TABLE_CATEGORIES = "categories";
    private static final String COL_CAT_ID = "id";
    private static final String COL_CAT_NAME = "name";
    private static final String COL_CAT_DESCRIPTION = "description";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // ---------------------- دوال دورة الحياة ----------------------

    /*
     إنشاء الجداول وإدخال التصنيفات الافتراضية.
      تُستدعى مرة واحدة عند إنشاء قاعدة البيانات.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        // جدول الفئات
        String createCategories = "CREATE TABLE " + TABLE_CATEGORIES + " ("
                + COL_CAT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_CAT_NAME + " TEXT NOT NULL UNIQUE, "
                + COL_CAT_DESCRIPTION + " TEXT)";
        db.execSQL(createCategories);

        //   إدراج تصنيفات أولية لتجنب الجدول الفارغ
        String[] defaultCategories = {"أغذيية", "أخرى", "أدوات", "ملابس", "منظفات"};
        for (String cat : defaultCategories) {
            ContentValues cv = new ContentValues();
            cv.put(COL_CAT_NAME, cat);
            cv.put(COL_CAT_DESCRIPTION, "");
            db.insertWithOnConflict(TABLE_CATEGORIES, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
        }

        //    جدول purchases مع مفتاح خارجي
        String createPurchases = "CREATE TABLE " + TABLE_PURCHASES + " ("
                + COL_PUR_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_PUR_ITEM_NAME + " TEXT NOT NULL, "
                + COL_PUR_CATEGORY + " TEXT, "
                + COL_PUR_PRICE + " REAL, "
                + COL_PUR_QUANTITY + " INTEGER, "
                + COL_PUR_TOTAL_COST + " REAL, "
                + COL_PUR_DATE + " INTEGER, "
                + COL_PUR_CATEGORY_ID + " INTEGER, "
                + "FOREIGN KEY (" + COL_PUR_CATEGORY_ID + ") REFERENCES " + TABLE_CATEGORIES + "(" + COL_CAT_ID + "))";
        db.execSQL(createPurchases);
    }

    /*
      ترقية قاعدة البيانات – حذف الجداول وإنشائها من جديد.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PURCHASES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        onCreate(db);
    }

    // ========== عمليات المشتريات ==========

    /*إضافة عملية شراء جديدة.
      يتم حساب total_cost = price * quantity داخل الدالة (لا يُؤتمن على القادم من الخارج).
      @param purchase كائن Purchase (بدون id)
      @return id الصف المضاف، -1 إذا فشل
     */
    public long addPurchase(Purchase purchase) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PUR_ITEM_NAME, purchase.getItemName());
        values.put(COL_PUR_CATEGORY, purchase.getCategory().trim());   // ← أضف .trim()
        values.put(COL_PUR_PRICE, purchase.getPrice());
        values.put(COL_PUR_QUANTITY, purchase.getQuantity());
        values.put(COL_PUR_TOTAL_COST, purchase.getQuantity() * purchase.getPrice());
        values.put(COL_PUR_DATE, purchase.getDate());
        values.put(COL_PUR_CATEGORY_ID, purchase.getCategoryId());

        long id = db.insert(TABLE_PURCHASES, null, values);
        db.close();
        return id;
    }
    /*
      تحديث عملية شراء موجودة.
      @param purchase الكائن المُحدَّث (يجب أن يحتوي على id صحيح)
      @return عدد الصفوف المتأثرة (1=نجاح، 0=فشل)
     */
    public int updatePurchase(Purchase purchase) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PUR_ITEM_NAME, purchase.getItemName());
        values.put(COL_PUR_CATEGORY, purchase.getCategory().trim());
        values.put(COL_PUR_PRICE, purchase.getPrice());
        values.put(COL_PUR_QUANTITY, purchase.getQuantity());
        values.put(COL_PUR_TOTAL_COST, purchase.getQuantity() * purchase.getPrice());
        values.put(COL_PUR_DATE, purchase.getDate());
        values.put(COL_PUR_CATEGORY_ID, purchase.getCategoryId());

        int rows = db.update(TABLE_PURCHASES, values, COL_PUR_ID + " = ?",
                new String[]{String.valueOf(purchase.getId())});
        db.close();
        return rows;
    }

    /*
      حذف عملية شراء باستخدام المعرف.
     @param id المعرف الفريد للمنتج
     @return عدد الصفوف المتأثرة (1=نجاح)
     */
    public int deletePurchase(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_PURCHASES, COL_PUR_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public List<Purchase> getAllPurchases() {
        List<Purchase> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_PURCHASES + " ORDER BY " + COL_PUR_DATE + " DESC", null);

        if (c.moveToFirst()) {
            do {
                long id = c.getLong(c.getColumnIndexOrThrow(COL_PUR_ID));
                String itemName = c.getString(c.getColumnIndexOrThrow(COL_PUR_ITEM_NAME));
                String category = c.getString(c.getColumnIndexOrThrow(COL_PUR_CATEGORY));
                double price = c.getDouble(c.getColumnIndexOrThrow(COL_PUR_PRICE));
                int quantity = c.getInt(c.getColumnIndexOrThrow(COL_PUR_QUANTITY));
                double totalCost = c.getDouble(c.getColumnIndexOrThrow(COL_PUR_TOTAL_COST));
                long date = c.getLong(c.getColumnIndexOrThrow(COL_PUR_DATE));
                int categoryId = c.getInt(c.getColumnIndexOrThrow(COL_PUR_CATEGORY_ID));

                Purchase p = new Purchase(id, itemName, category, price, quantity, totalCost, date, categoryId);
                list.add(p);
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return list;
    }


    //====================دوال التصفية والإحصائيات===================


    //  إجمالي اليوم (بالنطاق الزمني الرقمي)
    public double getDayTotal(long startOfDayMillis, long endOfDayMillis) {
        double total = 0.0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT SUM(" + COL_PUR_TOTAL_COST + ") FROM " + TABLE_PURCHASES +
                        " WHERE " + COL_PUR_DATE + " BETWEEN ? AND ?",
                new String[]{String.valueOf(startOfDayMillis), String.valueOf(endOfDayMillis)});
        if (c.moveToFirst()) total = c.getDouble(0);
        c.close();
        db.close();
        return total;
    }
    // إجمالي شهر
    public double getMonthTotal(long startMonth, long endMonth) {
        double total = 0.0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT SUM(" + COL_PUR_TOTAL_COST + ") FROM " + TABLE_PURCHASES +
                        " WHERE " + COL_PUR_DATE + " BETWEEN ? AND ?",
                new String[]{String.valueOf(startMonth), String.valueOf(endMonth)});
        if (c.moveToFirst()) total = c.getDouble(0);
        c.close();
        db.close();
        return total;
    }

    // إجمالي سنة (صيغة yyyy)
    public double getYearTotal(long startYear, long endYear) {
        double total = 0.0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT SUM(" + COL_PUR_TOTAL_COST + ") FROM " + TABLE_PURCHASES +
                        " WHERE " + COL_PUR_DATE + " BETWEEN ? AND ?",
                new String[]{String.valueOf(startYear), String.valueOf(endYear)});
        if (c.moveToFirst()) total = c.getDouble(0);
        c.close();
        db.close();
        return total;
    }

  
    // تصنيفات يوم محدد (تستخدم TRIM لمنع التكرار بسبب المسافات)
    public List<Category> getDayCategories(long startOfDayMillis, long endOfDayMillis) {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT TRIM(" + COL_PUR_CATEGORY + "), SUM(" + COL_PUR_TOTAL_COST + ") " +
                        "FROM " + TABLE_PURCHASES +
                        " WHERE " + COL_PUR_DATE + " BETWEEN ? AND ? " +
                        "GROUP BY TRIM(" + COL_PUR_CATEGORY + ")",
                new String[]{String.valueOf(startOfDayMillis), String.valueOf(endOfDayMillis)});
        if (c.moveToFirst()) {
            do {
                list.add(new Category(c.getString(0), c.getDouble(1)));
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return list;
    }
    // تصنيفات شهر
    public List<Category> getMonthCategories(long startMonth, long endMonth) {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT TRIM(" + COL_PUR_CATEGORY + "), SUM(" + COL_PUR_TOTAL_COST + ") " +
                        "FROM " + TABLE_PURCHASES +
                        " WHERE " + COL_PUR_DATE + " BETWEEN ? AND ? " +
                        "GROUP BY TRIM(" + COL_PUR_CATEGORY + ")",
                new String[]{String.valueOf(startMonth), String.valueOf(endMonth)});
        if (c.moveToFirst()) {
            do {
                list.add(new Category(c.getString(0), c.getDouble(1)));
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return list;
    }

    // تصنيفات سنة
    public List<Category> getYearCategories(long startYear, long endYear) {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT TRIM(" + COL_PUR_CATEGORY + "), SUM(" + COL_PUR_TOTAL_COST + ") " +
                        "FROM " + TABLE_PURCHASES +
                        " WHERE " + COL_PUR_DATE + " BETWEEN ? AND ? " +
                        "GROUP BY TRIM(" + COL_PUR_CATEGORY + ")",
                new String[]{String.valueOf(startYear), String.valueOf(endYear)});
        if (c.moveToFirst()) {
            do {
                list.add(new Category(c.getString(0), c.getDouble(1)));
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return list;
    }
    /*
      جلب المشتريات التي تقع في يوم محدد (بصيغة "yyyy-MM-dd").
      يتم تحويل timestamp المخزن إلى نص باستخدام strftime.
      @param dateStr التاريخ بصيغة "yyyy-MM-dd"
      @return قائمة المشتريات في ذلك اليوم
     */
    public List<Purchase> getPurchasesByDate(String dateStr) {
        List<Purchase> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT * FROM " + TABLE_PURCHASES +
                        " WHERE strftime('%Y-%m-%d', datetime(" + COL_PUR_DATE + "/1000, 'unixepoch')) = ?" +
                        " ORDER BY " + COL_PUR_DATE + " DESC",
                new String[]{dateStr});
        if (c.moveToFirst()) {
            do {
                long id = c.getLong(c.getColumnIndexOrThrow(COL_PUR_ID));
                String itemName = c.getString(c.getColumnIndexOrThrow(COL_PUR_ITEM_NAME));
                String category = c.getString(c.getColumnIndexOrThrow(COL_PUR_CATEGORY));
                double price = c.getDouble(c.getColumnIndexOrThrow(COL_PUR_PRICE));
                int quantity = c.getInt(c.getColumnIndexOrThrow(COL_PUR_QUANTITY));
                double totalCost = c.getDouble(c.getColumnIndexOrThrow(COL_PUR_TOTAL_COST));
                long date = c.getLong(c.getColumnIndexOrThrow(COL_PUR_DATE));
                int categoryId = c.getInt(c.getColumnIndexOrThrow(COL_PUR_CATEGORY_ID));
                list.add(new Purchase(id, itemName, category, price, quantity, totalCost, date, categoryId));
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return list;
    }

    // دالة للحصول على category_id من اسم الفئة
    public int getCategoryId(String categoryName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_CATEGORIES, new String[]{COL_CAT_ID},
                COL_CAT_NAME + "=?", new String[]{categoryName}, null, null, null);
        if (c.moveToFirst()) {
            int id = c.getInt(0);
            c.close();
            db.close();
            return id;
        }
        c.close();
        db.close();
        return -1;
    }

    /*
     * جلب جميع أسماء التصنيفات مرتبة تصاعدياً.
      تستخدم في ملء Spinner في عدة أماكن.
     * @return List<String> من الأسماء
     */
    public List<String> getAllCategoryNames() {
        List<String> names = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT " + COL_CAT_NAME + " FROM " + TABLE_CATEGORIES + " ORDER BY " + COL_CAT_NAME + " ASC", null);

        if (c.moveToFirst()) {
            do {
                @SuppressLint("Range") String name = c.getString(c.getColumnIndex(COL_CAT_NAME));
                if (name != null) {
                    names.add(name.trim()); // أزلنا المسافات الزائدة للاحتياط
                }
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return names;
    }

    public long addCategory(String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CAT_NAME, name.trim());
        long id = db.insert(TABLE_CATEGORIES, null, values);
        db.close();
        return id;
    }

}