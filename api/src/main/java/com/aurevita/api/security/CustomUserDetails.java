package com.aurevita.api.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class CustomUserDetails implements UserDetails {

    private final Long id;
    private final String email;
    private final String name;
    private final String password;
    private final String type;
    private final Long idSeniorDirector;
    private final Long idDirector;
    private final Long idDistributor;
    private final Long idRepresentant;
    private final Collection<? extends GrantedAuthority> authorities;

    public CustomUserDetails(Long id, String email, String name, String password, String type,
                             Long idSeniorDirector, Long idDirector,
                             Long idDistributor, Long idRepresentant) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.password = password;
        this.type = type;
        this.idSeniorDirector = idSeniorDirector;
        this.idDirector = idDirector;
        this.idDistributor = idDistributor;
        this.idRepresentant = idRepresentant;
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + type));
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}
