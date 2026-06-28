package com.examagent.user.service;

import com.examagent.common.exception.ConflictException;
import com.examagent.common.exception.ResourceNotFoundException;
import com.examagent.common.exception.UnauthorizedException;
import com.examagent.common.security.AuthenticatedUser;
import com.examagent.common.security.JwtTokenProvider;
import com.examagent.user.dto.LoginRequest;
import com.examagent.user.dto.RegisterRequest;
import com.examagent.user.entity.Role;
import com.examagent.user.entity.UserAccount;
import com.examagent.user.entity.UserRole;
import com.examagent.user.entity.UserStatus;
import com.examagent.user.repository.RoleRepository;
import com.examagent.user.repository.UserAccountRepository;
import com.examagent.user.repository.UserRoleRepository;
import com.examagent.user.vo.AuthTokenResponse;
import com.examagent.user.vo.UserProfileResponse;
import java.util.List;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final String DEFAULT_ROLE_CODE = "ROLE_USER";

    private final UserAccountRepository userAccountRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserAccountRepository userAccountRepository,
                       RoleRepository roleRepository,
                       UserRoleRepository userRoleRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider jwtTokenProvider) {
        this.userAccountRepository = userAccountRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional
    public AuthTokenResponse register(RegisterRequest request) {
        if (userAccountRepository.existsByUsername(request.username())) {
            throw new ConflictException("user", "Username already exists: " + request.username());
        }
        if (userAccountRepository.existsByEmail(request.email())) {
            throw new ConflictException("user", "Email already exists: " + request.email());
        }

        Role role = roleRepository.findByCode(DEFAULT_ROLE_CODE)
                .orElseThrow(() -> new ResourceNotFoundException("security", "Default role not found: " + DEFAULT_ROLE_CODE));

        UserAccount userAccount = new UserAccount();
        userAccount.setUsername(request.username());
        userAccount.setEmail(request.email());
        userAccount.setDisplayName(request.displayName());
        userAccount.setPasswordHash(passwordEncoder.encode(request.password()));
        userAccount.setStatus(UserStatus.ACTIVE);
        userAccountRepository.save(userAccount);

        UserRole userRole = new UserRole();
        userRole.setUser(userAccount);
        userRole.setRole(role);
        userRole.setPrimaryRole(true);
        userRoleRepository.save(userRole);

        List<String> roles = List.of(role.getCode());
        String token = jwtTokenProvider.generateToken(userAccount.getId(), userAccount.getUsername(), roles);
        return new AuthTokenResponse(
                token,
                "Bearer",
                jwtTokenProvider.accessTokenMetadata().expiresInSeconds(),
                toProfileResponse(userAccount, roles)
        );
    }

    public AuthTokenResponse login(LoginRequest request) {
        String username = resolveUsername(request.usernameOrEmail());
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, request.password())
            );
            AuthenticatedUser authenticatedUser = (AuthenticatedUser) authentication.getPrincipal();
            String token = jwtTokenProvider.generateToken(
                    authenticatedUser.id(),
                    authenticatedUser.username(),
                    authenticatedUser.roles()
            );
            UserAccount userAccount = userAccountRepository.findById(authenticatedUser.id())
                    .orElseThrow(() -> new ResourceNotFoundException("user", "User not found: " + authenticatedUser.id()));
            return new AuthTokenResponse(
                    token,
                    "Bearer",
                    jwtTokenProvider.accessTokenMetadata().expiresInSeconds(),
                    toProfileResponse(userAccount, authenticatedUser.roles())
            );
        } catch (AuthenticationException exception) {
            throw new UnauthorizedException("auth", "Invalid username/email or password");
        }
    }

    private String resolveUsername(String usernameOrEmail) {
        return userAccountRepository.findByEmail(usernameOrEmail)
                .map(UserAccount::getUsername)
                .orElse(usernameOrEmail);
    }

    public UserProfileResponse getProfile(Long userId) {
        UserAccount userAccount = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("user", "User not found: " + userId));
        List<String> roles = userRoleRepository.findRoleCodesByUserId(userId);
        return toProfileResponse(userAccount, roles);
    }

    private UserProfileResponse toProfileResponse(UserAccount userAccount, List<String> roles) {
        return new UserProfileResponse(
                userAccount.getId(),
                userAccount.getUsername(),
                userAccount.getEmail(),
                userAccount.getDisplayName(),
                userAccount.getStatus().name(),
                roles,
                userAccount.getCreatedAt(),
                userAccount.getUpdatedAt()
        );
    }
}
