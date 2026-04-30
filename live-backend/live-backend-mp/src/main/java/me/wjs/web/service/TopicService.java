package me.wjs.web.service;

import me.wjs.web.dto.TopicDTO;
import me.wjs.web.request.GetTopicDetailRequest;
import me.wjs.web.request.QueryTopicRequest;
import me.wjs.web.request.UpdateTopicCoverUrlRequest;
import me.wjs.web.response.BaseResponse;

import java.util.List;

public interface TopicService {

    BaseResponse<List<TopicDTO>> queryTopic(QueryTopicRequest request);

    BaseResponse<TopicDTO> getTopicDetail(GetTopicDetailRequest request);

    BaseResponse updateTopicCoverUrl(UpdateTopicCoverUrlRequest request);
}
