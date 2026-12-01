# Lab A13 - SQLite (2): CRUD hoàn chỉnh

## 1. Tên bài

A13 - Quản lý sinh viên với SQLite, CRUD, tìm kiếm và sắp xếp.

## 2. Thông tin sinh viên

Nguyễn Hoài Phương - MSSV 241A010638 - Lớp LTTTBDD - Môn INT4211.

## 3. Mô tả ngắn gọn

Ứng dụng quản lý sinh viên được phát triển tiếp từ A12. App có đủ thêm, đọc, sửa, xóa, tìm kiếm theo nhiều trường và ba kiểu sắp xếp. CSDL được nâng từ version 1 lên version 2 bằng `ALTER TABLE` để thêm cột email mà không xóa dữ liệu cũ.

## 4. Cấu trúc chính

- `DbHelper.java`: tạo CSDL version 2, thêm cột email và xử lý `onUpgrade`.
- `SinhVien.java`: model sinh viên, truyền được qua Intent bằng Serializable.
- `SinhVienDao.java`: chứa toàn bộ SQL, CRUD, tìm kiếm, sắp xếp và transaction.
- `MainActivity.java`: danh sách, SearchView, menu sắp xếp, xóa và mở form.
- `FormActivity.java`: một form dùng chung cho thêm mới và sửa.
- `SinhVienAdapter.java`: hiển thị danh sách và nhận sự kiện bấm/bấm giữ.
- `activity_main.xml`, `activity_form.xml`, `item_sinh_vien.xml`: giao diện chính, form và một dòng sinh viên.

## 5. Các chức năng đã làm

- Tạo bảng `sinh_vien` với id tự tăng, mã sinh viên UNIQUE, họ tên NOT NULL, điểm và email.
- Đủ bốn tác vụ CRUD trong DAO.
- Sửa bản ghi theo id, không sửa nhầm dòng khác.
- Xóa một dòng bằng bấm giữ và có Hoàn tác bằng Snackbar.
- Xóa toàn bộ danh sách trong một transaction.
- Tìm kiếm theo họ tên, mã sinh viên, lớp hoặc email bằng `LIKE` với tham số.
- Ba kiểu sắp xếp: họ tên A-Z, điểm cao đến thấp và mã sinh viên.
- Kiểm tra dữ liệu ở form Java và vẫn giữ ràng buộc trong SQLite.
- Dùng chung một `FormActivity` cho thêm và sửa.
- Cập nhật bảng từ version 1 lên version 2 bằng `ALTER TABLE ADD COLUMN email`, giữ nguyên dòng dữ liệu cũ.

## 6. Bài nâng cao đã làm

### NC1 - Xóa có Hoàn tác

Khi bấm giữ một sinh viên, app hỏi xác nhận rồi xóa bản ghi trong SQLite. Sau đó Snackbar hiển thị nút Hoàn tác. Nếu người dùng chọn Hoàn tác, app chèn lại một sinh viên mới với đầy đủ mã, họ tên, lớp, điểm và email. Cách này giúp người dùng khôi phục nhanh khi xóa nhầm.

### NC2 - Xóa nhiều dòng bằng transaction

Chức năng Xóa toàn bộ thu thập id của các dòng đang có rồi gọi `xoaNhieu()` trong DAO. DAO dùng `beginTransaction()`, thực hiện các lệnh delete, gọi `setTransactionSuccessful()` và luôn kết thúc bằng `endTransaction()` trong `finally`. Vì vậy các lệnh xóa được xử lý như một thao tác duy nhất.

## 7. Cách chạy và kiểm thử

Mở project A13_241A010638 bằng Android Studio, chạy app trên thiết bị/AVD. Kiểm tra 10 tình huống trong `baocao_A13.txt`. Mở Database Inspector tại View → Tool Windows → App Inspection → Database Inspector để xem bảng `sinh_vien`.

Đã kiểm tra build bằng Gradle với JDK đi kèm Android Studio:

`assembleDebug` - BUILD SUCCESSFUL.
