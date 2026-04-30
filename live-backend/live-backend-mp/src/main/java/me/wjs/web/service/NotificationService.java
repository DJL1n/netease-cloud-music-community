package me.wjs.web.service;

import me.wjs.dbo.NotificationDBO;
import me.wjs.web.dto.AtNotificationDTO;
import me.wjs.web.dto.CommentNotificationDTO;
import me.wjs.web.request.ClearNotificationCountRequest;
import me.wjs.web.request.PageRequest;
import me.wjs.web.response.BaseResponse;

import java.util.List;

public interface NotificationService {

    void sendNotification(NotificationDBO notification);

    BaseResponse<List<AtNotificationDTO>> queryAtInfo(PageRequest request);

    BaseResponse clearNotificationCount(ClearNotificationCountRequest request);

    BaseResponse<List<CommentNotificationDTO>> queryCommentInfo(PageRequest request);

}
