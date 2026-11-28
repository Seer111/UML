package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.PositionAppointment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PositionAppointmentRepository extends BaseRepository<PositionAppointment> {
    List<PositionAppointment> findByMemberId(Long memberId);
}
