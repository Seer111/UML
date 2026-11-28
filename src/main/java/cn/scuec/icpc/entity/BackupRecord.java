package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "sys_backup_record")
public class BackupRecord extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String fileName;

    @Column(length = 300)
    private String filePath;

    private Long sizeBytes;

    /** SUCCESS / FAILED / RUNNING */
    @Column(length = 20)
    private String status = "SUCCESS";

    @Column(length = 50)
    private String operator;

    @Column(length = 500)
    private String note;
}
