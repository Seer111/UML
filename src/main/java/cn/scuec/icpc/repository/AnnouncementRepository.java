package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.Announcement;
import java.util.List;

public interface AnnouncementRepository extends BaseRepository<Announcement> {
    List<Announcement> findByStatusOrderByPinnedDescPublishAtDesc(String status);
    List<Announcement> findByStatus(String status);
    long countByStatus(String status);
}
