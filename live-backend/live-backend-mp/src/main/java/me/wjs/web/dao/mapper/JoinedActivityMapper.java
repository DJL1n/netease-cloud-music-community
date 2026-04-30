package me.wjs.web.dao.mapper;

import me.wjs.dbo.JoinedActivityDBO;

public interface JoinedActivityMapper {

    int insertSelective(JoinedActivityDBO record);

    int updateByPrimaryKeySelective(JoinedActivityDBO record);

    void delete(JoinedActivityDBO dbo);

}