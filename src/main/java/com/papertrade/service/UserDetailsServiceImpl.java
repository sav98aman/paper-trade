package com.papertrade.service;
import com.papertrade.entity.UserAccount;
import com.papertrade.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
@Service @RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserAccountRepository repo;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAccount a = repo.findByUsername(username)
            .orElseThrow(()->new UsernameNotFoundException("User not found: "+username));
        return User.builder().username(a.getUsername()).password(a.getPasswordHash()).roles("USER").build();
    }
}
