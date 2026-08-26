# spring-boot-microservice

Hệ thống microservice cho bài toán đặt bàn/gọi món online cho nhà hàng, xây dựng bằng Spring Boot 4, Spring Cloud, PostgreSQL, Kafka, Redis, Keycloak và Eureka.

## Tổng quan

Kiến trúc gồm:

- **API Gateway** làm điểm vào duy nhất cho client
- **Eureka Server** cho service discovery
- **Keycloak** xác thực/ủy quyền bằng JWT
- Các microservice nghiệp vụ:
  - restaurant
  - menu
  - customer
  - reservation
  - kitchen
  - order
  - payment
  - identity

Luồng chính:

`Client -> API Gateway -> Microservice -> Database / Kafka / Redis / Keycloak`

## Công nghệ sử dụng

- Java 17
- Spring Boot 4.1
- Spring Cloud 2025.1.2
- Spring Web / WebFlux Gateway
- Spring Security OAuth2 Resource Server
- Spring Cloud OpenFeign
- Spring Cloud Netflix Eureka
- Spring Data JPA
- PostgreSQL
- Kafka
- Redis
- Keycloak
- Docker / Docker Compose

## Danh sách service

| Service | Port | Vai trò |
|---|---:|---|
| `eureka-server` | `8761` | Service discovery |
| `api_gateway` | `8087` | Route request, gắn header user từ JWT |
| `identity-service` | `8002` | Đăng ký, đăng nhập, refresh/logout, quản lý user |
| `restaurant` | `8080` | Quản lý nhà hàng, bàn, lầu |
| `menu` | `8001` | Quản lý danh mục, món ăn, combo |
| `customer` | `8003` | Quản lý khách hàng, đồng bộ từ sự kiện thanh toán |
| `reservation` | `8004` | Đặt bàn / checkin / hủy đặt bàn |
| `kitchen` | `8005` | Quản lý bếp, đơn bếp, trạng thái món |
| `order` | `8007` | Tạo và xử lý đơn món |
| `payment` | `8008` | Tạo hóa đơn, xác nhận thanh toán, giao dịch |

## Hạ tầng phụ trợ

| Thành phần | Port | Ghi chú |
|---|---:|---|
| PostgreSQL restaurant | `5431` | `restaurant_db` |
| PostgreSQL reservation | `5432` | `reservation_db` |
| PostgreSQL order | `5433` | `order_db` |
| PostgreSQL keycloak | `5434` | `keycloak` |
| PostgreSQL customer | `5435` | `customer_db` |
| PostgreSQL menu | `5436` | `menu_db` |
| PostgreSQL kitchen | `5437` | `kitchen_db` |
| PostgreSQL payment | `5438` | `payment_db` |
| Redis | `6379` | Cache / trạng thái |
| Kafka | `9092` | Event bus |
| Keycloak | `8180` | Realm `restaurant-realm` |

## Vai trò từng service

### Identity

- Đăng ký / đăng nhập / refresh / logout
- Quản lý user
- Tương tác Keycloak

### Restaurant

- CRUD nhà hàng
- Quản lý bàn và lầu
- Cập nhật trạng thái bàn/lầu (thông qua kafka, api)

### Menu

- CRUD danh mục
- CRUD món ăn
- CRUD combo và combo detail
- Có Redis cho các phần cần cache

### Customer

- Tạo khách hàng nếu chưa tồn tại (kafka)
- Khóa / mở khóa khách hàng
- Nhận sự kiện thanh toán thành công để tạo khách hàng nếu chưa tồn tại

### Reservation

- Đặt bàn
- Checkin / hủy đặt bàn
- Tra cứu lịch đặt bàn theo nhà hàng hoặc khách hàng

### Kitchen

- Tạo đơn bếp từ sự kiện order (kafka)
- Cập nhật món đã nấu xong / hết món

### Order

- Tạo / cập nhật / hủy đơn món (api, kafka)
- Xác nhận đơn
- Cập nhật trạng thái theo sự kiện từ bếp và thanh toán

### Payment

- Tạo hóa đơn trực tiếp hoặc online
- Xác nhận thanh toán tiền mặt
- Tra cứu hóa đơn / giao dịch

## Gateway routes chính

Gateway map các prefix:

- `/identity/**`
- `/restaurant/**`
- `/menu/**`
- `/customer/**`
- `/reservation/**`
- `/kitchen/**`
- `/order/**`
- `/payment/**`

Security theo role:

- `ADMIN`
- `WAITER`
- `KITCHEN`

Gateway sẽ:

- kiểm tra JWT từ Keycloak
- lấy `sub` làm `X-User-Id`
- truyền roles qua `X-User-Roles`

## API chính theo service

### Identity

- `POST /api/identity/register`
- `POST /api/identity/login`
- `POST /api/identity/refresh`
- `POST /api/identity/logout`
- `GET /api/identity/users`
- `GET /api/identity/users/{userId}`
- `GET /api/identity/users/search?username=...`
- `PUT /api/identity/users/{userId}`
- `PUT /api/identity/users/{userId}/password`
- `PUT /api/identity/users/{userId}/roles`

### Restaurant

- `GET /api/restaurant`
- `GET /api/restaurant/{id}`
- `POST /api/restaurant`
- `PUT /api/restaurant/{id}`
- `DELETE /api/restaurant/{id}`
- `GET /api/floor`
- `GET /api/floor/restaurant?restaurantId=...`
- `POST /api/floor`
- `DELETE /api/floor?restaurantId=...&floorId=...`
- `POST /api/floor/active`
- `GET /api/table`
- `GET /api/table/{id}`
- `GET /api/table/qrCode/{qrCode}`
- `POST /api/table`
- `POST /api/table/empty`
- `POST /api/table/block`
- `PUT /api/table`

### Menu

- `GET /api/category`
- `GET /api/category/{id}`
- `POST /api/category`
- `PUT /api/category/{id}`
- `DELETE /api/category/{categoryId}`
- `GET /api/food`
- `GET /api/food/category/{id}`
- `POST /api/food`
- `PUT /api/food/{id}`
- `PUT /api/food/delete/{id}`
- `POST /api/food/active/{foodId}`
- `GET /api/combo`
- `POST /api/combo`
- `PUT /api/combo`
- `DELETE /api/combo/{comboId}`

### Customer

- `GET /api/customer`
- `GET /api/customer/{id}`
- `POST /api/customer`
- `PUT /api/customer/{id}`
- `POST /api/customer/block/{id}`
- `POST /api/customer/unblock/{id}`

### Reservation

- `POST /api/reservation/reserve`
- `GET /api/reservation`
- `GET /api/reservation/{id}`
- `POST /api/reservation/checkin/{id}`
- `POST /api/reservation/cancel/{id}`
- `GET /api/reservation/restaurant/{restaurantId}`
- `GET /api/reservation/customer/{customerPhone}`
- `GET /api/reservation/reserve?restaurantId=...&floorId=...`
- `DELETE /api/reservation/reserve/checkin`

### Kitchen

- `GET /api/food-order/restaurant/{restaurantId}`
- `POST /api/food-order/detail/cook`
- `POST /api/food-order/detail/sold-out`

### Order

- `GET /api/order`
- `GET /api/order/{id}`
- `POST /api/order`
- `PUT /api/order`
- `DELETE /api/order/{id}`
- `POST /api/order/complete/{id}`
- `POST /api/order/confirm?orderId=...`
- `GET /api/order/pay?tableId=...`
- `GET /api/order/customer/{customerPhone}`
- `GET /api/order/customer/table?tableId=...`
- `GET /api/order/table?tableId=...`

### Payment

- `GET /api/transaction`
- `GET /api/invoice`
- `GET /api/invoice/customer/{customerPhone}`
- `POST /api/invoice/direct`
- `POST /api/invoice/online`
- `GET /api/invoice/confirm?invoiceId=...`
- `DELETE /api/invoice/{invoiceId}`

## Chạy bằng Docker Compose

```bash
docker compose up -d --build
```

Sau khi chạy xong:

- Eureka: `http://localhost:8761`
- Gateway: `http://localhost:8087`
- Keycloak: `http://localhost:8180`

## Chạy từng service thủ công

Mỗi module có Maven Wrapper riêng. Ví dụ:

```bash
cd restaurant
./mvnw spring-boot:run
```

Trên Windows:

```powershell
cd restaurant
.\mvnw.cmd spring-boot:run
```

Lặp lại với các module còn lại:

- `eureka`
- `identity`
- `restaurant`
- `menu`
- `customer`
- `reservation`
- `kitchen`
- `order`
- `payment`
- `api_gateway`

## Môi trường cấu hình

Các service dùng cấu hình theo `application.properties`:

- PostgreSQL qua hostname container
- Eureka tại `http://eureka:8761/eureka/`
- Kafka tại `kafka:9092`
- Redis tại `redis:6379`
- Keycloak realm `restaurant-realm`

## Ghi chú vận hành

- Gateway yêu cầu JWT hợp lệ cho các route bảo vệ.
- Một số service đồng bộ dữ liệu qua Kafka:
  - `payment.success`
  - `order.confirmed`
  - `order.deleted`
  - `kitchen.food.complete`
  - `kitchen.foodOrder.complete`
- `README.md` này là tài liệu chạy nhanh và tổng quan cho toàn bộ repo.

## Tài khoản demo

Các tài khoản dưới đây được tạo sẵn trong Keycloak để phục vụ việc **test hệ thống**:

| Role | Tài khoản | Mật khẩu | Mục đích |
|---|---|---|---|
| `ADMIN` | `admin` | `admin` | Quản lý toàn bộ hệ thống |
| `WAITER` | `waiter` | `waiter` | Nhân viên phục vụ |
| `KITCHEN` | `kitchen` | `kitchen` | Nhân viên bếp |


### Khách hàng — Quét QR bàn

Khách hàng **không cần đăng nhập** để gọi món tại bàn.

Mỗi bàn ăn trong hệ thống có một **QR Code riêng**, được tạo và quản lý trong phần **quản lý bàn ăn** của Restaurant Management.

Khách hàng chỉ cần:

1. Quét **QR Code** được gắn trên bàn.
2. Truy cập giao diện gọi món.
3. Xem menu.
4. Chọn món và thêm vào đơn hàng.
5. Gửi đơn món mà **không cần đăng nhập tài khoản**.

> QR Code của từng bàn được quản lý trong chức năng **Bàn ăn** của hệ thống quản lý nhà hàng.

