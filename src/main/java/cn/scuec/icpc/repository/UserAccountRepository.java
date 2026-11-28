package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.UserAccount;
import cn.scuec.icpc.security.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long>, JpaSpecificationExecutor<UserAccount> {
    Optional<UserAccount> findByUsername(String username);
    boolean existsByUsername(String username);
    long countByRole(Role role);
    long countByStatus(String status);
    List<UserAccount> findByMemberId(Long memberId);
}
