package me.wjs.web.dao.mapper;

import me.wjs.dbo.VenueDBO;

public interface VenueQueryMapper {
    VenueDBO selectByPrimaryKey(Long id);
}