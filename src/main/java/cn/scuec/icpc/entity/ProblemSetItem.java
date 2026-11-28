package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "biz_problem_set_item", uniqueConstraints = @UniqueConstraint(
        name = "uk_set_problem", columnNames = {"problemSetId", "problemId"}))
public class ProblemSetItem extends BaseEntity {

    private Long problemSetId;

    private Long problemId;

    private Integer sortOrder = 0;
}
