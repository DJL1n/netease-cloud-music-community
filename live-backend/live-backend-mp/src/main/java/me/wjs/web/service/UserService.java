package me.wjs.web.service;

import me.wjs.web.dto.UserDTO;
import me.wjs.web.request.GetUserInfoRequest;
import me.wjs.web.request.UpdateUserInfoRequest;
import me.wjs.web.response.BaseResponse;

public interface UserService {

    BaseResponse<UserDTO> getUserInfo(GetUserInfoRequest request);

    BaseResponse updateUserInfo(UpdateUserInfoRequest request);
}
