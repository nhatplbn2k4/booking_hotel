package backend.backend.repository;

import backend.backend.enums.TrangThaiDatPhong;
import backend.backend.model.DatPhong;
import backend.backend.model.KhachHang;
import backend.backend.model.Phong;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PhongRepository extends JpaRepository<Phong, Integer> {

    List<Phong> findByLoaiPhong(String type);
    Optional<Phong> findByKhachSan_MaKS(Integer maKS);
}
