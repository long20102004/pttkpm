# Kubernetes manifests (pttkpm)

File chính: `k8s/all.yaml` (gồm Namespace, MySQL, và toàn bộ Deployments/Services).

## 1) Build & push images

Các manifest mặc định dùng image name dạng:

- `pttkpm/api-gateway:latest`
- `pttkpm/customer-service:latest`
- `pttkpm/booking-service:latest`
- `pttkpm/room-service:latest`
- `pttkpm/room-asset-service:latest`
- `pttkpm/contract-service:latest`
- `pttkpm/deposit-service:latest`
- `pttkpm/payment-service:latest`

Bạn cần build/push các image này lên registry mà cluster pull được, hoặc đổi `image:` trong `k8s/all.yaml` theo registry của bạn.

## 2) Deploy lên cluster

```bash
kubectl apply -f k8s/all.yaml
```

Kiểm tra:

```bash
kubectl -n pttkpm get pods,svc
```

Gateway được expose NodePort:

- `api-gateway-nodeport` port `30080` → service port `8080`

Ví dụ gọi thử (tùy IP node / minikube):

- `http://<node-ip>:30080/api/health` (nếu bạn có endpoint health tại gateway)
- `http://<node-ip>:30080/api/rooms`

## 3) Database

MySQL chạy dạng StatefulSet với PVC (2Gi).

Khi MySQL start lần đầu, nó sẽ auto tạo sẵn các database:

- `pttkpm_microservices_booking`
- `pttkpm_microservices_room`
- `pttkpm_microservices_room_asset`
- `pttkpm_microservices_contract`
- `pttkpm_microservices_deposit`
- `pttkpm_microservices_payment`
- `pttkpm_microservices_customer`

Password root hiện set mặc định `root` trong `Secret` (đổi lại trước khi lên môi trường thật).

