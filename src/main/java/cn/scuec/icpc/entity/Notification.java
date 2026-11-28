package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "biz_notification", indexes = {
        @Index(name = "idx_notif_recipient", columnList = "recipientId"),
        @Index(name = "idx_notif_read", columnList = "readFlag")
})
public class Notification extends BaseEntity {

    private Long recipientId;

    @Column(length = 50)
    private String recipientName;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 1000)
    private String content;

    /** TODO / APPROVAL / TRAINING / CONTEST / WARNING / SYSTEM */
    @Column(length = 20)
    private String type = "SYSTEM";

    @Column(length = 50)
    private String bizType;

    private Long bizId;

    private Boolean readFlag = false;

    private LocalDateTime readAt;
}
