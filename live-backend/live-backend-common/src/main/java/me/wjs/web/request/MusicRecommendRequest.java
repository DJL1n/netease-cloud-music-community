package me.wjs.web.request;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.List;

@Data
public class MusicRecommendRequest {

    private String scene;

    private List<String> likedTags;

    private List<String> preferredScenes;

    private List<String> preferredArtists;

    @Min(1)
    @Max(10)
    private Integer size;
}
