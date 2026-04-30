package me.wjs.web.service;

import me.wjs.web.dto.ActivityDTO;
import me.wjs.web.request.JoinedActivityRequest;
import me.wjs.web.request.PageRequest;
import me.wjs.web.request.QueryActivityRequest;
import me.wjs.web.response.BaseResponse;

import java.util.List;

public interface ActivityService {

    BaseResponse<List<ActivityDTO>> queryActivity(QueryActivityRequest request);

    BaseResponse joinedActivity(JoinedActivityRequest request);

    BaseResponse<List<ActivityDTO>> queryJoinedActivity(PageRequest request);

}
