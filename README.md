# Luma Studio — ứng dụng Android tiếng Việt

Luma Studio là ứng dụng tiện ích cá nhân với giao diện kính mờ (Liquid Glass), viết bằng Kotlin và Jetpack Compose.

## Chức năng đang có
- **Ghi chú:** tạo, sửa, xóa ghi chú; dữ liệu lưu trên điện thoại và vẫn còn sau khi đóng ứng dụng.
- **Danh sách công việc:** thêm việc, đánh dấu hoàn thành, xóa việc; dữ liệu được lưu cục bộ.
- **Bảng màu:** tạo bảng màu ngẫu nhiên và chạm mã HEX để sao chép.
- **Tạo hình nền:** tạo ảnh nền chuyển sắc độ phân giải 1080 × 2400 và lưu vào thư viện ảnh trong Pictures/LumaStudio.
- Giao diện và hướng dẫn hoàn toàn bằng tiếng Việt, không cần đăng nhập hay kết nối mạng để dùng các chức năng trên.

## Build APK
Mỗi lần đẩy code lên nhánh `main`, GitHub Actions sẽ chạy `gradle assembleDebug` và tải APK lên mục Artifacts của lần chạy.

Mở tab **Actions** → chọn lần chạy mới nhất → tải artifact **LumaStudio-debug-apk** → giải nén để lấy `app-debug.apk`.

## Kỹ thuật
- Kotlin, Jetpack Compose, Material 3
- Android 10 trở lên (API 29+)
- Dữ liệu ghi chú và công việc lưu bằng SharedPreferences trên thiết bị
- Hình nền lưu bằng MediaStore
