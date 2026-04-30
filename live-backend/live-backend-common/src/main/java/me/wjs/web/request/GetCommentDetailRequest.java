package me.wjs.web.request;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class GetCommentDetailRequest {

    @NotNull
    private Long commentId;

}
