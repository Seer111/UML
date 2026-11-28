package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.Asset;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetRepository extends BaseRepository<Asset> {
    long countByStatus(String status);
}
