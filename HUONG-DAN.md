# TV Việt – App xem truyền hình (Android)

## Tính năng
- Danh sách kênh chia theo nhóm (VTV, HTV, VTC, Đài tỉnh… theo danh sách bạn nạp), có logo
- Tìm kênh không cần gõ dấu (gõ "vtv1", "htv7"…)
- ★ Yêu thích: bấm ngôi sao (hoặc giữ lâu) để lưu kênh hay xem
- Xem toàn màn hình ngang, nút Kênh trước / Kênh sau, giữ màn hình luôn sáng
- Phát được link HLS (.m3u8), DASH, HTTP; hỗ trợ User-Agent/Referer trong file M3U
- Nạp danh sách M3U bằng link hoặc file trong máy, có nút cập nhật lại
- Nút "Miễn phí": mở nhanh VTVgo, FPT Play, TV360, MyTV, VieON, THVLi
- Chạy được trên điện thoại và Android TV box (Android 8 trở lên)

## Cách tạo file APK (miễn phí, khoảng 5 phút, không cần cài gì)
1. Đăng ký/đăng nhập tài khoản tại github.com
2. Bấm dấu "+" → "New repository", đặt tên `TVViet` → "Create repository"
3. Bấm "uploading an existing file", giải nén file zip rồi kéo TẤT CẢ file và thư mục bên trong
   thư mục TVViet vào (kể cả thư mục `.github`) → bấm "Commit changes"
   (Nếu máy ẩn thư mục `.github`: vào tab Actions → "set up a workflow yourself",
   dán nội dung file `.github/workflows/build.yml` rồi Commit.)
4. Vào tab "Actions" → chờ dòng "Build APK" hiện dấu ✅ (khoảng 3–5 phút)
5. Bấm vào lần build đó → kéo xuống mục "Artifacts" → tải "TV-Viet-APK" → giải nén ra `app-debug.apk`
6. Chép sang điện thoại, mở file và cho phép "Cài ứng dụng không rõ nguồn gốc"

Hoặc: mở thư mục này bằng Android Studio → Build → Build APK(s).

## Dùng app
- Bấm "+ Danh sách" → dán link M3U (từ nhà mạng / dịch vụ IPTV bạn đăng ký) hoặc chọn file .m3u
- Bấm vào kênh để xem; bấm ☆ để thêm Yêu thích
