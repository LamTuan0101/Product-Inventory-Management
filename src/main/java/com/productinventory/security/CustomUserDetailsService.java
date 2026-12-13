
package com.productinventory.security;

import com.productinventory.entity.SystemAccount;
import com.productinventory.repository.AccountRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final AccountRepository accountRepository;

    public CustomUserDetailsService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        SystemAccount account = accountRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Account not found"));

        if (!Boolean.TRUE.equals(account.getIsActive())) {
            throw new UsernameNotFoundException("Account is inactive");
        }

        return User.withUsername(account.getEmail())
                .password(account.getPassword())
                .roles(getRoleName(account.getRole()))
                .build();
    }

    private String getRoleName(Integer roleCode) {
        return switch (roleCode) {
            case 1 -> "ADMIN";
            case 2 -> "MANAGER";
            case 3 -> "ANALYST";
            case 4 -> "USER";
            default -> throw new IllegalArgumentException("Invalid role");
        };
    }
}
