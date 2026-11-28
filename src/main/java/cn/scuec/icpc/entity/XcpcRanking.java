package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "biz_xcpc_ranking")
public class XcpcRanking extends BaseEntity {

    @Column(nullable = false, length = 20)
    private String season;

    private Long teamId;

    @Column(length = 50)
    private String teamName;

    private Integer icpcRank1;

    private Integer icpcRank2;

    /** 两场 ICPC 网络预选赛交叉排序结果 */
    private Integer icpcCrossRank;

    private Integer ccpcRank;

    /** 结合三场网络赛与暑假集训表现后的队伍内部排序 */
    private Integer overallRank;

    @Column(length = 80)
    private String selectedStation;

    @Column(length = 500)
    private String note;
}
