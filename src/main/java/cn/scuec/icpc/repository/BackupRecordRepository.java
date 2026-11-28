package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.BackupRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BackupRecordRepository extends BaseRepository<BackupRecord> {
    List<BackupRecord> findTop20ByOrderByCreatedAtDesc();
}
