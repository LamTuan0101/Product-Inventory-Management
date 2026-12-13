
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
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final AccountRepository accountRepository;
    private final JwtService jwtService;

    public AuthServiceImpl(
            AccountRepository accountRepository,
            JwtService jwtService) {
        this.accountRepository = accountRepository;
        this.jwtService = jwtService;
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

        if (account.getPassword() == null
                || !account.getPassword().equals(request.getPassword())) {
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

        String token = jwtService.generateToken(
                account.getAccountId(),
                account.getEmail(),
                role
        );

        return new LoginResponse(token, role.name().toLowerCase(java.util.Locale.ROOT));
    }
}
