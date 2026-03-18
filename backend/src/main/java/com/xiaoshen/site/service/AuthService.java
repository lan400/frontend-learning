package com.xiaoshen.site.service;

import com.xiaoshen.site.dto.AuthDtos;
import com.xiaoshen.site.entity.RoleType;
import com.xiaoshen.site.entity.UserAccount;
import com.xiaoshen.site.entity.UserStatus;
import com.xiaoshen.site.exception.AppException;
import com.xiaoshen.site.repository.UserAccountRepository;
import com.xiaoshen.site.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final DtoMapperService dtoMapperService;
    private final UserService userService;

    public AuthService(UserAccountRepository userAccountRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       DtoMapperService dtoMapperService,
                       UserService userService) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.dtoMapperService = dtoMapperService;
        this.userService = userService;
    }

    @Transactional
    public AuthDtos.AuthPayload register(AuthDtos.RegisterRequest request) {
        if (userAccountRepository.existsByUsername(request.username().trim())) {
            throw new AppException(HttpStatus.BAD_REQUEST, "用户名已存在");
        }

        UserAccount userAccount = new UserAccount();
        userAccount.setUsername(request.username().trim());
        userAccount.setNickname(request.nickname().trim());
        userAccount.setPassword(passwordEncoder.encode(request.password()));
        userAccount.setRole(RoleType.USER);
        userAccount.setStatus(UserStatus.ACTIVE);
        userAccountRepository.save(userAccount);

        return buildAuthPayload(userAccount);
    }

    @Transactional(readOnly = true)
    public AuthDtos.AuthPayload login(AuthDtos.LoginRequest request) {
        UserAccount userAccount = userAccountRepository.findByUsername(request.username().trim())
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, "用户名或密码错误"));

        if (!passwordEncoder.matches(request.password(), userAccount.getPassword())) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }

        if (userAccount.getStatus() == UserStatus.BLOCKED) {
            throw new AppException(HttpStatus.FORBIDDEN, "账号已被封禁");
        }

        return buildAuthPayload(userAccount);
    }

    @Transactional(readOnly = true)
    public com.xiaoshen.site.dto.UserDtos.UserResponse me() {
        return dtoMapperService.toUserResponse(userService.getCurrentUser());
    }

    private AuthDtos.AuthPayload buildAuthPayload(UserAccount userAccount) {
        UserDetails userDetails = User.builder()
                .username(userAccount.getUsername())
                .password(userAccount.getPassword())
                .roles(userAccount.getRole().name())
                .build();
        String token = jwtService.generateToken(userDetails);
        return new AuthDtos.AuthPayload(token, dtoMapperService.toUserResponse(userAccount));
    }
}

