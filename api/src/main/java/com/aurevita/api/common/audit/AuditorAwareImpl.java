package com.aurevita.api.common.audit;

import com.aurevita.api.security.SecurityUtils;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component("auditorAwareImpl")
public class AuditorAwareImpl implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        String username = SecurityUtils.getCurrentUsername();
        return Optional.of(username != null ? username : "system");
    }
}
