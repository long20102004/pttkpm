package vn.kttkpm.gateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiGatewayRouter {
    private static final Logger log = LoggerFactory.getLogger(ApiGatewayRouter.class);
    private final RestTemplate restTemplate;
    private final String customerUrl;
    private final String bookingUrl;
    private final String roomUrl;
    private final String contractUrl;
    private final String depositUrl;
    private final String paymentUrl;
    private final String roomAssetUrl;

    public ApiGatewayRouter(RestTemplate restTemplate, Environment env) {
        this.restTemplate = restTemplate;
        this.customerUrl = env.getProperty("services.customer-url", "http://localhost:8086");
        this.bookingUrl = env.getProperty("services.booking-url", "http://localhost:8081");
        this.roomUrl = env.getProperty("services.room-url", "http://localhost:8082");
        this.contractUrl = env.getProperty("services.contract-url", "http://localhost:8083");
        this.depositUrl = env.getProperty("services.deposit-url", "http://localhost:8084");
        this.paymentUrl = env.getProperty("services.payment-url", "http://localhost:8085");
        this.roomAssetUrl = env.getProperty("services.room-asset-url", "http://localhost:8087");
    }

    @PostMapping("/checkins")
    public ResponseEntity<?> checkIn(@RequestBody Object body) {
        try {
            log.info("[api-gateway] -> [customer-service] POST {}/api/checkins", customerUrl);
            Object resp = restTemplate.postForObject(customerUrl + "/api/checkins", body, Object.class);
            return ResponseEntity.ok(resp);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(503).body("customer-service unavailable");
        }
    }

    @PostMapping("/auth/register")
    public ResponseEntity<?> register(@RequestBody Object body) {
        try {
            log.info("[api-gateway] -> [customer-service] POST {}/api/auth/register", customerUrl);
            Object resp = restTemplate.postForObject(customerUrl + "/api/auth/register", body, Object.class);
            return ResponseEntity.ok(resp);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(503).body("customer-service unavailable");
        }
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody Object body) {
        try {
            log.info("[api-gateway] -> [customer-service] POST {}/api/auth/login", customerUrl);
            Object resp = restTemplate.postForObject(customerUrl + "/api/auth/login", body, Object.class);
            return ResponseEntity.ok(resp);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(503).body("customer-service unavailable");
        }
    }

    @GetMapping("/auth/me")
    public ResponseEntity<?> me(@RequestHeader(name = "X-Auth-Token", required = false) String token) {
        try {
            log.info("[api-gateway] -> [customer-service] GET {}/api/auth/me", customerUrl);
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            if (token != null) headers.add("X-Auth-Token", token);
            Object resp = restTemplate.exchange(
                    customerUrl + "/api/auth/me",
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    Object.class
            ).getBody();
            return ResponseEntity.ok(resp);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(503).body("customer-service unavailable");
        }
    }

    @PostMapping("/bookings")
    public Object createBooking(@RequestBody Object body) {
        log.info("[api-gateway] -> [booking-service] POST {}/api/bookings", bookingUrl);
        return restTemplate.postForObject(bookingUrl + "/api/bookings", body, Object.class);
    }

    @PostMapping("/bookings/online")
    public ResponseEntity<?> createOnlineBooking(
            @RequestHeader(name = "X-Auth-Token", required = false) String token,
            @RequestBody Object body
    ) {
        try {
            Integer customerId = resolveCustomerIdFromToken(token);
            if (customerId == null) return ResponseEntity.status(401).body("Invalid/expired token");
            if (body instanceof Map<?, ?> m) {
                ((Map<Object, Object>) m).put("customerId", customerId);
            }
            log.info("[api-gateway] -> [booking-service] POST {}/api/bookings (online) customerId={}", bookingUrl, customerId);
            Object resp = restTemplate.postForObject(bookingUrl + "/api/bookings", body, Object.class);
            return ResponseEntity.ok(resp);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(503).body("service unavailable");
        }
    }

    @GetMapping("/my/bookings")
    public ResponseEntity<?> myBookings(@RequestHeader(name = "X-Auth-Token", required = false) String token) {
        try {
            Integer customerId = resolveCustomerIdFromToken(token);
            if (customerId == null) return ResponseEntity.status(401).body("Invalid/expired token");
            log.info("[api-gateway] -> [booking-service] GET {}/api/bookings?customerId={} (my)", bookingUrl, customerId);
            Object body = restTemplate.getForObject(bookingUrl + "/api/bookings?customerId=" + customerId, Object.class);
            return ResponseEntity.ok(body);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(503).body("service unavailable");
        }
    }

    @GetMapping("/bookings/{id}")
    public Object getBooking(@PathVariable String id) {
        ResponseEntity<Object> resp = restTemplate.getForEntity(bookingUrl + "/api/bookings/" + id, Object.class);
        return resp.getBody();
    }

    @GetMapping("/bookings")
    public ResponseEntity<?> listBookings(@RequestParam String customerId) {
        try {
            log.info("[api-gateway] -> [booking-service] GET {}/api/bookings?customerId={}", bookingUrl, customerId);
            Object body = restTemplate.getForObject(bookingUrl + "/api/bookings?customerId=" + customerId, Object.class);
            return ResponseEntity.ok(body);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(503).body("booking-service unavailable");
        }
    }

    @GetMapping("/bookings/search")
    public ResponseEntity<?> searchBookingsByPhone(@RequestParam String phone) {
        try {
            String p = URLEncoder.encode(phone, StandardCharsets.UTF_8);
            log.info("[api-gateway] -> [customer-service] GET {}/api/customers/by-phone?phone={}", customerUrl, p);
            Object customer = restTemplate.getForObject(customerUrl + "/api/customers/by-phone?phone=" + p, Object.class);
            if (!(customer instanceof java.util.Map<?, ?> m) || m.get("id") == null) {
                return ResponseEntity.status(404).body("Customer not found");
            }
            String customerId = String.valueOf(m.get("id"));
            log.info("[api-gateway] -> [booking-service] GET {}/api/bookings?customerId={}", bookingUrl, customerId);
            Object bookings = restTemplate.getForObject(bookingUrl + "/api/bookings?customerId=" + customerId, Object.class);
            return ResponseEntity.ok(bookings);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(503).body("service unavailable");
        }
    }

    @PostMapping("/admin/checkins")
    public ResponseEntity<?> adminCheckIn(@RequestBody Map<String, Object> req) {
        try {
            String fullName = String.valueOf(req.getOrDefault("fullName", "")).trim();
            String phone = String.valueOf(req.getOrDefault("phone", "")).trim();
            if (fullName.isBlank() || phone.isBlank()) {
                return ResponseEntity.badRequest().body("fullName/phone required");
            }

            Map<String, Object> createCustomer = Map.of("fullName", fullName, "phone", phone);
            log.info("[api-gateway] -> [customer-service] POST {}/api/customers (admin checkin)", customerUrl);
            Object customerObj = restTemplate.postForObject(customerUrl + "/api/customers", createCustomer, Object.class);
            if (!(customerObj instanceof Map<?, ?> customer) || customer.get("id") == null) {
                return ResponseEntity.status(500).body("Create customer failed");
            }
            int customerId = Integer.parseInt(String.valueOf(customer.get("id")));

            Map<String, Object> bookingReq = new java.util.HashMap<>();
            bookingReq.put("customerId", customerId);
            bookingReq.put("roomId", req.get("roomId"));
            bookingReq.put("checkOutDate", req.get("checkOutDate"));
            bookingReq.put("depositAmount", req.getOrDefault("depositAmount", 0));
            bookingReq.put("rentPrice", req.getOrDefault("rentPrice", 0));
            log.info("[api-gateway] -> [booking-service] POST {}/api/bookings (admin create booking) customerId={}", bookingUrl, customerId);
            Object bookingObj = restTemplate.postForObject(bookingUrl + "/api/bookings", bookingReq, Object.class);
            if (!(bookingObj instanceof Map<?, ?> booking) || booking.get("id") == null) {
                return ResponseEntity.status(500).body("Create booking failed");
            }
            String bookingId = String.valueOf(booking.get("id"));

            Map<String, Object> checkinReq = new java.util.HashMap<>();
            checkinReq.put("checkInDate", req.get("checkInDate"));
            checkinReq.put("depositPaymentMethod", req.getOrDefault("depositPaymentMethod", "OFFLINE"));
            if (req.get("depositAmountOverride") != null) {
                checkinReq.put("depositAmount", req.get("depositAmountOverride"));
            }

            log.info("[api-gateway] -> [booking-service] POST {}/api/bookings/{}/checkin-full (admin)", bookingUrl, bookingId);
            Object resp = restTemplate.postForObject(bookingUrl + "/api/bookings/" + bookingId + "/checkin-full", checkinReq, Object.class);
            return ResponseEntity.ok(resp);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(503).body("service unavailable");
        }
    }

    @PostMapping("/bookings/{id}/checkin-full")
    public ResponseEntity<?> checkInFull(@PathVariable String id, @RequestBody Object body) {
        try {
            log.info("[api-gateway] -> [booking-service] POST {}/api/bookings/{}/checkin-full", bookingUrl, id);
            Object resp = restTemplate.postForObject(bookingUrl + "/api/bookings/" + id + "/checkin-full", body, Object.class);
            return ResponseEntity.ok(resp);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(503).body("booking-service unavailable");
        }
    }

    @PostMapping("/rooms")
    public Object createRoom(@RequestBody Object body) {
        return restTemplate.postForObject(roomUrl + "/api/rooms", body, Object.class);
    }

    @GetMapping("/rooms/{id}")
    public ResponseEntity<?> getRoom(@PathVariable String id) {
        try {
            Object body = restTemplate.getForObject(roomUrl + "/api/rooms/" + id, Object.class);
            return ResponseEntity.ok(body);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        }
    }

    @GetMapping("/rooms")
    public ResponseEntity<?> listRooms(@RequestParam(name = "status", required = false) String status) {
        try {
            String url = roomUrl + "/api/rooms";
            if (status != null && !status.isBlank()) {
                url += "?status=" + URLEncoder.encode(status, StandardCharsets.UTF_8);
            }
            Object body = restTemplate.getForObject(url, Object.class);
            return ResponseEntity.ok(body);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(503).body("room-service unavailable");
        }
    }

    @GetMapping("/rooms/by-number/{roomNumber}")
    public ResponseEntity<?> getRoomByNumber(@PathVariable String roomNumber) {
        try {
            Object body = restTemplate.getForObject(roomUrl + "/api/rooms/by-number/" + roomNumber, Object.class);
            return ResponseEntity.ok(body);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        }
    }

    @PostMapping("/rooms/{id}/occupy")
    public Object occupyRoom(@PathVariable String id, @RequestBody Object body) {
        return restTemplate.postForObject(roomUrl + "/api/rooms/" + id + "/occupy", body, Object.class);
    }

    @GetMapping("/rooms/{id}/assets")
    public ResponseEntity<?> listRoomAssets(@PathVariable String id) {
        try {
            log.info("[api-gateway] -> [room-asset-service] GET {}/api/rooms/{}/assets", roomAssetUrl, id);
            Object body = restTemplate.getForObject(roomAssetUrl + "/api/rooms/" + id + "/assets", Object.class);
            return ResponseEntity.ok(body);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(503).body("room-asset-service unavailable");
        }
    }

    @PostMapping("/rooms/{id}/assets")
    public ResponseEntity<?> createRoomAsset(@PathVariable String id, @RequestBody Object body) {
        try {
            log.info("[api-gateway] -> [room-asset-service] POST {}/api/rooms/{}/assets", roomAssetUrl, id);
            Object resp = restTemplate.postForObject(roomAssetUrl + "/api/rooms/" + id + "/assets", body, Object.class);
            return ResponseEntity.ok(resp);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(503).body("room-asset-service unavailable");
        }
    }

    @PostMapping("/rooms/{id}/assets/initialize-defaults")
    public ResponseEntity<?> initializeRoomAssets(@PathVariable String id) {
        try {
            log.info("[api-gateway] -> [room-asset-service] POST {}/api/rooms/{}/assets/initialize-defaults", roomAssetUrl, id);
            Object body = restTemplate.exchange(
                    roomAssetUrl + "/api/rooms/" + id + "/assets/initialize-defaults",
                    HttpMethod.POST,
                    HttpEntity.EMPTY,
                    Object.class
            ).getBody();
            return ResponseEntity.ok(body);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(503).body("room-asset-service unavailable");
        }
    }

    @GetMapping("/room-assets/{id}")
    public Object getRoomAsset(@PathVariable String id) {
        return restTemplate.getForObject(roomAssetUrl + "/api/room-assets/" + id, Object.class);
    }

    @PutMapping("/room-assets/{id}")
    public Object updateRoomAsset(@PathVariable String id, @RequestBody Object body) {
        return restTemplate.exchange(
                roomAssetUrl + "/api/room-assets/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(body),
                Object.class
        ).getBody();
    }

    @DeleteMapping("/room-assets/{id}")
    public ResponseEntity<Void> deleteRoomAsset(@PathVariable String id) {
        restTemplate.delete(roomAssetUrl + "/api/room-assets/" + id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/contracts")
    public Object createContract(@RequestBody Object body) {
        return restTemplate.postForObject(contractUrl + "/api/contracts", body, Object.class);
    }

    @PostMapping("/customers")
    public ResponseEntity<?> createCustomer(@RequestBody Object body) {
        try {
            Object resp = restTemplate.postForObject(customerUrl + "/api/customers", body, Object.class);
            return ResponseEntity.ok(resp);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(503).body("customer-service unavailable");
        }
    }

    @GetMapping("/customers/by-phone")
    public ResponseEntity<?> findCustomerByPhone(@RequestParam String phone) {
        try {
            Object resp = restTemplate.getForObject(customerUrl + "/api/customers/by-phone?phone=" + phone, Object.class);
            return ResponseEntity.ok(resp);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(503).body("customer-service unavailable");
        }
    }

    @PostMapping("/deposits")
    public Object createDeposit(@RequestBody Object body) {
        return restTemplate.postForObject(depositUrl + "/api/deposits", body, Object.class);
    }

    @GetMapping("/deposits/{id}")
    public ResponseEntity<?> getDeposit(@PathVariable String id) {
        try {
            Object body = restTemplate.getForObject(depositUrl + "/api/deposits/" + id, Object.class);
            return ResponseEntity.ok(body);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        }
    }

    @PutMapping("/deposits/{id}/pay")
    public Object payDeposit(@PathVariable String id, @RequestBody Object body) {
        return restTemplate.exchange(
                depositUrl + "/api/deposits/" + id + "/pay",
                HttpMethod.PUT,
                new HttpEntity<>(body),
                Object.class
        ).getBody();
    }

    @PostMapping("/invoices")
    public Object createInvoice(@RequestBody Object body) {
        return restTemplate.postForObject(paymentUrl + "/api/invoices", body, Object.class);
    }

    @PostMapping("/monthly-invoices")
    public ResponseEntity<?> createMonthlyInvoice(@RequestBody Object body) {
        try {
            Object resp = restTemplate.postForObject(paymentUrl + "/api/monthly-invoices", body, Object.class);
            return ResponseEntity.ok(resp);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(503).body("payment-service unavailable");
        }
    }

    @GetMapping("/monthly-invoices")
    public ResponseEntity<?> listMonthlyInvoices(@RequestParam String contractId) {
        try {
            Object resp = restTemplate.getForObject(paymentUrl + "/api/monthly-invoices?contractId=" + contractId, Object.class);
            return ResponseEntity.ok(resp);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(503).body("payment-service unavailable");
        }
    }

    @PostMapping("/payments")
    public ResponseEntity<?> initiatePayment(@RequestBody Object body) {
        try {
            Object resp = restTemplate.postForObject(paymentUrl + "/api/payments", body, Object.class);
            return ResponseEntity.ok(resp);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(503).body("payment-service unavailable");
        }
    }

    @PostMapping("/payments/{id}/callback")
    public ResponseEntity<?> paymentCallback(@PathVariable String id, @RequestBody Object body) {
        try {
            Object resp = restTemplate.postForObject(paymentUrl + "/api/payments/" + id + "/callback", body, Object.class);
            return ResponseEntity.ok(resp);
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(503).body("payment-service unavailable");
        }
    }

    private Integer resolveCustomerIdFromToken(String token) {
        if (token == null || token.isBlank()) return null;
        try {
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.add("X-Auth-Token", token);
            Object meObj = restTemplate.exchange(
                    customerUrl + "/api/auth/me",
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    Object.class
            ).getBody();
            if (meObj instanceof Map<?, ?> m && m.get("id") != null) {
                return Integer.parseInt(String.valueOf(m.get("id")));
            }
            return null;
        } catch (HttpStatusCodeException e) {
            return null;
        }
    }
}


