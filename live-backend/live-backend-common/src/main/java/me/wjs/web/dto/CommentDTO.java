package me.wjs.web.dto;

import lombok.Data;
import me.wjs.dbo.CommentDBO;

@Data
public class CommentDTO extends CommentDBO {

    private String userName;

    private String userAvatarUrl;

    private Boolean hasLiked;

    private Boolean hasFollowed;

    private Integer replyCount;

    private CommentDTO replyToComment;


}
