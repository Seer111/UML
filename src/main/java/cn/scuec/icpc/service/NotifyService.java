package cn.scuec.icpc.service;

import cn.scuec.icpc.entity.Notification;
import cn.scuec.icpc.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
@RequiredArgsConstructor
public class NotifyService {

    private final NotificationRepository repository;

    public void send(Long recipientId, String recipientName, String title, String content,
                     String type, String bizType, Long bizId) {
        if (recipientId == null) return;
        Notification n = new Notification();
        n.setRecipientId(recipientId);
        n.setRecipientName(recipientName);
        n.setTitle(title);
        n.setContent(content);
        n.setType(type == null ? "SYSTEM" : type);
        n.setBizType(bizType);
        n.setBizId(bizId);
        n.setReadFlag(false);
        repository.save(n);
    }

    public void sendAll(Collection<Long> memberIds, String title, String content,
                        String type, String bizType, Long bizId) {
        if (memberIds == null) return;
        for (Long id : memberIds) send(id, null, title, content, type, bizType, bizId);
    }
}
