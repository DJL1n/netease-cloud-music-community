package me.wjs.web.service;

import me.wjs.web.dto.RepostUserDTO;
import me.wjs.web.request.QueryRepostUserRequest;
import me.wjs.web.request.RepostRequest;
import me.wjs.web.response.BaseResponse;

import java.util.List;

public interface RepostService {

    BaseResponse repost(RepostRequest request);

    BaseResponse<List<RepostUserDTO>> queryRepostUser(QueryRepostUserRequest request);
}
