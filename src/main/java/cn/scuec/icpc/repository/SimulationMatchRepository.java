package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.SimulationMatch;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.time.LocalDate;

public interface SimulationMatchRepository extends BaseRepository<SimulationMatch> {
    List<SimulationMatch> findByTeamId(Long teamId);
    List<SimulationMatch> findByMatchDateBetween(LocalDate start, LocalDate end);
    long countByMatchDateBetween(LocalDate start, LocalDate end);
}
