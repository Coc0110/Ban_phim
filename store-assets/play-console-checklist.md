# Checklist đưa Doodle Keyboard lên Google Play (CH Play)

Tài liệu này gom toàn bộ các bước cần thực hiện sau khi Google hoàn tất xác minh danh tính và số điện thoại trên Google Play Console.

---

## 1. Tạo Upload Keystore & build file `.aab` ký phát hành

> **Quan trọng:** Tuyệt đối **không** commit file `.jks` hoặc `keystore.properties` lên GitHub (cả hai đã được thêm vào `.gitignore`). Hãy sao lưu file `.jks` và mật khẩu ở nơi an toàn (Google Drive cá nhân / trình quản lý mật khẩu); nếu mất khóa upload này sẽ phức tạp khi cập nhật ứng dụng.

1. Chạy lệnh tạo keystore tại thư mục gốc `D:\Github\Ban_phim` (thay mật khẩu mạnh của bạn):

```powershell
keytool -genkeypair -v -keystore upload-keystore.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
```

2. Tạo file `D:\Github\Ban_phim\keystore.properties`:

```properties
storeFile=upload-keystore.jks
storePassword=MAT_KHAU_STORE_CUA_BAN
keyAlias=upload
keyPassword=MAT_KHAU_KEY_CUA_BAN
```

3. Build Android App Bundle đã ký + tối ưu R8:

```powershell
.\gradlew.bat bundleRelease
```

4. File dùng để tải lên Play Console nằm tại:
   `app\build\outputs\bundle\release\app-release.aab`

---

## 2. Xuất bản Chính sách quyền riêng tư (GitHub Pages)

1. Mở [docs/privacy-policy.html](file:///d:/Github/Ban_phim/docs/privacy-policy.html) và thay thế cả 2 chỗ `[YOUR_SUPPORT_EMAIL]` bằng email hỗ trợ công khai của bạn (nên dùng chung email hiển thị trên trang CH Play).
2. Commit & push nhánh lên GitHub `Coc0110/Ban_phim`.
3. Trên GitHub → **Settings → Pages**:
   - **Source:** `Deploy from a branch`
   - **Branch:** nhánh chứa code (hoặc `main` sau khi merge) → thư mục **`/docs`** → **Save**.
4. Kiểm tra đường dẫn công khai hoạt động:
   `https://coc0110.github.io/Ban_phim/privacy-policy.html`

---

## 3. Chuẩn bị ảnh chụp màn hình điện thoại (Screenshots)

Bộ ảnh tối thiểu nên có **4–6 ảnh** chụp từ máy thật hoặc Android Emulator (tỷ lệ dọc 9:16 hoặc 9:19.5, độ phân giải cạnh ngắn ≥ 1080px càng tốt):
1. **Màn hình chính (`MainActivity`)**: nút bật bàn phím ở trạng thái **ON**, nút **Cài đặt** và **Hướng dẫn** trên nền giấy ô lưới.
2. **Màn hình Hướng dẫn (`GuideActivity`)**: hiển thị đủ 3 bước hướng dẫn trực quan.
3. **Màn hình Cài đặt (`SettingsActivity`)**: hiển thị chọn kiểu nét bút, xem trước nhãn dán và **Bàn phím thử**.
4. **Bàn phím vẽ đang hoạt động**: đang vẽ sticker nhiều màu (ví dụ trái tim / chữ viết tay dễ thương) ngay trong một ứng dụng nhắn tin (Messenger / Zalo / Telegram) hoặc trên màn hình thử.
5. *(Khuyên dùng)* **Chế độ Tối (Dark mode)**: chụp 1 ảnh giao diện tối để thể hiện hỗ trợ Day/Night.

Các tài sản đồ họa đã tạo sẵn trong `store-assets/`:
- **App icon (512×512 PNG):** `store-assets/icon-512.png`
- **Feature graphic (1024×500 PNG):** `store-assets/feature-graphic-1024x500.png`

---

## 4. Khai báo trên Google Play Console (App Content & Store Listing)

1. **Create app (Tạo ứng dụng)**:
   - App name: `Doodle Keyboard: Draw Stickers` (hoặc `Doodle Keyboard: Vẽ Nhãn Dán` nếu đặt ngôn ngữ chính là Tiếng Việt, khuyên đặt `en-US` làm mặc định và thêm bản dịch 11 ngôn ngữ từ [play-store-listing.md](file:///d:/Github/Ban_phim/store-assets/play-store-listing.md)).
   - App or game: **App**
   - Free or paid: **Free**
   - Package ID từ file `.aab`: `com.cocghe.doodlekeyboard`
   - Bật **Play App Signing** (khuyên dùng mặc định của Google Play).
2. **App Content (Nội dung ứng dụng)**:
   - **Privacy Policy:** Dán URL GitHub Pages ở Mục 2.
   - **App access:** Chọn *All functionality is available without special access* (không cần đăng nhập).
   - **Ads:** Chọn **No, my app does not contain ads**.
   - **Content rating (IARC):** Trả lời **No** cho mọi mục bạo lực, nội dung người lớn, cờ bạc, tương tác người dùng trực tiếp trong app → nhận mức **Everyone / 3+**.
   - **Target audience:** Chọn nhóm **13–15, 16–17, 18+** (tránh đánh dấu mục tiêu trẻ em dưới 13 tuổi nếu không muốn phải làm quy trình xét duyệt *Designed for Families* rất khắt khe).
   - **Data safety:**
     - *Does your app collect or share any of the required user data types?* → **No**
     - Vì bản 1.0 không xin quyền `INTERNET`, không quảng cáo, không SDK phân tích và mọi cài đặt/nhãn dán chỉ xử lý cục bộ trên máy.
3. **Store Listing (Trang thông tin Cửa hàng)**:
   - Tải lên `store-assets/icon-512.png`, `store-assets/feature-graphic-1024x500.png` và bộ ảnh chụp màn hình ở Mục 3.
   - Chọn **App category:** *Tools* hoặc *Personalization* (gợi ý **Tools** hoặc **Communication / Personalization**; **Personalization** hoặc **Tools** thường có mức cạnh tranh từ khóa tốt cho bàn phím).
   - Nhập tên, mô tả ngắn, mô tả đầy đủ cho tất cả 12 ngôn ngữ từ [play-store-listing.md](file:///d:/Github/Ban_phim/store-assets/play-store-listing.md).

---

## 5. Lưu ý riêng cho tài khoản cá nhân mới & Mục tiêu 1.000+ lượt tải

- **Closed Testing (Bắt buộc với tài khoản cá nhân mới):**
  - Trước khi mở khóa nút **Apply for production**, Google Play yêu cầu chạy **Closed testing** với tối thiểu **12 tester đã opt-in liên tục trong 14 ngày** trên ít nhất 1 bản phát hành.
  - Chuẩn bị sẵn danh sách Gmail của 12–15 người quen (nên lấy dư 15 người phòng trường hợp có người thoát sớm), gửi link opt-in web để họ bấm *Become a tester* và cài app từ Play Store, giữ app trên máy đủ 14 ngày.
  - Khuyến khích vài tester mở app, thử **Hướng dẫn**, vẽ gửi sticker và cập nhật 1 bản vá nhỏ nếu có phản hồi để hồ sơ xin mở Production được duyệt nhanh.
- **Tối ưu để đạt 1.000 lượt tải sau khi lên Production:**
  - Điền đủ cả 12 bản dịch Store Listing (đặc biệt `vi`, `id`, `th`, `ms`, `fil`, `en-US`, `pt-BR`, `es-ES`, `hi-IN`).
  - Dùng ảnh chụp màn hình đầu tiên có chữ chú thích ngắn ("Vẽ sticker trực tiếp khi chat", "100% Offline · Không quảng cáo") để tăng tỷ lệ bấm cài đặt (conversion rate).
  - Quay clip ngắn 10–15 giây cảnh vẽ sticker gửi trực tiếp trong Messenger/Zalo/Telegram để đăng TikTok / Reels / Facebook Shorts kèm link CH Play khi mới mở Production.
