package backend.backend.repository;

import backend.backend.model.DanhGia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DanhGiaRepository  extends JpaRepository<DanhGia, Integer> {
}
