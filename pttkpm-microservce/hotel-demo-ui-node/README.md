# hotel-demo-ui-node (React + Vite)

UI demo cho 2 module:

- **Nhận phòng**: gọi gateway `POST /api/checkins`
- **Quản lý tài sản phòng**: gọi gateway `GET/POST /api/rooms/{roomId}/assets`, `POST /api/rooms/{roomId}/assets/initialize-defaults`, `PUT/DELETE /api/room-assets/{id}`

## Cấu hình API

Sửa file `.env`:

- `VITE_API_BASE=http://localhost:30080/api` (Kubernetes NodePort)

Hoặc override trực tiếp trên UI (ô “Gateway base URL”).

## Chạy UI

```bash
cd pttkpm-microservce/hotel-demo-ui-node
npm install
npm run dev
```

## Demo flow (gợi ý)

1) Tạo `room` + `booking` theo `../README.md`
2) Tab **Nhận phòng** → nhập `bookingId` + `checkInDate` → bấm **Nhận phòng**
3) Tab **Tài sản phòng** → nhập `roomId` → **Tải danh sách** / **Khởi tạo mặc định**
