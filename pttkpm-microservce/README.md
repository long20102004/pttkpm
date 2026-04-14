# ptttkpm-microservices (Module: Nhận phòng)

Repo gồm các microservice (theo sơ đồ trong ảnh):

- `api-gateway` (proxy REST)
- `customer-service` (điều phối luồng “nhận phòng”/check-in; sau check-in gọi `room-asset-service` để khởi tạo tài sản mặc định trong phòng)
- `booking-service`
- `room-service`
- `room-asset-service` (quản lý tài sản trong phòng — CRUD + khởi tạo mặc định)
- `contract-service`
- `deposit-service`
- `payment-service`

Giao diện demo (React + Vite): thư mục `hotel-demo-ui` — `npm install` rồi `npm run dev` (mặc định gọi gateway `http://localhost:8080/api`). Có thể đổi base URL bằng biến môi trường `VITE_API_BASE`.

## Kubernetes

Các manifest deploy Kubernetes nằm ở `k8s/`:

- `k8s/all.yaml`: Namespace `pttkpm`, MySQL (StatefulSet + PVC + init database), và toàn bộ Deployments/Services cho các microservice + `api-gateway` (NodePort `30080`).
- `k8s/README.md`: hướng dẫn build/push image và apply.

Mỗi microservice đã có `Dockerfile` trong thư mục service (ví dụ `api-gateway/Dockerfile`). Build image từ **thư mục repo root** (để Maven thấy parent `pom.xml`), ví dụ:

```bash
docker build -f api-gateway/Dockerfile -t pttkpm/api-gateway:latest .
```

Sau khi push lên registry (hoặc load vào minikube/kind), apply:

```bash
kubectl apply -f k8s/all.yaml
```

## Endpoint luồng “nhận phòng”

Bạn có thể gọi qua gateway tại `http://localhost:8080/api/*`:

1) Tạo phòng
`POST /rooms`
```json
{ "roomNumber": "101" }
```

2) Tạo booking
`POST /bookings`
```json
{
  "customerId": 1,
  "roomId": 1,
  "checkOutDate": "2026-04-01",
  "depositAmount": 1000000,
  "totalAmount": 5000000
}
```

3) Nhận phòng (customer-service sẽ gọi lần lượt contract + deposit + invoice + cập nhật room/booking, sau đó khởi tạo tài sản mặc định trong phòng qua `room-asset-service`)
`POST /checkins`
```json
{ "bookingId": 1, "checkInDate": "2026-03-25" }
```

4) Tài sản trong phòng (qua gateway; service chạy ở cổng `8087`)
- `GET /rooms/{roomId}/assets` — danh sách tài sản
- `POST /rooms/{roomId}/assets` — thêm tài sản (body: `name`, `category`, `quantity`, `assetCondition`, `notes`)
- `POST /rooms/{roomId}/assets/initialize-defaults` — tạo bộ tài sản mặc định (chỉ khi phòng chưa có bản ghi)
- `PUT /room-assets/{id}` — cập nhật
- `DELETE /room-assets/{id}` — xóa

## Ghi chú

- Luồng nhận phòng (`POST /checkins`) cần **room-asset-service** đang chạy (bước khởi tạo tài sản mặc định). Nếu chỉ thử API tài sản độc lập, có thể gọi trực tiếp `room-asset-service` hoặc gateway mà không cần check-in.
- Storage hiện dùng MySQL (mỗi service tự tạo bảng qua `schema.sql` khi chạy).
- Các ID trong API (booking/room/contract/deposit/invoice) dùng kiểu `int` (auto-increment cho bảng của từng service).
- Bạn cần cấu hình MySQL qua env (mặc định): `DB_HOST=localhost`, `DB_PORT=3306`, `DB_USER=root`, `DB_PASSWORD=root` (không cần `DB_NAME`).
- Mỗi service dùng một database riêng (default): `pttkpm_microservices_booking`, `pttkpm_microservices_room`, `pttkpm_microservices_room_asset`, `pttkpm_microservices_contract`, `pttkpm_microservices_deposit`, `pttkpm_microservices_payment` (có thể override bằng `DB_NAME_BOOKING`, `DB_NAME_ROOM`, `DB_NAME_ROOM_ASSET`, `DB_NAME_CONTRACT`, `DB_NAME_DEPOSIT`, `DB_NAME_PAYMENT`). Lưu ý: cần `CREATE DATABASE` sẵn trong MySQL trước khi chạy (Spring chỉ `CREATE TABLE` qua `schema.sql`).
- Cổng mặc định: gateway `8080`, booking `8081`, room `8082`, contract `8083`, deposit `8084`, payment `8085`, customer `8086`, room-asset `8087`.

## Seed data demo

- File seed tổng hợp: `seed-demo.sql`
- Mục tiêu: tạo data mẫu để demo (mỗi bảng 7–10 bản ghi) với liên kết hợp lý giữa `room/booking/contract/deposit/invoice/room-asset`.
- Chạy trong MySQL/MariaDB: mở file `seed-demo.sql` và execute toàn bộ.

