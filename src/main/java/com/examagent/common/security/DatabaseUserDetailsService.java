package com.examagent.common.security;

import com.examagent.user.entity.UserAccount;
import com.examagent.user.repository.UserAccountRepository;
import com.examagent.user.repository.UserRoleRepository;
import java.util.List;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final UserAccountRepository userAccountRepository;
    private final UserRoleRepository userRoleRepository;

    public DatabaseUserDetailsService(UserAccountRepository userAccountRepository,
                                      UserRoleRepository userRoleRepository) {
        this.userAccountRepository = userAccountRepository;
        this.userRoleRepository = userRoleRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        UserAccount userAccount = userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        List<String> roles = userRoleRepository.findRoleCodesByUserId(userAccount.getId());
        return AuthenticatedUser.from(userAccount, roles);
    }
}
