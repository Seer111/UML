package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.XcpcRanking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface XcpcRankingRepository extends BaseRepository<XcpcRanking> {
    List<XcpcRanking> findBySeasonOrderByOverallRankAsc(String season);
}
