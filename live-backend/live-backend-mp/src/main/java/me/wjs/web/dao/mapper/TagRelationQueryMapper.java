package me.wjs.web.dao.mapper;

import me.wjs.dbo.TagRelationDBO;

public interface TagRelationQueryMapper {
    TagRelationDBO selectByPrimaryKey(Long id);
}