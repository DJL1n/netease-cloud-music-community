package me.wjs.web.request;

import lombok.Data;

import java.util.List;

@Data
public class QueryAiReasonRequest {

    private String title;

    private String artist;

    private String scene;

    private List<String> tags;

    private List<String> likedTags;
}
