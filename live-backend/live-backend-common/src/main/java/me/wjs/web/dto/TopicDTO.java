package me.wjs.web.dto;

import lombok.Data;
import me.wjs.dbo.TopicDBO;

@Data
public class TopicDTO extends TopicDBO {

    private String createUserName;

    private String lastUpdateUserName;

    private Integer momentCount;

    private Integer userCount;

}
