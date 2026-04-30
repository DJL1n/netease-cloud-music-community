package me.wjs.web.service;

import me.wjs.web.dto.IndexSwiperDTO;
import me.wjs.web.dto.QueryGuessYouLikeDTO;
import me.wjs.web.dto.QueryIndexBlockDTO;
import me.wjs.web.response.BaseResponse;

import java.util.List;

public interface IndexService {

    BaseResponse<List<IndexSwiperDTO>> queryIndexSwiper();

    BaseResponse<List<QueryIndexBlockDTO>> queryIndexBlock();

    BaseResponse<List<QueryGuessYouLikeDTO>> queryGuessYouLike();

}
