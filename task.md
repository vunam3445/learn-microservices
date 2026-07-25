1. Yêu cầu thiết kế Cơ sở dữ liệu (Áp dụng "Database per Service")
Tuyệt đối không dùng chung 1 database cho toàn dự án, vì đây là "Anti-pattern" trong Microservices
.
OrderService: Dùng 1 database (VD: PostgreSQL) để lưu bảng Orders (chứa thông tin đơn hàng).
InventoryService: Dùng 1 database khác (hoặc 1 schema khác rạch ròi trên cùng server DB) để lưu bảng Products (chứa số lượng tồn kho)
.
NotificationService: Có thể không cần DB (hoặc dùng 1 DB nhỏ để lưu lịch sử gửi email).
2. Phân chia chức năng và Luồng giao tiếp
Bước 1: User gửi Request tới API Gateway
Chức năng: Gateway là cổng duy nhất mở ra Internet. Client (React/Vue/Postman) chỉ gọi vào Gateway.
Áp dụng bảo mật (JWT): Gateway sẽ kiểm tra token JWT của User
. Nếu hợp lệ, nó mới định tuyến (route) request tới OrderService
.
Bước 2: OrderService giao tiếp Đồng bộ (Synchronous) với InventoryService
Tình huống: Khi có người đặt mua 1 chiếc iPhone, OrderService cần biết kho còn hàng không trước khi tạo đơn.
Áp dụng REST API: OrderService gọi một request HTTP GET/POST (Đồng bộ) sang InventoryService để kiểm tra và trừ tồn kho
. Nó phải đợi InventoryService trả lời OK thì mới đi tiếp
.
Bước 3: OrderService giao tiếp Bất đồng bộ (Asynchronous) với NotificationService
Tình huống: Đơn hàng tạo xong, cần gửi Email xác nhận. Nếu OrderService gọi REST API đồng bộ sang Notification và đứng đợi gửi mail xong mới báo cho User, thì ứng dụng sẽ chạy rất chậm.
Áp dụng Message Broker (RabbitMQ/Kafka): OrderService chỉ cần lưu đơn hàng vào DB, sau đó ném một sự kiện (Event) có tên "Order_Created" vào Message Broker rồi trả về kết quả "Thành công" cho User ngay lập tức
. NotificationService (Consumer) sẽ rảnh rỗi tự vào Message Broker lấy Event ra và tiến hành gửi email
.
3. Các Tình huống giả định (Scenarios) & Cách bạn giải quyết trong dự án
Khi đi phỏng vấn, hãy lấy chính dự án này ra để trình bày cách bạn giải quyết 3 bài toán sau:
Tình huống 1: Bão đơn hàng Flash Sale (Chống "Chết chùm")
Giả định: Ngày Black Friday, lượng người mua tăng gấp 10 lần. NotificationService phải gửi email quá nhiều nên bị quá tải và phản hồi chậm.
Cách bạn giải quyết: Nếu dùng gọi API trực tiếp, OrderService phải đứng đợi NotificationService và sẽ bị treo theo, dẫn đến hệ thống "chết chùm" (Cascading Failure)
. Trong dự án của bạn, vì dùng Message Broker, 10.000 yêu cầu gửi email sẽ được xếp vào Hàng đợi (Queue). Message Broker lúc này đóng vai trò "hồ chứa xả lũ" (Load Leveling). NotificationService sẽ túc tắc lấy từng email ra gửi mà không làm sập luồng đặt hàng chính của OrderService
.
Tình huống 2: Quản lý Xác thực (Authentication) không bị lặp code
Giả định: Nếu không có API Gateway, cả OrderService, InventoryService đều phải tự viết code giải mã token JWT để kiểm tra xem User có quyền không. Vừa lặp code, vừa khó bảo trì.
Cách bạn giải quyết: Bạn đẩy toàn bộ logic xác thực JWT lên API Gateway
. Khi request đi qua Gateway, nó giải mã JWT thành User_ID, rồi nhét User_ID đó vào Header của request HTTP và đẩy xuống cho OrderService. Các service bên dưới không cần quan tâm đến JWT nữa.
Tình huống 3: Triển khai ứng dụng và lưu biến môi trường
Giả định: Bạn không thể chạy thủ công 4 service cùng lúc bằng 4 cửa sổ Terminal (dòng lệnh) được, rất thiếu chuyên nghiệp.
Cách bạn giải quyết (Điểm cộng cực lớn cho Intern): Bạn dùng Docker để đóng gói (Build Image) 4 service này
. Sau đó, bạn dùng công cụ Minikube (Kubernetes môi trường local)
. Bạn viết các file deployment.yml để chạy ứng dụng, file service.yml để các service nhận diện nhau qua tên miền nội bộ, và dùng config-map.yml để lưu thông tin cấu hình (như link kết nối Database, Kafka) thay vì viết cứng vào code
.