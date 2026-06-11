package com.aurevita.api.security;

import com.aurevita.api.modules.user.repository.UserRepository;
import com.aurevita.api.modules.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + email));
        return new CustomUserDetails(
                user.getId(), user.getEmail(), user.getName(), user.getPassword(), user.getType(),
                user.getIdSeniorDirector(), user.getIdDirector(),
                user.getIdDistributor(), user.getIdRepresentant());
    }
}
