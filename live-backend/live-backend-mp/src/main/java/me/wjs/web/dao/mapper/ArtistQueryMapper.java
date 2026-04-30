package me.wjs.web.dao.mapper;

import me.wjs.dbo.ArtistDBO;

public interface ArtistQueryMapper {
    ArtistDBO selectByPrimaryKey(Long id);

    ArtistDBO getByRandomKey(String randomKey);

}