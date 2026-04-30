package me.wjs.web.request;

import lombok.Data;
import me.wjs.enums.EnumCollectTargetType;

import javax.validation.constraints.NotNull;

@Data
public class CollectRequest {

    @NotNull
    private EnumCollectTargetType targetType;

    @NotNull
    private Long targetId;
}
