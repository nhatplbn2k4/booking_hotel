package backend.backend.controller;

import backend.backend.dto.request.TaiKhoanCreateRequest;
import backend.backend.dto.request.TaiKhoanLoginRequest;
import backend.backend.dto.request.TaiKhoanUpdateRequest;
import backend.backend.dto.response.ApiResponse;
import backend.backend.dto.response.TaiKhoanResponse;
import backend.backend.enums.ProviderTaiKhoan;
import backend.backend.enums.RoleTaiKhoan;
import backend.backend.model.TaiKhoan;
import backend.backend.repository.TaiKhoanRepository;
import backend.backend.service.JwtTokenUtil;
import backend.backend.service.TaiKhoanService;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Bean;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/accounts")
public class TaiKhoanController {
    @Autowired
    private TaiKhoanService taiKhoanService;
    private final JwtTokenUtil jwtTokenUtil;
    private RestTemplate restTemplate;
    private final TaiKhoanRepository taiKhoanRepository;

    @Autowired
    public TaiKhoanController(JwtTokenUtil jwtTokenUtil, TaiKhoanRepository taiKhoanRepository, RestTemplate restTemplate) {
        this.jwtTokenUtil = jwtTokenUtil;
        this.taiKhoanRepository = taiKhoanRepository;
        this.restTemplate = restTemplate;
    }
    @GetMapping
    public ApiResponse<List<TaiKhoanResponse>> getAll() {
        return ApiResponse.<List<TaiKhoanResponse>>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .result(taiKhoanService.getAll())
                .build();
    }
    @PostMapping
    public  ApiResponse<TaiKhoanResponse> create(@Valid @RequestBody TaiKhoanCreateRequest request ,BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }
            return ApiResponse.<TaiKhoanResponse>builder()
                    .status(HttpStatus.BAD_REQUEST.value())
                    .time(LocalDateTime.now())
                    .message(errorMessages.toString())
                    .result(null)
                    .build();
        }
        try {
            return ApiResponse.<TaiKhoanResponse>builder()
                    .status(HttpStatus.CREATED.value())
                    .time(LocalDateTime.now())
                    .message("Tạo tài khoản thành công")
                    .result(taiKhoanService.Create(request))
                    .build();
        } catch (ResponseStatusException e) {
            return ApiResponse.<TaiKhoanResponse>builder()
                    .status(e.getStatusCode().value())
                    .time(LocalDateTime.now())
                    .message(e.getReason())
                    .result(null)
                    .build();
        }
    }
    @PutMapping("/{id}")
    public ApiResponse<TaiKhoanResponse> update(@RequestBody TaiKhoanUpdateRequest request,@PathVariable Integer id) {
        try {
            return ApiResponse.<TaiKhoanResponse>builder()
                    .status(HttpStatus.OK.value())
                    .time(LocalDateTime.now())
                    .message("Cập nhật thành công")
                    .result(taiKhoanService.Update(request,id))
                    .build();
        } catch (ResponseStatusException e) {
            return ApiResponse.<TaiKhoanResponse>builder()
                    .status(e.getStatusCode().value())
                    .time(LocalDateTime.now())
                    .message(e.getReason())
                    .result(null)
                    .build();

        }
    }
    @DeleteMapping("/{id}")
    public ApiResponse<String> Delete(@PathVariable Integer id) {
        return ApiResponse.<String>builder()
                .status(HttpStatus.OK.value())
                .time(LocalDateTime.now())
                .message(taiKhoanService.Delete(id))
                .result("Tài khoản có ID " + id + " đã bị xoá")
                .build();
    }
    @PostMapping("/login")
    public ApiResponse<TaiKhoanResponse> Login(@RequestBody TaiKhoanLoginRequest request) {
        try {
            TaiKhoanResponse response = taiKhoanService.login(request);
            return ApiResponse.<TaiKhoanResponse>builder()
                    .status(HttpStatus.OK.value())
                    .time(LocalDateTime.now())
                    .message("Đăng nhập thành công")
                    .result(response)
                    .build();
        } catch (ResponseStatusException e) {
            return ApiResponse.<TaiKhoanResponse>builder()
                    .status(e.getStatusCode().value())
                    .time(LocalDateTime.now())
                    .message(e.getReason())
                    .result(null)
                    .build();
        }
    }
    @PostMapping("/login/facebook")
    public ApiResponse<TaiKhoanResponse> loginWithFacebook(@RequestBody Map<String, String> body) {
        String accessToken = body.get("accessToken");

        // 👇 Gọi đến Facebook để lấy thông tin user
        String facebookApiUrl = "https://graph.facebook.com/me?fields=id,name,email&access_token=" + accessToken;
        Map<String, String> facebookData;

        try {
            facebookData = restTemplate.getForObject(facebookApiUrl, Map.class);
        } catch (Exception e) {
            return ApiResponse.<TaiKhoanResponse>builder()
                    .status(HttpStatus.UNAUTHORIZED.value())
                    .message("Access token không hợp lệ hoặc đã hết hạn")
                    .time(LocalDateTime.now())
                    .build();
        }

        // Lấy dữ liệu từ Facebook
        String providerId = facebookData.get("id");
        String username = facebookData.get("name");
        String email = facebookData.get("email");

        // 👇 Tạo hoặc lấy user tương ứng
        Optional<TaiKhoan> optionalTaiKhoan = taiKhoanRepository.findByUsername(username);

        TaiKhoan user;
        if (optionalTaiKhoan.isPresent()) {
            user = optionalTaiKhoan.get(); // Đã tồn tại username
            System.out.println("Username đã tồn tại: " + username);
            System.out.println("Username đã tồn tại: " + email);
            System.out.println("Username đã tồn tại: " + providerId);
        } else {
            // Username chưa tồn tại → tạo tài khoản mới
            user = new TaiKhoan();
            user.setUsername(username);
            user.setEmail(email);
            user.setProvider(ProviderTaiKhoan.FACEBOOK);
            user.setProviderId(providerId);
            user.setRole(RoleTaiKhoan.GUEST);
            user.setPassword("FACEBOOK_LOGIN");
            user = taiKhoanRepository.save(user);
            System.out.println("Tạo tài khoản mới: " + username);
        }

        // 👉 Tạo JWT token
        String token = jwtTokenUtil.generateToken(user);

        // 👉 Trả về response
        TaiKhoanResponse response = new TaiKhoanResponse();
        response.setMaTK(user.getMaTK());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setProvider(user.getProvider());
        response.setProviderId(user.getProviderId());
        response.setRole(user.getRole());
        response.setToken(token);
        response.setRedirectUrl(user.getRole() == RoleTaiKhoan.ADMIN ? "/admin" : "/customer");

        return ApiResponse.<TaiKhoanResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Đăng nhập thành công")
                .time(LocalDateTime.now())
                .result(response)
                .build();
    }

}
