package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "sys_operation_log", indexes = {
        @Index(name = "idx_log_created", columnList = "createdAt"),
        @Index(name = "idx_log_operator", columnList = "operator")
})
public class OperationLog extends BaseEntity {

    @Column(length = 50)
    private String operator;

    @Column(length = 50)
    private String module;

    @Column(length = 50)
    private String action;

    @Column(length = 300)
    private String target;

    @Column(length = 1000)
    private String detail;

    @Column(length = 64)
    private String ip;

    private Integer httpStatus;

    private Long elapsedMs;
}
