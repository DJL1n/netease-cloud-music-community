package me.wjs.web.dao.mapper;

import me.wjs.dbo.ShareDBO;

public interface ShareMapper {

    int insertSelective(ShareDBO record);
}