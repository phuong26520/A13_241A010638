package vn.edu.vhu.ltdd.a13crud;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements SinhVienAdapter.OnSuKien {
    // TODO: thay 2201234567 bằng MSSV của bạn
    private SinhVienDao dao;
    private final List<SinhVien> danhSach = new ArrayList<>();
    private SinhVienAdapter adapter;
    private RecyclerView rv;
    private TextView tvTrong, tvThongKe;
    private String tuKhoa = "";
    private int kieuSapXep = SinhVienDao.SX_HO_TEN;

    private final ActivityResultLauncher<Intent> moForm = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    napLai();
                    Snackbar.make(rv, R.string.da_luu, Snackbar.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        setSupportActionBar((Toolbar) findViewById(R.id.toolbar));

        dao = new SinhVienDao(this);
        rv = findViewById(R.id.rvSinhVien);
        tvTrong = findViewById(R.id.tvTrong);
        tvThongKe = findViewById(R.id.tvThongKe);
        adapter = new SinhVienAdapter(danhSach, this);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);
        ((FloatingActionButton) findViewById(R.id.fabThem))
                .setOnClickListener(v -> moForm.launch(FormActivity.intentThemMoi(this)));
        napLai();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        MenuItem item = menu.findItem(R.id.action_tim);
        SearchView search = (SearchView) item.getActionView();
        if (search != null) {
            search.setQueryHint(getString(R.string.search_hint));
            search.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override public boolean onQueryTextSubmit(String query) { return false; }
                @Override public boolean onQueryTextChange(String text) {
                    tuKhoa = text;
                    napLai();
                    return true;
                }
            });
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_sx_ten) kieuSapXep = SinhVienDao.SX_HO_TEN;
        else if (id == R.id.action_sx_diem) kieuSapXep = SinhVienDao.SX_DIEM_GIAM;
        else if (id == R.id.action_sx_ma) kieuSapXep = SinhVienDao.SX_MA_SV;
        else if (id == R.id.action_xoa_het) { hoiXoaHet(); return true; }
        else return super.onOptionsItemSelected(item);
        napLai();
        return true;
    }

    @Override public void onBam(SinhVien sv) {
        moForm.launch(FormActivity.intentSua(this, sv));
    }

    @Override public void onBamGiu(SinhVien sv) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.hoi_xoa)
                .setMessage(getString(R.string.hoi_xoa_noi_dung, sv.getHoTen()))
                .setNegativeButton(R.string.huy, null)
                .setPositiveButton(R.string.xoa, (dialog, which) -> xoaCoHoanTac(sv))
                .show();
    }

    private void xoaCoHoanTac(SinhVien sv) {
        dao.xoa(sv.getId());
        napLai();
        Snackbar.make(rv, getString(R.string.da_xoa, sv.getHoTen()), Snackbar.LENGTH_LONG)
                .setAction(R.string.hoan_tac, view -> {
                    dao.themMoi(new SinhVien(sv.getMaSv(), sv.getHoTen(), sv.getLop(), sv.getDiem(), sv.getEmail()));
                    napLai();
                }).show();
    }

    private void hoiXoaHet() {
        if (danhSach.isEmpty()) return;
        new AlertDialog.Builder(this)
                .setTitle(R.string.hoi_xoa_het)
                .setMessage("Dữ liệu đã xóa không thể hoàn tác.")
                .setNegativeButton(R.string.huy, null)
                .setPositiveButton(R.string.xoa, (dialog, which) -> {
                    List<Long> ids = new ArrayList<>();
                    for (SinhVien sv : danhSach) ids.add(sv.getId());
                    int count = dao.xoaNhieu(ids);
                    napLai();
                    Snackbar.make(rv, getString(R.string.da_xoa_n, count), Snackbar.LENGTH_SHORT).show();
                }).show();
    }

    private void napLai() {
        List<SinhVien> list = dao.danhSach(tuKhoa, kieuSapXep);
        danhSach.clear();
        danhSach.addAll(list);
        adapter.notifyDataSetChanged();
        boolean empty = danhSach.isEmpty();
        rv.setVisibility(empty ? View.GONE : View.VISIBLE);
        tvTrong.setVisibility(empty ? View.VISIBLE : View.GONE);
        tvTrong.setText(tuKhoa.isEmpty() ? R.string.chua_co_du_lieu : R.string.khong_tim_thay);
        tvThongKe.setText(String.format(Locale.US, getString(R.string.thong_ke),
                dao.dem(), dao.diemTrungBinh()));
    }

    @Override
    protected void onDestroy() {
        dao.dong();
        super.onDestroy();
    }
}
