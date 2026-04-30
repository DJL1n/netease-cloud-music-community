package me.wjs.web.service;

import me.wjs.web.dto.CommentDTO;
import me.wjs.web.request.GetCommentDetailRequest;
import me.wjs.web.request.PublishCommentRequest;
import me.wjs.web.request.DeleteCommentRequest;
import me.wjs.web.request.QueryMomentCommentRequest;
import me.wjs.web.response.BaseResponse;

import java.util.List;

public interface CommentService {


    BaseResponse<Long> publishComment(PublishCommentRequest request);

    BaseResponse deleteComment(DeleteCommentRequest request);

    BaseResponse<List<CommentDTO>> queryMomentComment(QueryMomentCommentRequest request);

    BaseResponse<CommentDTO> getCommentDetail(GetCommentDetailRequest request);

}
