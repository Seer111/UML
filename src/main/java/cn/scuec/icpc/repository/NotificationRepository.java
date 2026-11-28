package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends BaseRepository<Notification> {
    List<Notification> findByRecipientIdOrderByCreatedAtDesc(Long recipientId);
    long countByRecipientIdAndReadFlagFalse(Long recipientId);
    List<Notification> findByRecipientIdAndReadFlagFalse(Long recipientId);
}
