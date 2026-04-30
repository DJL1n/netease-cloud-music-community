package me.wjs.web.dao.mapper;

import me.wjs.dbo.FeedbackDBO;

public interface FeedbackQueryMapper {
    FeedbackDBO selectByPrimaryKey(Long id);
}