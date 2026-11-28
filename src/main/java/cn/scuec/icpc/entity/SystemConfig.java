package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "sys_config", uniqueConstraints = @UniqueConstraint(name = "uk_config_key", columnNames = "configKey"))
public class SystemConfig extends BaseEntity {

    @Column(nullable = false, length = 80)
    private String configKey;

    @Column(length = 1000)
    private String configValue;

    @Column(length = 300)
    private String description;

    @Column(length = 50)
    private String category;
}
