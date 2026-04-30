package me.wjs.web.dto;

import lombok.Data;

import java.util.List;

@Data
public class MusicRecommendDTO {

    private String id;

    private String title;

    private String artist;

    private String coverUrl;

    private List<String> tags;

    private List<String> scenes;

    private Integer score;

    private String mainText;

    private String subText;

    private String reasonTrace;

    private String modelVersion;
}
