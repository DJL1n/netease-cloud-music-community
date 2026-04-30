package me.wjs.web.dao.mapper;

import me.wjs.dbo.TopicDBO;

import java.util.List;

public interface TopicMapper {
    int deleteByPrimaryKey(Long id);

    int insert(TopicDBO record);

    int insertSelective(TopicDBO record);

    int updateByPrimaryKeySelective(TopicDBO record);

    int updateByPrimaryKey(TopicDBO record);

    void insertBatch(List<TopicDBO> dboList);

}