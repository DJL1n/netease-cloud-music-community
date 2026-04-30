package me.wjs.web.service;

import me.wjs.web.dto.MusicRecommendDTO;
import me.wjs.web.request.MusicRecommendRequest;
import me.wjs.web.request.QueryAiReasonRequest;
import me.wjs.web.response.BaseResponse;

import java.util.List;

public interface RecommendService {

    BaseResponse<List<MusicRecommendDTO>> queryMusicRecommend(MusicRecommendRequest request);

    BaseResponse<String> queryAiReason(QueryAiReasonRequest request);
}
