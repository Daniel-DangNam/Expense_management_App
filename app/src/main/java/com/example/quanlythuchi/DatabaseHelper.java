package com.example.quanlythuchi;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "QuanLyChiTieu.db";
    public static final int DATABASE_VERSION = 4; // Tăng version lên 4

    // Bảng User
    public static final String TABLE_USER = "users";
    public static final String COL_USER_USERNAME = "USERNAME";
    public static final String COL_USER_PASSWORD = "PASSWORD";
    public static final String COL_USER_FULLNAME = "FULLNAME";
    public static final String COL_USER_PHONE = "PHONE";
    public static final String COL_USER_EMAIL = "EMAIL";

    // Bảng Thu
    public static final String TABLE_THU = "khoanthu";
    public static final String COL_THU_ID = "ID";
    public static final String COL_THU_TEN = "TEN";
    public static final String COL_THU_TIEN = "TIEN";
    public static final String COL_THU_NGAY = "NGAY";
    public static final String COL_THU_USER = "USER_NAME";
    public static final String COL_THU_CATEGORY = "CATEGORY"; // Cột mới

    // Bảng Chi
    public static final String TABLE_CHI = "khoanchi";
    public static final String COL_CHI_ID = "ID";
    public static final String COL_CHI_TEN = "TEN";
    public static final String COL_CHI_TIEN = "TIEN";
    public static final String COL_CHI_NGAY = "NGAY";
    public static final String COL_CHI_USER = "USER_NAME";
    public static final String COL_CHI_CATEGORY = "CATEGORY"; // Cột mới

    // Bảng Lịch Sử
    public static final String TABLE_LICH_SU = "lichsu";
    public static final String COL_LS_THANG = "THANG";
    public static final String COL_LS_TONG_THU = "TONG_THU";
    public static final String COL_LS_TONG_CHI = "TONG_CHI";
    public static final String COL_LS_USER = "USER_NAME"; // <--- Cột lưu chủ sở hữu

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USER + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, USERNAME TEXT, PASSWORD TEXT, FULLNAME TEXT, PHONE TEXT, EMAIL TEXT)");
        db.execSQL("CREATE TABLE " + TABLE_THU + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, TEN TEXT, TIEN TEXT, NGAY TEXT, USER_NAME TEXT, CATEGORY TEXT)");
        db.execSQL("CREATE TABLE " + TABLE_CHI + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, TEN TEXT, TIEN TEXT, NGAY TEXT, USER_NAME TEXT, CATEGORY TEXT)");
        db.execSQL("CREATE TABLE " + TABLE_LICH_SU + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, THANG TEXT, TONG_THU TEXT, TONG_CHI TEXT, USER_NAME TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 4) {
            // Thêm cột CATEGORY vào bảng hiện có mà không xóa dữ liệu
            try {
                db.execSQL("ALTER TABLE " + TABLE_THU + " ADD COLUMN " + COL_THU_CATEGORY + " TEXT DEFAULT 'Khác'");
                db.execSQL("ALTER TABLE " + TABLE_CHI + " ADD COLUMN " + COL_CHI_CATEGORY + " TEXT DEFAULT 'Khác'");
            } catch (Exception e) {
                // Nếu bảng chưa có thì onCreate sẽ tạo, hoặc xử lý lỗi nếu cần
            }
        } else {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_THU);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_CHI);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_LICH_SU);
            onCreate(db);
        }
    }

    // --- USER (Giữ nguyên) ---
    public boolean insertUser(String user, String pass, String name, String phone, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_USERNAME, user);
        cv.put(COL_USER_PASSWORD, pass);
        cv.put(COL_USER_FULLNAME, name);
        cv.put(COL_USER_PHONE, phone);
        cv.put(COL_USER_EMAIL, email);
        return db.insert(TABLE_USER, null, cv) != -1;
    }
    public boolean checkLogin(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USER + " WHERE " + COL_USER_USERNAME + "=? AND " + COL_USER_PASSWORD + "=?", new String[]{username, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }
    public boolean checkUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USER + " WHERE " + COL_USER_USERNAME + "=?", new String[]{username});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }
    public boolean checkEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USER + " WHERE " + COL_USER_EMAIL + "=?", new String[]{email});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }
    public boolean updatePassword(String email, String newPass) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_PASSWORD, newPass);
        return db.update(TABLE_USER, cv, COL_USER_EMAIL + "=?", new String[]{email}) != -1;
    }

    // --- KHOẢN THU (CÓ USERNAME) ---
    public boolean addKhoanThu(String ten, String tien, String ngay, String username, String category) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_THU_TEN, ten);
        cv.put(COL_THU_TIEN, tien);
        cv.put(COL_THU_NGAY, ngay);
        cv.put(COL_THU_USER, username);
        cv.put(COL_THU_CATEGORY, category);
        return db.insert(TABLE_THU, null, cv) != -1;
    }

    public ArrayList<KhoanThu> getAllKhoanThu(String username) {
        ArrayList<KhoanThu> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // Sắp xếp theo Danh mục và Ngày mới nhất
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_THU + " WHERE " + COL_THU_USER + "=? ORDER BY " + COL_THU_CATEGORY + " ASC, " + COL_THU_NGAY + " DESC", new String[]{username});
        if (cursor.moveToFirst()) {
            do {
                list.add(new KhoanThu(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getString(3), cursor.getString(5)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // --- KHOẢN CHI (CÓ USERNAME) ---
    public boolean addKhoanChi(String ten, String tien, String ngay, String username, String category) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_CHI_TEN, ten);
        cv.put(COL_CHI_TIEN, tien);
        cv.put(COL_CHI_NGAY, ngay);
        cv.put(COL_CHI_USER, username);
        cv.put(COL_CHI_CATEGORY, category);
        return db.insert(TABLE_CHI, null, cv) != -1;
    }

    public ArrayList<KhoanChi> getAllKhoanChi(String username) {
        ArrayList<KhoanChi> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // Sắp xếp theo Danh mục và Ngày mới nhất
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CHI + " WHERE " + COL_CHI_USER + "=? ORDER BY " + COL_CHI_CATEGORY + " ASC, " + COL_CHI_NGAY + " DESC", new String[]{username});
        if (cursor.moveToFirst()) {
            do {
                list.add(new KhoanChi(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getString(3), cursor.getString(5)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // Xóa/Sửa (Giữ nguyên vì xóa theo ID là duy nhất rồi)
    public boolean deleteKhoanThu(int id) { return getWritableDatabase().delete(TABLE_THU, "ID=?", new String[]{String.valueOf(id)}) > 0; }
    public boolean deleteKhoanChi(int id) { return getWritableDatabase().delete(TABLE_CHI, "ID=?", new String[]{String.valueOf(id)}) > 0; }

    // --- CHỐT SỔ & THỐNG KÊ (CÓ USERNAME) ---
    public void chotSoThang(String thang, String nam, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        long tongThu = getTongThuTuChiTiet(thang, nam, username);
        long tongChi = getTongChiTuChiTiet(thang, nam, username);

        String timeKey = thang + "/" + nam;
        // Kiểm tra lịch sử của đúng User này
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_LICH_SU + " WHERE " + COL_LS_THANG + "=? AND " + COL_LS_USER + "=?", new String[]{timeKey, username});

        ContentValues cv = new ContentValues();
        if (c.getCount() > 0) {
            c.moveToFirst();
            long cuThu = 0; long cuChi = 0;
            try { cuThu = Long.parseLong(c.getString(2)); cuChi = Long.parseLong(c.getString(3)); } catch (Exception e) {}
            cv.put(COL_LS_TONG_THU, String.valueOf(cuThu + tongThu));
            cv.put(COL_LS_TONG_CHI, String.valueOf(cuChi + tongChi));
            db.update(TABLE_LICH_SU, cv, COL_LS_THANG + "=? AND " + COL_LS_USER + "=?", new String[]{timeKey, username});
        } else {
            cv.put(COL_LS_THANG, timeKey);
            cv.put(COL_LS_TONG_THU, String.valueOf(tongThu));
            cv.put(COL_LS_TONG_CHI, String.valueOf(tongChi));
            cv.put(COL_LS_USER, username); // Lưu User
            db.insert(TABLE_LICH_SU, null, cv);
        }
        c.close();
        deleteChiTietTheoThang(TABLE_THU, thang, nam, username);
        deleteChiTietTheoThang(TABLE_CHI, thang, nam, username);
    }

    // Tính tổng Thu (Chi tiết + Lịch sử) của User
    public long getTongThu(String month, String year, String username) {
        long tuChiTiet = getTongThuTuChiTiet(month, year, username);
        long tuLichSu = getTongTuBangLichSu(TABLE_LICH_SU, COL_LS_TONG_THU, month, year, username);
        return tuChiTiet + tuLichSu;
    }

    // Tính tổng Chi (Chi tiết + Lịch sử) của User
    public long getTongChi(String month, String year, String username) {
        long tuChiTiet = getTongChiTuChiTiet(month, year, username);
        long tuLichSu = getTongTuBangLichSu(TABLE_LICH_SU, COL_LS_TONG_CHI, month, year, username);
        return tuChiTiet + tuLichSu;
    }

    // Hàm phụ: Tính tổng từ chi tiết (có lọc User)
    private long getTongThuTuChiTiet(String month, String year, String username) {
        long total = 0; SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_THU + " WHERE " + COL_THU_USER + "=?", new String[]{username});
        if (cursor.moveToFirst()) {
            do {
                if (checkDateMatch(cursor.getString(3), month, year)) {
                    try { total += Long.parseLong(cursor.getString(2)); } catch (Exception e) {}
                }
            } while (cursor.moveToNext());
        }
        cursor.close(); return total;
    }

    private long getTongChiTuChiTiet(String month, String year, String username) {
        long total = 0; SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CHI + " WHERE " + COL_CHI_USER + "=?", new String[]{username});
        if (cursor.moveToFirst()) {
            do {
                if (checkDateMatch(cursor.getString(3), month, year)) {
                    try { total += Long.parseLong(cursor.getString(2)); } catch (Exception e) {}
                }
            } while (cursor.moveToNext());
        }
        cursor.close(); return total;
    }

    // Hàm phụ: Lấy từ lịch sử (có lọc User)
    private long getTongTuBangLichSu(String tableName, String colName, String month, String year, String username) {
        long total = 0; SQLiteDatabase db = this.getReadableDatabase();
        String timeKey = month + "/" + year;
        if (!month.isEmpty()) {
            Cursor c = db.rawQuery("SELECT " + colName + " FROM " + tableName + " WHERE " + COL_LS_THANG + "=? AND " + COL_LS_USER + "=?", new String[]{timeKey, username});
            if (c.moveToFirst()) { try { total = Long.parseLong(c.getString(0)); } catch (Exception e) {} }
            c.close();
        } else {
            Cursor c = db.rawQuery("SELECT " + COL_LS_THANG + ", " + colName + " FROM " + tableName + " WHERE " + COL_LS_USER + "=?", new String[]{username});
            if (c.moveToFirst()) {
                do {
                    String t = c.getString(0);
                    if (t.endsWith("/" + year)) { try { total += Long.parseLong(c.getString(1)); } catch (Exception e) {} }
                } while (c.moveToNext());
            }
            c.close();
        }
        return total;
    }

    private void deleteChiTietTheoThang(String tableName, String thang, String nam, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT ID, NGAY FROM " + tableName + " WHERE USER_NAME=?", new String[]{username});
        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(0); String ngay = cursor.getString(1);
                if (checkDateMatch(ngay, thang, nam)) { db.delete(tableName, "ID=?", new String[]{id}); }
            } while (cursor.moveToNext());
        }
        cursor.close();
    }

    // Giữ nguyên hàm checkDateMatch
    private boolean checkDateMatch(String dateStr, String month, String year) {
        try {
            String[] parts; if(dateStr.contains("-")) parts = dateStr.split("-"); else parts = dateStr.split("/");
            String m = "", y = "";
            if (parts.length >= 3) {
                if (parts[0].length() == 4) { y = parts[0]; m = parts[1]; } else { y = parts[2]; m = parts[1]; }
            }
            boolean matchYear = y.equals(year);
            boolean matchMonth = month.isEmpty() || Integer.parseInt(m) == Integer.parseInt(month);
            return matchYear && matchMonth;
        } catch (Exception e) { return false; }
    }
    // --- THÊM 2 HÀM NÀY VÀO CUỐI DatabaseHelper.java ---

    // 1. Hàm cập nhật Khoản Thu
    public boolean updateKhoanThu(int id, String ten, String tien, String ngay, String category) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_THU_TEN, ten);
        cv.put(COL_THU_TIEN, tien);
        cv.put(COL_THU_NGAY, ngay);
        cv.put(COL_THU_CATEGORY, category);
        return db.update(TABLE_THU, cv, "ID=?", new String[]{String.valueOf(id)}) > 0;
    }

    // 2. Hàm cập nhật Khoản Chi
    public boolean updateKhoanChi(int id, String ten, String tien, String ngay, String category) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_CHI_TEN, ten);
        cv.put(COL_CHI_TIEN, tien);
        cv.put(COL_CHI_NGAY, ngay);
        cv.put(COL_CHI_CATEGORY, category);
        return db.update(TABLE_CHI, cv, "ID=?", new String[]{String.valueOf(id)}) > 0;
    }

    // --- HÀM LẤY CHI TIÊU 12 THÁNG TRONG NĂM ---
    public long[] getMonthlyExpenseByYear(String year, String username) {
        long[] monthlyData = new long[12];
        for (int i = 1; i <= 12; i++) {
            // Tái sử dụng hàm getTongChi đã có (tính cả chi tiết và lịch sử)
            monthlyData[i - 1] = getTongChi(String.valueOf(i), year, username);
        }
        return monthlyData;
    }
}