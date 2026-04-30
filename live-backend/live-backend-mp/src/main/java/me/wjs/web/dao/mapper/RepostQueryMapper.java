package me.wjs.web.dao.mapper;

import me.wjs.dbo.RepostDBO;

public interface RepostQueryMapper {
    RepostDBO selectByPrimaryKey(Long id);
}