package me.wjs.web.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import me.wjs.web.dto.MusicRecommendDTO;
import me.wjs.web.request.MusicRecommendRequest;
import me.wjs.web.request.QueryAiReasonRequest;
import me.wjs.web.response.BaseResponse;
import me.wjs.web.service.RecommendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@Api(description = "音乐推荐")
@RestController
@RequestMapping("/recommend")
public class RecommendController {

    @Autowired
    private RecommendService recommendService;

    @ApiOperation(value = "查询音乐社区自动推荐")
    @PostMapping(value = "/queryMusicRecommend")
    public BaseResponse<List<MusicRecommendDTO>> queryMusicRecommend(@Valid @RequestBody MusicRecommendRequest request) {
        return recommendService.queryMusicRecommend(request);
    }

    @ApiOperation(value = "查询 AI 推荐理由")
    @PostMapping(value = "/queryAiReason")
    public BaseResponse<String> queryAiReason(@Valid @RequestBody QueryAiReasonRequest request) {
        return recommendService.queryAiReason(request);
    }
}
