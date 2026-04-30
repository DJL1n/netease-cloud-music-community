package me.wjs.web.service;

import me.wjs.web.dto.MomentDTO;
import me.wjs.web.request.CancelCollectRequest;
import me.wjs.web.request.CollectRequest;
import me.wjs.web.request.PageRequest;
import me.wjs.web.response.BaseResponse;

import java.util.List;

public interface CollectService {


    void collect(CollectRequest request);

    void cancelCollect(CancelCollectRequest request);

    BaseResponse<List<MomentDTO>> queryCollectVideo(PageRequest request);

}
