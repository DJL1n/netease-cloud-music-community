package me.wjs.web.dto;

import lombok.Data;
import me.wjs.dbo.UserDBO;

@Data
public class UserDTO extends UserDBO {

    private Boolean hasFollowed;
}
