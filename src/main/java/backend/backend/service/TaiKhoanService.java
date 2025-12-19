package backend.backend.service;

import backend.backend.dto.request.TaiKhoanCreateRequest;
import backend.backend.dto.request.TaiKhoanLoginRequest;
import backend.backend.dto.request.TaiKhoanUpdateRequest;
import backend.backend.dto.response.TaiKhoanResponse;
import backend.backend.enums.RoleTaiKhoan;
import backend.backend.mapper.TaiKhoanMapper;
import backend.backend.model.TaiKhoan;
import backend.backend.repository.TaiKhoanRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.List;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class TaiKhoanService {
    private final TaiKhoanRepository taiKhoanRepository;
    private final TaiKhoanMapper taiKhoanMapper;
    public List<TaiKhoanResponse> getAll() {
        return taiKhoanRepository.findAll().stream().map(taiKhoanMapper::toTaiKhoanResponse).toList();
    }
    public TaiKhoanResponse Create(TaiKhoanCreateRequest request){
        StringBuilder errors = new StringBuilder();

        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            errors.append("Email không được để trống; ");
        }else {
            Pattern emailPattern = Pattern.compile("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
            if (!emailPattern.matcher(request.getEmail()).matches()) {
                errors.append("Email không hợp lệ; ");
            } else if (request.getEmail() != null && !request.getEmail().trim().isEmpty()
                    && taiKhoanRepository.findByEmail(request.getEmail()).isPresent()) {
                errors.append("Email đã được sử dụng; ");
            }
        }
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            errors.append("Username không được để trống; ");
        }
        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            errors.append("Password không được để trống; ");
        }
        if (request.getUsername() != null && !request.getUsername().trim().isEmpty()
                && taiKhoanRepository.findByUsername(request.getUsername()).isPresent()) {
            errors.append("Tên đăng nhập đã tồn tại; ");
        }
        if (request.getSdt() != null && !request.getSdt().trim().isEmpty()) {
            Pattern phonePattern = Pattern.compile("^\\d{9,11}$"); // VD cho phép 9 đến 11 chữ số
            if (!phonePattern.matcher(request.getSdt()).matches()) {
                errors.append("Số điện thoại phải là số và có độ dài từ 9-11 chữ số; ");
            }
        }

        if (errors.length() > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, errors.toString());
        }
        TaiKhoan taiKhoan=taiKhoanMapper.toTaiKhoan(request);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hashedPassword = encoder.encode(request.getPassword());
        taiKhoan.setPassword(hashedPassword);
        taiKhoanRepository.save(taiKhoan);
        return taiKhoanMapper.toTaiKhoanResponse(taiKhoan);
    }
    @Transactional
    public TaiKhoanResponse Update(TaiKhoanUpdateRequest request, Integer id) {

        return taiKhoanRepository.findById(id).map(taiKhoan -> {
            taiKhoanMapper.toUpdate(request, taiKhoan); // Cập nhật thông tin khác
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            if (request.getPassword() != null && !request.getPassword().isEmpty()) {

                String hashedPassword = encoder.encode(request.getPassword());
                taiKhoan.setPassword(hashedPassword);
            }
            taiKhoanRepository.save(taiKhoan);

            return taiKhoanMapper.toTaiKhoanResponse(taiKhoan);
        }).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản với ID: " + id));
    }
    public String Delete(Integer id) {
        taiKhoanRepository.deleteById(id);
        return "Xoá tài khoản thành công";
    }
    public TaiKhoanResponse login(TaiKhoanLoginRequest request) {
        TaiKhoan taiKhoan = taiKhoanRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sai tên đăng nhập hoặc mật khẩu"));

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        if (!encoder.matches(request.getPassword(), taiKhoan.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sai tên đăng nhập hoặc mật khẩu");
        }

        TaiKhoanResponse response = taiKhoanMapper.toTaiKhoanResponse(taiKhoan);

        // Thiết lập URL điều hướng dựa trên vai trò
        if (taiKhoan.getRole() == RoleTaiKhoan.ADMIN) {
            response.setRedirectUrl("/Admin");
        } else {
            response.setRedirectUrl("/Home");
        }

        return response;
    }

}
