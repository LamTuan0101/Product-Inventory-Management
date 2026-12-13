package com.productinventory.service.impl;

import com.productinventory.dto.request.LoginRequest;
import com.productinventory.dto.response.LoginResponse;
import com.productinventory.entity.SystemAccount;
import com.productinventory.enums.ErrorCode;
import com.productinventory.enums.Role;
import com.productinventory.exception.AppException;
import com.productinventory.repository.AccountRepository;
import com.productinventory.security.JwtService;
import com.productinventory.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthServiceImpl implements AuthService {

    private final AccountRepository accountRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(
            AccountRepository accountRepository,
            JwtService jwtService,
            PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public LoginResponse login(LoginRequest request) {

        SystemAccount account = accountRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException(
                        ErrorCode.AUTHENTICATION_ERROR,
                        "Invalid email or password"
                ));

        if (!Boolean.TRUE.equals(account.getIsActive())) {
            throw new AppException(
                    ErrorCode.AUTHENTICATION_ERROR,
                    "Account is inactive"
            );
        }

        String stored = account.getPassword();
        boolean hashed = isBcryptHash(stored);

        if (!passwordMatches(request.getPassword(), stored, hashed)) {
            throw new AppException(
                    ErrorCode.AUTHENTICATION_ERROR,
                    "Invalid email or password"
            );
        }

        Role role;

        try {
            role = Role.fromCode(account.getRole());
        } catch (IllegalArgumentException ex) {
            throw new AppException(
                    ErrorCode.AUTHENTICATION_ERROR,
                    "Invalid account role"
            );
        }

        if (role == Role.USER) {
            throw new AppException(
                    ErrorCode.NOT_AUTHORIZED,
                    "USER role is not allowed to receive a token"
            );
        }

        if (!hashed) {
            account.setPassword(passwordEncoder.encode(request.getPassword()));
            accountRepository.save(account);
        }

        String token = jwtService.generateToken(
                account.getAccountId(),
                account.getEmail(),
                role
        );

        return new LoginResponse(token, role.name().toLowerCase(Locale.ROOT));
    }

    private boolean passwordMatches(String raw, String stored, boolean hashed) {
        if (stored == null || raw == null) {
            return false;
        }

        return hashed ? passwordEncoder.matches(raw, stored) : stored.equals(raw);
    }

    private boolean isBcryptHash(String value) {
        return value != null
                && (value.startsWith("$2a$")
                || value.startsWith("$2b$")
                || value.startsWith("$2y$"));
    }
}
