package me.wjs.web.dto;

import lombok.Data;
import me.wjs.dbo.MomentVideoDBO;

@Data
public class MomentVideoDTO extends MomentVideoDBO {

    private Boolean hasCollected;

}
