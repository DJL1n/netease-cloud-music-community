package me.wjs.web.dto;

import lombok.Data;

@Data
public class QueryIndexBlockDTO {

    /**
     * nav/hot/community
     */
    private String blockType;

    private String id;

    private String name;

    private String icon;

    private String color;

    private String title;

    private String desc;

    private String userName;

    private Integer likes;

    private String coverUrl;

    private String url;

    private String openType;

    private Integer sort;
}
