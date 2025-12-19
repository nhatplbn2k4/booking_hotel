package backend.backend.repository;

import backend.backend.model.KhachSan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KhachSanRepository extends JpaRepository<KhachSan,Integer> {
}
