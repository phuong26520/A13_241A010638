package vn.edu.vhu.ltdd.a13crud;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

public class DbHelper extends SQLiteOpenHelper {

    // TODO: thay 2201234567 bằng MSSV của bạn
    private static final String TAG = "A13_241A010638";
    public static final String DB_NAME = "quanlysv.db";
    public static final int DB_VERSION = 2;
    public static final String TABLE = "sinh_vien";
    public static final String COL_ID = "id";
    public static final String COL_MA_SV = "ma_sv";
    public static final String COL_HO_TEN = "ho_ten";
    public static final String COL_LOP = "lop";
    public static final String COL_DIEM = "diem";
    public static final String COL_EMAIL = "email";

    private static final String SQL_CREATE =
            "CREATE TABLE " + TABLE + " (" +
            COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_MA_SV + " TEXT NOT NULL UNIQUE, " +
            COL_HO_TEN + " TEXT NOT NULL, " +
            COL_LOP + " TEXT, " +
            COL_DIEM + " REAL DEFAULT 0, " +
            COL_EMAIL + " TEXT)";

    public DbHelper(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "onCreate: tạo bảng " + TABLE + " bản " + DB_VERSION);
        db.execSQL(SQL_CREATE);
        themDuLieuMau(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "onUpgrade " + oldVersion + " → " + newVersion);
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + COL_EMAIL + " TEXT");
        }
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "onDowngrade " + oldVersion + " → " + newVersion);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    private void themDuLieuMau(SQLiteDatabase db) {
        db.execSQL("INSERT INTO " + TABLE + " (" + COL_MA_SV + ", " + COL_HO_TEN
                + ", " + COL_LOP + ", " + COL_DIEM + ", " + COL_EMAIL + ") VALUES "
                + "('2410106381', 'Nguyễn Văn A', 'CNTT K24', 8.5, 'a@example.com'), "
                + "('2410106382', 'Trần Thị B', 'CNTT K24', 7.0, 'b@example.com'), "
                + "('2410106383', 'Lê Văn C', 'CNTT K25', 9.2, null)");
    }
}
