package me.wjs.web.dao.mapper;

import me.wjs.dbo.FeedbackDBO;

public interface FeedbackMapper {
    int deleteByPrimaryKey(Long id);

    int insert(FeedbackDBO record);

    int insertSelective(FeedbackDBO record);
    int updateByPrimaryKeySelective(FeedbackDBO record);

    int updateByPrimaryKey(FeedbackDBO record);
}