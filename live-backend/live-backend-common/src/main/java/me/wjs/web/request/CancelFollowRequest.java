package me.wjs.web.request;

import lombok.Data;
import me.wjs.enums.EnumFollowTargetType;

import javax.validation.constraints.NotNull;

@Data
public class CancelFollowRequest {

    @NotNull
    private EnumFollowTargetType targetType;

    @NotNull
    private Long targetId;
}
