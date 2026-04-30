package me.wjs.web.dto;

import lombok.Data;
import me.wjs.dbo.NotificationDBO;

@Data
public class AtNotificationDTO extends NotificationDBO {

    private MomentDTO moment;
}
