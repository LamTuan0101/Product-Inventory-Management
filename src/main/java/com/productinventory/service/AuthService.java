
package com.productinventory.service;

import com.productinventory.dto.request.LoginRequest;
import com.productinventory.dto.response.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}
