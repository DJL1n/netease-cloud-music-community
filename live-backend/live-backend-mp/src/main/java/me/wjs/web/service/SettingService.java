package me.wjs.web.service;

import me.wjs.web.dto.RegionCityDTO;
import me.wjs.web.request.AddFeedbackRequest;
import me.wjs.web.response.BaseResponse;

import java.util.List;

public interface SettingService {

    BaseResponse addFeedback(AddFeedbackRequest request);

    BaseResponse<List<RegionCityDTO>> queryCity();

}
