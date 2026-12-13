package com.productinventory;

import com.productinventory.dto.request.LoginRequest;
import com.productinventory.dto.response.LoginResponse;
import com.productinventory.entity.SystemAccount;
import com.productinventory.enums.ErrorCode;
import com.productinventory.enums.Role;
import com.productinventory.exception.AppException;
import com.productinventory.repository.AccountRepository;
import com.productinventory.security.JwtService;
import com.productinventory.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private AccountRepository accountRepository;
    private JwtService jwtService;
    private PasswordEncoder passwordEncoder;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        accountRepository = mock(AccountRepository.class);
        jwtService = mock(JwtService.class);
        passwordEncoder = new BCryptPasswordEncoder();
        authService = new AuthServiceImpl(accountRepository, jwtService, passwordEncoder);

        when(jwtService.generateToken(any(), anyString(), any())).thenReturn("jwt-token");
    }

    private SystemAccount account(String email, String password, int role, boolean active) {
        SystemAccount account = new SystemAccount();
        account.setAccountId(1);
        account.setUsername("user");
        account.setEmail(email);
        account.setPassword(password);
        account.setRole(role);
        account.setIsActive(active);
        when(accountRepository.findByEmail(email)).thenReturn(Optional.of(account));
        return account;
    }

    private LoginRequest request(String email, String password) {
        LoginRequest request = new LoginRequest();
        request.setEmail(email);
        request.setPassword(password);
        return request;
    }

    @Test
    void adminLoginReturnsTokenAndLowercaseRole() {
        account("admin@system.com", "admin123", 1, true);

        LoginResponse response = authService.login(request("admin@system.com", "admin123"));

        assertEquals("jwt-token", response.getToken());
        assertEquals("admin", response.getRole());
    }

    @Test
    void plainTextPasswordIsUpgradedToBcryptAfterSuccessfulLogin() {
        SystemAccount account = account("manager@system.com", "manager123", 2, true);

        authService.login(request("manager@system.com", "manager123"));

        assertTrue(account.getPassword().startsWith("$2"));
        assertNotEquals("manager123", account.getPassword());
        verify(accountRepository).save(account);
    }

    @Test
    void bcryptPasswordIsAcceptedAndNotRehashed() {
        String hash = passwordEncoder.encode("analyst123");
        SystemAccount account = account("analyst@system.com", hash, 3, true);

        LoginResponse response = authService.login(request("analyst@system.com", "analyst123"));

        assertEquals("analyst", response.getRole());
        assertEquals(hash, account.getPassword());
        verify(accountRepository, never()).save(any());
    }

    @Test
    void wrongPasswordIsRejectedWith401Code() {
        account("manager@system.com", "manager123", 2, true);

        AppException ex = assertThrows(AppException.class,
                () -> authService.login(request("manager@system.com", "wrong")));

        assertEquals(ErrorCode.AUTHENTICATION_ERROR, ex.getErrorCode());
    }

    @Test
    void wrongPasswordAgainstBcryptHashIsRejected() {
        String hash = passwordEncoder.encode("analyst123");
        account("analyst@system.com", hash, 3, true);

        AppException ex = assertThrows(AppException.class,
                () -> authService.login(request("analyst@system.com", "nope")));

        assertEquals(ErrorCode.AUTHENTICATION_ERROR, ex.getErrorCode());
    }

    @Test
    void unknownEmailIsRejected() {
        when(accountRepository.findByEmail("ghost@system.com")).thenReturn(Optional.empty());

        AppException ex = assertThrows(AppException.class,
                () -> authService.login(request("ghost@system.com", "x")));

        assertEquals(ErrorCode.AUTHENTICATION_ERROR, ex.getErrorCode());
    }

    @Test
    void inactiveAccountIsRejected() {
        account("blocked@system.com", "nopass", 2, false);

        AppException ex = assertThrows(AppException.class,
                () -> authService.login(request("blocked@system.com", "nopass")));

        assertEquals(ErrorCode.AUTHENTICATION_ERROR, ex.getErrorCode());
    }

    @Test
    void userRoleGetsNoToken() {
        account("user1@system.com", "user123", Role.USER.getCode(), true);

        AppException ex = assertThrows(AppException.class,
                () -> authService.login(request("user1@system.com", "user123")));

        assertEquals(ErrorCode.NOT_AUTHORIZED, ex.getErrorCode());
        verify(jwtService, never()).generateToken(any(), anyString(), any());
    }
}
