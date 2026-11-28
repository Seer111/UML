package cn.scuec.icpc.common;

import cn.scuec.icpc.security.UserContext;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component("auditorProvider")
public class AuditorProvider implements AuditorAware<String> {
    @Override
    public Optional<String> getCurrentAuditor() {
        return Optional.ofNullable(UserContext.getUsername()).or(() -> Optional.of("system"));
    }
}
