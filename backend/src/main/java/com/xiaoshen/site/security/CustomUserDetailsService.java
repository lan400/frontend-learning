package com.xiaoshen.site.security;

import com.xiaoshen.site.entity.UserAccount;
import com.xiaoshen.site.entity.UserStatus;
import com.xiaoshen.site.exception.AppException;
import com.xiaoshen.site.repository.UserAccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserAccountRepository userAccountRepository;

    public CustomUserDetailsService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAccount userAccount = userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在"));

        if (userAccount.getStatus() == UserStatus.BLOCKED) {
            throw new AppException(HttpStatus.FORBIDDEN, "账号已被封禁");
        }

        return User.builder()
                .username(userAccount.getUsername())
                .password(userAccount.getPassword())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + userAccount.getRole().name())))
                .build();
    }
}

