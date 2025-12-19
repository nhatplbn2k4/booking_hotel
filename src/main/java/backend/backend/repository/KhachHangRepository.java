package backend.backend.repository;

import backend.backend.model.KhachHang;
import backend.backend.model.TaiKhoan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface KhachHangRepository extends JpaRepository<KhachHang, Integer> {
    Optional<KhachHang> findByTaiKhoan(TaiKhoan taiKhoan);
    Optional<KhachHang> findByMaKH(Integer maKH);
    Optional<KhachHang> findByTaiKhoan_MaTK(Integer maTK);
}
