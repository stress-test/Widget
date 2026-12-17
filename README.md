# Snake Rush 🐍 — Android APK

Ứng dụng rắn săn mồi native Android viết bằng Kotlin và Jetpack Compose. Giao diện tiếng Việt, chạy ngoại tuyến.

## Tính năng
- 6 chế độ: Cổ điển, Thư giãn, Chạy đua 60 giây, Mê cung, Xuyên tường, Sinh tồn.
- Cài đặt: độ khó, đồ họa, chủ đề màu, kích thước bàn, điều khiển vuốt/D-pad, lưới, hiệu ứng, âm thanh và rung.
- Lưu kỷ lục, tổng mồi, số ván và cài đặt trên thiết bị.
- Android 10 trở lên (API 29+).

## Tải APK
Mỗi lần cập nhật nhánh `main`, GitHub Actions tự chạy `gradle assembleDebug` và tạo artifact `SnakeRush-debug-apk`.

Vào tab **Actions** → chọn workflow **Build Android APK** → mở lần chạy mới nhất → tải artifact **SnakeRush-debug-apk** → giải nén lấy `app-debug.apk` để cài đặt.

## Chạy local
Mở project bằng Android Studio và chạy task `:app:assembleDebug`.