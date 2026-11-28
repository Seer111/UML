package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.SystemConfig;
import java.util.Optional;

public interface SystemConfigRepository extends BaseRepository<SystemConfig> {
    Optional<SystemConfig> findByConfigKey(String configKey);
}
