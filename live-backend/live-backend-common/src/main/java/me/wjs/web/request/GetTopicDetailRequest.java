package me.wjs.web.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class GetTopicDetailRequest {

    @NotBlank
    private String name;
}
