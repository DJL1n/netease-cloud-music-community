package me.wjs.web.dto;

import lombok.Data;
import me.wjs.dbo.ActivityDBO;

@Data
public class ActivityDTO extends ActivityDBO {

    private Boolean hasJoined;
}
