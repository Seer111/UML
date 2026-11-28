package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.time.LocalDate;

public interface AttendanceRepository extends BaseRepository<Attendance> {
    List<Attendance> findByMemberIdOrderByAttendDateDesc(Long memberId);
    long countByStatus(String status);
    long countByMemberIdAndStatus(Long memberId, String status);
    long countByMemberId(Long memberId);
    List<Attendance> findByAttendDateBetween(LocalDate start, LocalDate end);
}
