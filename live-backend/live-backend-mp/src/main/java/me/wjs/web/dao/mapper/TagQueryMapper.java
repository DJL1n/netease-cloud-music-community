package me.wjs.web.dao.mapper;

import me.wjs.dbo.TagDBO;

public interface TagQueryMapper {
    TagDBO selectByPrimaryKey(Long id);
}