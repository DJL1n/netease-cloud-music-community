package me.wjs.web.request;

import lombok.Data;
import me.wjs.enums.EnumNotificationCategory;

import javax.validation.constraints.NotNull;

@Data
public class ClearNotificationCountRequest {

    @NotNull
    private EnumNotificationCategory category;

}
