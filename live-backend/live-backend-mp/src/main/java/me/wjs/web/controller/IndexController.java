package me.wjs.web.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import me.wjs.web.dto.IndexSwiperDTO;
import me.wjs.web.dto.QueryGuessYouLikeDTO;
import me.wjs.web.dto.QueryIndexBlockDTO;
import me.wjs.web.response.BaseResponse;
import me.wjs.web.service.ActivityService;
import me.wjs.web.service.IndexService;
import me.wjs.web.service.MomentService;
import me.wjs.web.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(description = "首页")
@RestController
@RequestMapping("/index")
public class IndexController {

    @Autowired
    private MomentService momentService;

    @Autowired
    private IndexService indexService;

    @Autowired
    private ActivityService activityService;

    @Autowired
    private UserService userService;

    @ApiOperation(value = "查询首页轮播图")
    @PostMapping(value = "/queryIndexSwiper")
    public BaseResponse<List<IndexSwiperDTO>> queryIndexSwiper() {
        return indexService.queryIndexSwiper();
    }

    @ApiOperation(value = "查询首页板块")
    @PostMapping(value = "/queryIndexBlock")
    public BaseResponse<List<QueryIndexBlockDTO>> queryIndexBlock() {
        return indexService.queryIndexBlock();
    }

    @ApiOperation(value = "查询首页板块")
    @PostMapping(value = "/queryGuessYouLike")
    public BaseResponse<List<QueryGuessYouLikeDTO>> queryGuessYouLike() {
        return indexService.queryGuessYouLike();
    }

}
