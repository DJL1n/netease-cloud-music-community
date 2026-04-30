package me.wjs.web.dao.mapper;

import me.wjs.dbo.PrivateLetterDBO;

public interface PrivateLetterQueryMapper {
    PrivateLetterDBO selectByPrimaryKey(Long id);
}