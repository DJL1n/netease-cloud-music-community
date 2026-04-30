package me.wjs.web.dao.mapper;

import me.wjs.dbo.RegionProvinceDBO;

public interface RegionProvinceQueryMapper {
    RegionProvinceDBO selectByPrimaryKey(String id);
}