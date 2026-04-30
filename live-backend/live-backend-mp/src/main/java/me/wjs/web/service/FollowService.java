package me.wjs.web.service;

import me.wjs.web.dto.FriendCountDTO;
import me.wjs.web.dto.UserDTO;
import me.wjs.web.request.CancelFollowRequest;
import me.wjs.web.request.FollowRequest;
import me.wjs.web.request.QueryFriendRequest;
import me.wjs.web.response.BaseResponse;

import java.util.List;

public interface FollowService {

    void follow(FollowRequest request);

    void cancelFollow(CancelFollowRequest request);

    BaseResponse<List<UserDTO>> queryFriend(QueryFriendRequest request);

    BaseResponse<FriendCountDTO> countFriend();

}

