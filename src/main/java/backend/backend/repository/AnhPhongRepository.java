package backend.backend.repository;

import backend.backend.model.AnhDichVu;
import backend.backend.model.AnhPhong;
import backend.backend.model.Phong;
import org.mapstruct.Mapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnhPhongRepository extends JpaRepository<AnhPhong, Integer> {
    List<AnhPhong> findByPhong_Id(Integer id);
    List<AnhPhong> deleteAllByPhong_Id(Integer id);
}
