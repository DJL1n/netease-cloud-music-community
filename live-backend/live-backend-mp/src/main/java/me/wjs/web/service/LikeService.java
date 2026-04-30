package me.wjs.web.service;

import me.wjs.web.dto.UserDTO;
import me.wjs.web.request.CancelLikeRequest;
import me.wjs.web.request.LikeRequest;
import me.wjs.web.request.QueryLikeUserRequest;
import me.wjs.web.response.BaseResponse;

import java.util.List;

public interface LikeService {


    void like(LikeRequest request);

    void cancelLike(CancelLikeRequest request);

    BaseResponse<List<UserDTO>> queryLikeUser(QueryLikeUserRequest request);

}
