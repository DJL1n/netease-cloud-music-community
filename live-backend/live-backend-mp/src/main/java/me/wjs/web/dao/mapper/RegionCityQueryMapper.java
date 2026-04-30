package me.wjs.web.dao.mapper;

import me.wjs.dbo.RegionCityDBO;

import java.util.List;

public interface RegionCityQueryMapper {
    RegionCityDBO selectByPrimaryKey(String id);

    List<RegionCityDBO> queryAll();

}