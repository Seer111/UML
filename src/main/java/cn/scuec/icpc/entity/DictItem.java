package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "sys_dict_item", indexes = @Index(name = "idx_dict_type", columnList = "type"))
public class DictItem extends BaseEntity {

    @Column(nullable = false, length = 50)
    private String type;

    @Column(nullable = false, length = 100)
    private String label;

    @Column(nullable = false, length = 100)
    private String value;

    private Integer sortOrder = 0;

    private Boolean enabled = true;

    @Column(length = 300)
    private String remark;
}
