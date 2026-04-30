package me.wjs.web.service.impl;

import lombok.extern.slf4j.Slf4j;
import me.wjs.constant.RedisKey;
import me.wjs.web.dto.IndexSwiperDTO;
import me.wjs.web.dto.MusicRecommendDTO;
import me.wjs.web.request.MusicRecommendRequest;
import me.wjs.web.response.BaseResponse;
import me.wjs.web.service.IndexService;
import me.wjs.web.service.RecommendService;
import me.wjs.web.util.RedisUtils;
import me.wjs.util.UserContext;
import me.wjs.web.dto.QueryGuessYouLikeDTO;
import me.wjs.web.dto.QueryIndexBlockDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
public class IndexServiceImpl implements IndexService {

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private RecommendService recommendService;

    @Override
    public BaseResponse<List<IndexSwiperDTO>> queryIndexSwiper() {
        BaseResponse<List<IndexSwiperDTO>> response = new BaseResponse<>();
        List<IndexSwiperDTO> list = redisUtils.getList(UserContext.getRedisKeyPrefix() + RedisKey.INDEX_SWIPER, IndexSwiperDTO.class);
        response.setBody(list);
        return response;
    }

    @Override
    public BaseResponse<List<QueryIndexBlockDTO>> queryIndexBlock() {
        BaseResponse<List<QueryIndexBlockDTO>> response = new BaseResponse<>();
        response.setBody(buildDefaultIndexBlocks());
        return response;
    }

    @Override
    public BaseResponse<List<QueryGuessYouLikeDTO>> queryGuessYouLike() {
        MusicRecommendRequest request = new MusicRecommendRequest();
        request.setLikedTags(Arrays.asList("治愈", "独立流行", "城市感", "晚风", "律动"));
        request.setPreferredScenes(Arrays.asList("下午", "通勤", "夜晚"));
        request.setPreferredArtists(Arrays.asList("落日飞车", "告五人", "夏日入侵企画"));
        request.setSize(6);

        BaseResponse<List<MusicRecommendDTO>> recommendResponse = recommendService.queryMusicRecommend(request);
        List<QueryGuessYouLikeDTO> list = new ArrayList<>();
        if (Objects.nonNull(recommendResponse) && Objects.nonNull(recommendResponse.getBody())) {
            list = recommendResponse.getBody().stream()
                    .map(this::convertGuessYouLike)
                    .collect(Collectors.toList());
        }

        BaseResponse<List<QueryGuessYouLikeDTO>> response = new BaseResponse<>();
        response.setBody(list);
        return response;
    }

    private List<QueryIndexBlockDTO> buildDefaultIndexBlocks() {
        List<QueryIndexBlockDTO> list = new ArrayList<>();
        list.add(indexBlock("nav", "nav-daily", "每日推荐", "♪", "#FFF1F0", null, null, null, null,
                null, "/pages/discover/discover", "switchTab", 1));
        list.add(indexBlock("nav", "nav-square", "歌单广场", "FM", "#E6F7FF", null, null, null, null,
                null, "/pages/square/square", "switchTab", 2));
        list.add(indexBlock("nav", "nav-rank", "排行榜", "榜", "#F9F0FF", null, null, null, null,
                null, "/pages/topicList/topicList", "navigate", 3));
        list.add(indexBlock("nav", "nav-new", "新歌速递", "新", "#FFFBE6", null, null, null, null,
                null, "/pages/videoList/videoList", "navigate", 4));

        list.add(indexBlock("hot", "hot-1", null, null, null, "日落通勤站", "下班路上一秒入戏", null,
                null, "/static/index/hot-1.jpg", "/pages/videoList/videoList", "navigate", 11));
        list.add(indexBlock("hot", "hot-2", null, null, null, "城市晚风备忘录", "适合耳机音量开到 60%", null,
                null, "/static/index/hot-2.jpg", "/pages/videoList/videoList", "navigate", 12));
        list.add(indexBlock("hot", "hot-3", null, null, null, "卧室夜放电", "轻电子与柔和鼓点", null,
                null, "/static/index/hot-3.jpg", "/pages/topicList/topicList", "navigate", 13));
        list.add(indexBlock("hot", "hot-4", null, null, null, "周末晴天公路", "明亮、松弛、适合出发", null,
                null, "/static/index/hot-4.jpg", "/pages/activityList/activityList", "navigate", 14));
        list.add(indexBlock("hot", "hot-5", null, null, null, "凌晨两点霓虹", "微醺感 city pop", null,
                null, "/static/index/hot-5.jpg", "/pages/videoList/videoList", "navigate", 15));

        list.add(indexBlock("community", "community-1", null, null, null, "把《海岸线来信》做成了夜骑歌单，氛围感太满了",
                null, "@夏末汽水", 128, "/static/index/community-1.jpg", "/pages/momentList/momentList", "navigate", 21));
        list.add(indexBlock("community", "community-2", null, null, null, "这首前奏一出来就知道今晚要单曲循环了",
                null, "@晚风收藏夹", 96, "/static/index/community-2.jpg", "/pages/momentList/momentList", "navigate", 22));
        list.add(indexBlock("community", "community-3", null, null, null, "今天挖到一首很像落日海边的歌，谁懂这种感觉",
                null, "@岛屿听众", 203, "/static/index/community-3.jpg", "/pages/square/square", "switchTab", 23));
        list.add(indexBlock("community", "community-4", null, null, null, "耳机党必听，这种低频真的很适合通勤",
                null, "@地铁乘客A", 76, "/static/index/community-4.jpg", "/pages/momentList/momentList", "navigate", 24));
        list.add(indexBlock("community", "community-5", null, null, null, "把喜欢的歌做成一张拼贴封面，分享给你们",
                null, "@封面实验室", 155, "/static/index/community-5.jpg", "/pages/momentList/momentList", "navigate", 25));
        list.add(indexBlock("community", "community-6", null, null, null, "最近循环最多的一首，像在下雨天慢慢发光",
                null, "@雨后街灯", 187, "/static/index/community-6.jpg", "/pages/momentList/momentList", "navigate", 26));
        return list;
    }

    private QueryIndexBlockDTO indexBlock(String blockType, String id, String name, String icon, String color,
                                          String title, String desc, String userName, Integer likes,
                                          String coverUrl, String url, String openType, Integer sort) {
        QueryIndexBlockDTO dto = new QueryIndexBlockDTO();
        dto.setBlockType(blockType);
        dto.setId(id);
        dto.setName(name);
        dto.setIcon(icon);
        dto.setColor(color);
        dto.setTitle(title);
        dto.setDesc(desc);
        dto.setUserName(userName);
        dto.setLikes(likes);
        dto.setCoverUrl(coverUrl);
        dto.setUrl(url);
        dto.setOpenType(openType);
        dto.setSort(sort);
        return dto;
    }

    private QueryGuessYouLikeDTO convertGuessYouLike(MusicRecommendDTO recommendDTO) {
        QueryGuessYouLikeDTO dto = new QueryGuessYouLikeDTO();
        dto.setId(recommendDTO.getId());
        dto.setTitle(recommendDTO.getTitle());
        dto.setArtist(recommendDTO.getArtist());
        dto.setCoverUrl(recommendDTO.getCoverUrl());
        dto.setTags(recommendDTO.getTags());
        dto.setScenes(recommendDTO.getScenes());
        dto.setScore(recommendDTO.getScore());
        dto.setMainText(recommendDTO.getMainText());
        dto.setSubText(recommendDTO.getSubText());
        dto.setReasonTrace(recommendDTO.getReasonTrace());
        dto.setModelVersion(recommendDTO.getModelVersion());
        dto.setUrl("/pages/videoList/videoList");
        dto.setOpenType("navigate");
        return dto;
    }
}
