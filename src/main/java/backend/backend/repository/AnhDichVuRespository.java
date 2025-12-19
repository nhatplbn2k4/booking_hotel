package backend.backend.repository;

import backend.backend.model.AnhDichVu;
import backend.backend.model.AnhPhong;
import backend.backend.model.DichVu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnhDichVuRespository extends JpaRepository<AnhDichVu, Integer> {
    List<AnhDichVu> findByDichVu_MaDV(Integer id);
    List<AnhDichVu> deleteAllByDichVu_MaDV(Integer maDV);
}
