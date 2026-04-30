package me.wjs.web.dao.mapper;

import me.wjs.dbo.ShareDBO;

public interface ShareQueryMapper {
    ShareDBO selectByPrimaryKey(Long id);
}