package me.wjs.web.service;

import me.wjs.web.dto.LoginUserDTO;
import me.wjs.web.request.LoginRequest;

public interface LoginService {
    LoginUserDTO login(LoginRequest request) throws Exception;
}
