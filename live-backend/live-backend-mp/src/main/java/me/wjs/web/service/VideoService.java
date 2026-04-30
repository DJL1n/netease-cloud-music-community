package me.wjs.web.service;

import me.wjs.web.dto.MomentImageDTO;
import me.wjs.web.request.QueryVideoCoverRequest;
import me.wjs.web.response.BaseResponse;

import java.util.List;

public interface VideoService {


    BaseResponse<List<MomentImageDTO>> queryVideoCover(QueryVideoCoverRequest request);

}
