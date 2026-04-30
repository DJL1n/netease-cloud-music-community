package me.wjs.web.dao.mapper;

import me.wjs.dbo.TopicRelationDBO;

import java.util.List;

public interface TopicRelationMapper {

    void insertBatch(List<TopicRelationDBO> dboList);

}