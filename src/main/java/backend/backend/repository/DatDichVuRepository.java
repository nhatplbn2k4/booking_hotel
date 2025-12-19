package backend.backend.repository;

import backend.backend.model.DatDichVu;
import backend.backend.model.DatPhong;
import backend.backend.service.DatDichVuService;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository

public interface DatDichVuRepository extends JpaRepository<DatDichVu, Integer> {
    List<DatDichVu> findByDatPhong(DatPhong datPhong);

    @Transactional
    @Modifying
    @Query("DELETE FROM DatDichVu ddv WHERE ddv.datPhong.maDP = :maDP")
    void deleteByMaDP(@Param("maDP") Integer maDP);
    Optional<DatDichVu> findByDichVu_MaDVAndDatPhong_MaDP(Integer maDV, Integer maDP);
}
