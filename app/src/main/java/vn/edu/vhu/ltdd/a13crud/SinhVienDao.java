package vn.edu.vhu.ltdd.a13crud;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.List;

public class SinhVienDao {
    public static final int SX_HO_TEN = 0;
    public static final int SX_DIEM_GIAM = 1;
    public static final int SX_MA_SV = 2;

    private final DbHelper helper;

    public SinhVienDao(Context context) {
        helper = new DbHelper(context.getApplicationContext());
    }

    public long themMoi(SinhVien sv) {
        long id = helper.getWritableDatabase().insert(DbHelper.TABLE, null, toValues(sv));
        if (id != -1) sv.setId(id);
        return id;
    }

    public List<SinhVien> danhSach(String tuKhoa, int kieuSapXep) {
        SQLiteDatabase db = helper.getReadableDatabase();
        String selection = null;
        String[] args = null;
        if (!TextUtils.isEmpty(tuKhoa) && !tuKhoa.trim().isEmpty()) {
            selection = DbHelper.COL_HO_TEN + " LIKE ? OR " + DbHelper.COL_MA_SV
                    + " LIKE ? OR " + DbHelper.COL_LOP + " LIKE ? OR " + DbHelper.COL_EMAIL + " LIKE ?";
            String mau = "%" + tuKhoa.trim() + "%";
            args = new String[]{mau, mau, mau, mau};
        }
        Cursor c = db.query(DbHelper.TABLE, null, selection, args, null, null, cotSapXep(kieuSapXep));
        try {
            return docTatCa(c);
        } finally {
            c.close();
        }
    }

    public boolean trungMaSv(String maSv, long idDangSua) {
        Cursor c = helper.getReadableDatabase().query(
                DbHelper.TABLE, new String[]{DbHelper.COL_ID},
                DbHelper.COL_MA_SV + " = ? AND " + DbHelper.COL_ID + " <> ?",
                new String[]{maSv, String.valueOf(idDangSua)}, null, null, null);
        try {
            return c.getCount() > 0;
        } finally {
            c.close();
        }
    }

    public int dem() {
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + DbHelper.TABLE, null);
        try {
            return c.moveToFirst() ? c.getInt(0) : 0;
        } finally {
            c.close();
        }
    }

    public double diemTrungBinh() {
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT AVG(" + DbHelper.COL_DIEM + ") FROM " + DbHelper.TABLE, null);
        try {
            return c.moveToFirst() && !c.isNull(0) ? c.getDouble(0) : 0;
        } finally {
            c.close();
        }
    }

    public int capNhat(SinhVien sv) {
        return helper.getWritableDatabase().update(DbHelper.TABLE, toValues(sv),
                DbHelper.COL_ID + " = ?", new String[]{String.valueOf(sv.getId())});
    }

    public int xoa(long id) {
        return helper.getWritableDatabase().delete(DbHelper.TABLE,
                DbHelper.COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public int xoaNhieu(List<Long> ids) {
        SQLiteDatabase db = helper.getWritableDatabase();
        int total = 0;
        db.beginTransaction();
        try {
            for (Long id : ids) {
                total += db.delete(DbHelper.TABLE, DbHelper.COL_ID + " = ?",
                        new String[]{String.valueOf(id)});
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return total;
    }

    public void dong() {
        helper.close();
    }

    private ContentValues toValues(SinhVien sv) {
        ContentValues values = new ContentValues();
        values.put(DbHelper.COL_MA_SV, sv.getMaSv());
        values.put(DbHelper.COL_HO_TEN, sv.getHoTen());
        values.put(DbHelper.COL_LOP, sv.getLop());
        values.put(DbHelper.COL_DIEM, sv.getDiem());
        if (sv.getEmail() == null || sv.getEmail().isEmpty()) {
            values.putNull(DbHelper.COL_EMAIL);
        } else {
            values.put(DbHelper.COL_EMAIL, sv.getEmail());
        }
        return values;
    }

    private String cotSapXep(int kieu) {
        switch (kieu) {
            case SX_DIEM_GIAM: return DbHelper.COL_DIEM + " DESC";
            case SX_MA_SV: return DbHelper.COL_MA_SV + " ASC";
            case SX_HO_TEN:
            default: return DbHelper.COL_HO_TEN + " COLLATE NOCASE ASC";
        }
    }

    private List<SinhVien> docTatCa(Cursor c) {
        List<SinhVien> result = new ArrayList<>();
        int id = c.getColumnIndexOrThrow(DbHelper.COL_ID);
        int ma = c.getColumnIndexOrThrow(DbHelper.COL_MA_SV);
        int ten = c.getColumnIndexOrThrow(DbHelper.COL_HO_TEN);
        int lop = c.getColumnIndexOrThrow(DbHelper.COL_LOP);
        int diem = c.getColumnIndexOrThrow(DbHelper.COL_DIEM);
        int email = c.getColumnIndexOrThrow(DbHelper.COL_EMAIL);
        while (c.moveToNext()) {
            result.add(new SinhVien(c.getLong(id), c.getString(ma), c.getString(ten),
                    c.getString(lop), c.getDouble(diem), c.isNull(email) ? null : c.getString(email)));
        }
        return result;
    }
}
