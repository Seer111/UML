package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DepartmentRepository extends BaseRepository<Department> {
    List<Department> findAllByOrderBySortOrderAsc();
}
