# Demo CSRF – Website chuyển tiền giả lập

Gồm 2 phần:
- `bank/`     : web ngân hàng giả (Spring Boot + Thymeleaf + Spring Security + H2) – chạy ở **http://localhost:8080**
- `attacker/` : trang HTML của kẻ tấn công – chạy ở **http://localhost:9000**

> Chỉ chạy trên máy local với tài khoản giả. Không dùng để tấn công hệ thống thật.

## Yêu cầu
- JDK 17+, Maven 3.9+ (hoặc mở `bank/` bằng IntelliJ/VS Code và chạy `BankApplication`)
- Python 3 (hoặc Node) để chạy trang attacker. Trình duyệt: Chrome hoặc Firefox.

## Tài khoản demo (tạo lại mỗi lần chạy, DB nằm trong RAM)
| Vai trò | Username | Password | Số TK | Số dư ban đầu |
|---|---|---|---|---|
| Nạn nhân | nan_nhan | 123456 | 1001001001 | 10.000.000 |
| Kẻ tấn công | hacker | hacker123 | 9999999999 | 0 |

## Cách chạy

### Cách 1 — Docker (khuyên dùng khi mang sang máy khác)
Máy chạy chỉ cần cài **Docker Desktop**, không cần Java, Maven hay Python.

```bash
cd csrf-demo
docker compose up --build
```

Lần đầu build hơi lâu (Maven tải thư viện), các lần sau nhanh hơn nhiều vì Docker cache lại.
Mở **http://localhost:8080** (ngân hàng) và **http://localhost:9000** (trang attacker) như bình thường.

**Đổi công tắc CSRF khi dùng Docker:** sửa dòng `DEMO_CSRF_ENABLED` trong `docker-compose.yml`
(`false` hoặc `true`), rồi chạy lại:
```bash
docker compose up -d --force-recreate bank
```
Không cần build lại toàn bộ, chỉ cần tạo lại container `bank`. Dữ liệu H2 nằm trong RAM của
container nên cũng reset về ban đầu mỗi lần làm vậy — tiện để demo lại từ đầu.

**Dừng toàn bộ:**
```bash
docker compose down
```

**Mang sang máy khác:** chỉ cần copy/zip nguyên thư mục `csrf-demo` (gồm cả `docker-compose.yml`,
`bank/Dockerfile`, `attacker/Dockerfile`) sang máy kia, cài Docker Desktop rồi chạy lại đúng lệnh
`docker compose up --build`. Không cần cài gì thêm.

### Cách 2 — Chạy trực tiếp bằng Maven (như trước, không dùng Docker)
```bash
# Terminal 1 – ngân hàng
cd bank
mvn spring-boot:run

# Terminal 2 – trang attacker
cd attacker
python -m http.server 9000
```

## Kịch bản demo

### Giai đoạn 1 – Chưa bảo vệ (`demo.csrf.enabled=false`, mặc định)
1. Mở http://localhost:8080, đăng nhập `nan_nhan` / `123456`. **Chụp số dư 10.000.000.**
2. Mở **tab mới** (giữ nguyên tab ngân hàng), vào http://localhost:9000. **Chụp trang attacker.**
3. Bấm "Nhận quà ngay" (hoặc mở http://localhost:9000/?auto=1).
4. Quay lại tab ngân hàng, tải lại trang. **Chụp số dư còn 5.000.000 và dòng giao dịch lạ.**

### Giai đoạn 2 – Bật token CSRF
1. Sửa `bank/src/main/resources/application.properties`: `demo.csrf.enabled=true`, chạy lại ngân hàng.
2. Đăng nhập lại, **chuyển tiền hợp lệ bằng form** → thành công. **Chụp.**
3. Lặp lại bước tấn công ở trang attacker → ngân hàng trả **403 Forbidden**, số dư không đổi. **Chụp.**

### Giai đoạn 3 – Cấu hình SameSite cookie
`localhost:8080` và `localhost:9000` là **cùng site** (khác port không tính là khác site), nên SameSite không chặn được
khi attacker ở `localhost`. Để thấy SameSite có tác dụng, mở trang attacker bằng địa chỉ **http://127.0.0.1:9000**
(trình duyệt coi là *khác site* với `localhost`):
1. Đặt `demo.csrf.enabled=false` (để chỉ kiểm tra riêng SameSite).
2. Bỏ comment dòng `server.servlet.session.cookie.same-site=lax` (hoặc `strict`), chạy lại ngân hàng.
3. Đăng nhập tại `localhost:8080`, rồi bấm nút ở **http://127.0.0.1:9000**.
4. Cookie phiên không được gửi kèm → ngân hàng chuyển về trang đăng nhập, số dư không đổi. **Chụp.**

Lưu ý: nếu so sánh với kết quả ở `http://localhost:9000` (cùng site) thì tấn công vẫn thành công, nên ghi rõ trong báo cáo
giới hạn này của môi trường localhost.

## Bảng kiểm thử gợi ý cho mục 5.7
| Trường hợp | Không bảo vệ | Token | SameSite=Lax (khác site) |
|---|---|---|---|
| Chuyển tiền hợp lệ từ form | Thành công | Thành công | Thành công |
| Yêu cầu giả mạo từ trang attacker | Thành công (bị trừ tiền) | Bị chặn 403 | Bị chặn (mất cookie) |
| Đổi email giả mạo từ trang attacker | Thành công (mất quyền kiểm soát email) | Bị chặn 403 | Bị chặn (mất cookie) |

## Kịch bản phụ – đổi email (minh họa mục 3.2.1: CSRF dẫn tới chiếm tài khoản)

Trang ngân hàng có thêm mục **Cài đặt tài khoản** ở dashboard, cho đổi email nhận thông báo
mà **không hỏi lại mật khẩu** — đúng điều kiện khiến CSRF nguy hiểm theo lý thuyết ở chương 3.
Trang attacker có thêm nút **"Nhận ưu đãi qua email"**, gửi `POST /change-email` với
`newEmail=attacker@malicious.com`.

Chạy giống hệt 3 giai đoạn ở trên (dùng chung công tắc `demo.csrf.enabled`), chỉ đổi mục tiêu:

1. **Giai đoạn 1 (chưa bảo vệ):** đăng nhập `nan_nhan`, mở trang attacker, bấm
   "Nhận ưu đãi qua email" (hoặc `?auto=email`). Quay lại dashboard, email đã đổi thành
   `attacker@malicious.com`. 📸 Chụp lại. Có thể kể tiếp: hacker bấm "Quên mật khẩu", liên kết
   khôi phục sẽ gửi tới email này — tới đây là chiếm toàn bộ tài khoản (phần này chỉ cần nêu bằng
   lời trong báo cáo, demo không cần làm chức năng quên mật khẩu thật).
2. **Giai đoạn 2 (bật token):** lặp lại, nhận **403 Forbidden**, email giữ nguyên.
3. **Giai đoạn 3 (SameSite, mở attacker bằng `127.0.0.1:9000`):** request mất cookie, bị
   chuyển về trang đăng nhập, email giữ nguyên.

Khối "Bảo vệ CSRF: BẬT/TẮT" ngay dưới form đổi email trên dashboard hiện trực tiếp trạng thái
và giá trị token, dùng để chụp ảnh minh họa cho cả mục 5.5/5.6 lẫn 5.7.
