package me.wjs.web.service.impl;

import lombok.extern.slf4j.Slf4j;
import me.wjs.web.dto.MusicRecommendDTO;
import me.wjs.web.request.MusicRecommendRequest;
import me.wjs.web.request.QueryAiReasonRequest;
import me.wjs.web.response.BaseResponse;
import me.wjs.web.service.RecommendService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RecommendServiceImpl implements RecommendService {

    private static final String MODEL_VERSION = "music-rag-hybrid-v1.0";
    private static final int DEFAULT_SIZE = 3;
    private static final int MAX_SIZE = 10;
    private static final List<MusicCandidate> CANDIDATE_POOL = buildCandidatePool();
    private static final List<KnowledgeDocument> KNOWLEDGE_BASE = buildKnowledgeBase();

    @Override
    public BaseResponse<List<MusicRecommendDTO>> queryMusicRecommend(MusicRecommendRequest request) {
        MusicRecommendRequest safeRequest = Objects.nonNull(request) ? request : new MusicRecommendRequest();
        int size = normalizeSize(safeRequest.getSize());
        String scene = normalizeScene(safeRequest.getScene());
        List<String> queryTerms = buildRecommendQueryTerms(safeRequest, scene);
        List<KnowledgeHit> evidenceList = retrieveKnowledge(queryTerms, 3);

        List<ScoredCandidate> scoredList = CANDIDATE_POOL.stream()
                .map(candidate -> scoreCandidate(candidate, safeRequest, scene, queryTerms, evidenceList))
                .sorted((left, right) -> {
                    int scoreCompare = Double.compare(right.score, left.score);
                    if (scoreCompare != 0) {
                        return scoreCompare;
                    }
                    return left.candidate.id.compareTo(right.candidate.id);
                })
                .limit(size)
                .collect(Collectors.toList());

        List<MusicRecommendDTO> dtoList = scoredList.stream()
                .map(scored -> buildRecommendDTO(scored, safeRequest, scene, evidenceList))
                .collect(Collectors.toList());

        log.info("queryMusicRecommend modelVersion={}, scene={}, size={}, evidence={}",
                MODEL_VERSION, scene, size, buildEvidenceTrace(evidenceList));

        BaseResponse<List<MusicRecommendDTO>> response = new BaseResponse<>();
        response.setBody(dtoList);
        return response;
    }

    @Override
    public BaseResponse<String> queryAiReason(QueryAiReasonRequest request) {
        QueryAiReasonRequest safeRequest = Objects.nonNull(request) ? request : new QueryAiReasonRequest();
        String scene = normalizeScene(safeRequest.getScene());
        List<String> queryTerms = buildReasonQueryTerms(safeRequest, scene);
        List<KnowledgeHit> evidenceList = retrieveKnowledge(queryTerms, 3);
        MusicCandidate candidate = findCandidate(safeRequest);

        if (Objects.isNull(candidate)) {
            candidate = new MusicCandidate(
                    "request-current",
                    StringUtils.defaultIfBlank(safeRequest.getTitle(), "这首歌"),
                    StringUtils.defaultIfBlank(safeRequest.getArtist(), "社区音乐人"),
                    "/static/index/default-cover.jpg",
                    defaultIfEmpty(safeRequest.getTags(), list("治愈", "城市感")),
                    list(scene),
                    70,
                    65,
                    72
            );
        }

        String reason = buildDisplayReason(candidate, defaultIfEmpty(safeRequest.getLikedTags(), safeRequest.getTags()), scene, evidenceList);
        BaseResponse<String> response = new BaseResponse<>();
        response.setBody(reason);
        return response;
    }

    private ScoredCandidate scoreCandidate(MusicCandidate candidate, MusicRecommendRequest request, String scene,
                                           List<String> queryTerms, List<KnowledgeHit> evidenceList) {
        List<String> likedTags = safeList(request.getLikedTags());
        List<String> preferredScenes = safeList(request.getPreferredScenes());
        List<String> preferredArtists = safeList(request.getPreferredArtists());

        int tagHitCount = overlapCount(likedTags, candidate.tags);
        int preferredSceneHitCount = overlapCount(preferredScenes, candidate.scenes);
        boolean sceneMatched = containsIgnoreCase(candidate.scenes, scene);
        boolean artistMatched = containsIgnoreCase(preferredArtists, candidate.artist);

        double heatScore = candidate.baseHeat * 0.42D;
        double communityScore = candidate.communityHeat * 0.20D;
        double freshnessScore = candidate.freshness * 0.10D;
        double profileScore = tagHitCount * 13D + preferredSceneHitCount * 6D + (artistMatched ? 10D : 0D);
        double sceneScore = sceneMatched ? 18D : 0D;
        double vectorScore = cosine(vectorize(queryTerms), vectorize(candidate.toTerms())) * 28D;
        double ragScore = calculateRagBoost(candidate, evidenceList);

        double totalScore = heatScore + communityScore + freshnessScore + profileScore + sceneScore + vectorScore + ragScore;
        return new ScoredCandidate(candidate, totalScore, tagHitCount, sceneMatched, ragScore);
    }

    private MusicRecommendDTO buildRecommendDTO(ScoredCandidate scored, MusicRecommendRequest request, String scene,
                                                List<KnowledgeHit> evidenceList) {
        MusicCandidate candidate = scored.candidate;
        MusicRecommendDTO dto = new MusicRecommendDTO();
        dto.setId(candidate.id);
        dto.setTitle(candidate.title);
        dto.setArtist(candidate.artist);
        dto.setCoverUrl(candidate.coverUrl);
        dto.setTags(new ArrayList<>(candidate.tags));
        dto.setScenes(new ArrayList<>(candidate.scenes));
        dto.setScore(toDisplayScore(scored.score));
        dto.setMainText("基于你的近期红心，推荐《" + candidate.title + "》");
        dto.setSubText(buildDisplayReason(candidate, request.getLikedTags(), scene, evidenceList));
        dto.setReasonTrace(buildReasonTrace(scored, evidenceList));
        dto.setModelVersion(MODEL_VERSION);
        return dto;
    }

    private String buildDisplayReason(MusicCandidate candidate, List<String> likedTags, String scene,
                                      List<KnowledgeHit> evidenceList) {
        List<String> hitTags = intersection(defaultIfEmpty(likedTags, candidate.tags), candidate.tags);
        String firstTag = CollectionUtils.isNotEmpty(hitTags) ? hitTags.get(0) : candidate.tags.get(0);
        String secondTag = hitTags.size() > 1 ? hitTags.get(1) : null;
        KnowledgeDocument topDocument = CollectionUtils.isNotEmpty(evidenceList) ? evidenceList.get(0).document : null;
        String evidenceText = Objects.nonNull(topDocument) ? topDocument.summary : "社区近期讨论里相似听感的反馈很好";

        if (StringUtils.isNotBlank(secondTag)) {
            return "你最近常听 " + firstTag + " 和 " + secondTag + "，" + evidenceText + "，这首在 " + scene + " 时段会更贴合。";
        }

        if (containsIgnoreCase(candidate.scenes, scene)) {
            return "你最近偏爱 " + firstTag + " 气质，" + evidenceText + "，这首歌的推进感适合现在的 " + scene + "。";
        }

        return "你最近偏爱 " + firstTag + " 气质，" + evidenceText + "，这首歌能补一点新的听感层次。";
    }

    private String buildReasonTrace(ScoredCandidate scored, List<KnowledgeHit> evidenceList) {
        return "contentHit=" + scored.tagHitCount
                + ";sceneHit=" + scored.sceneMatched
                + ";ragBoost=" + String.format(Locale.ENGLISH, "%.2f", scored.ragBoost)
                + ";ragDocs=" + buildEvidenceTrace(evidenceList);
    }

    private static List<MusicCandidate> buildCandidatePool() {
        List<MusicCandidate> list = new ArrayList<>();
        list.add(candidate("ai-1", "海风俱乐部", "Sunset Radio", "/static/index/ai-1.jpg",
                list("治愈", "城市感", "晚风"), list("下午", "夜晚"), 82, 91, 76));
        list.add(candidate("ai-2", "慢慢靠近你", "Blue Paper", "/static/index/ai-2.jpg",
                list("独立流行", "女声", "轻盈"), list("下午", "通勤"), 76, 79, 83));
        list.add(candidate("ai-3", "霓虹便利店", "Sleep Walker", "/static/index/ai-3.jpg",
                list("律动", "夜晚", "城市感"), list("夜晚", "深夜"), 88, 94, 71));
        list.add(candidate("ai-4", "晴天慢热", "Cloud Tape", "/static/index/ai-4.jpg",
                list("治愈", "清新", "通勤"), list("清晨", "下午", "通勤"), 74, 72, 88));
        list.add(candidate("ai-5", "月台回声", "Metro Kid", "/static/index/ai-5.jpg",
                list("通勤", "律动", "男声"), list("通勤", "夜晚"), 80, 86, 75));
        list.add(candidate("ai-6", "橘色傍晚", "Summer Dots", "/static/index/ai-6.jpg",
                list("晚风", "独立流行", "治愈"), list("下午", "夜晚"), 85, 90, 82));
        list.add(candidate("ai-7", "雨后街灯", "Night Avenue", "/static/index/community-6.jpg",
                list("治愈", "轻电子", "雨天"), list("夜晚", "深夜"), 78, 84, 89));
        list.add(candidate("ai-8", "低频地铁", "Urban Loop", "/static/index/community-4.jpg",
                list("通勤", "律动", "低频"), list("通勤", "下午"), 79, 82, 77));
        return Collections.unmodifiableList(list);
    }

    private static List<KnowledgeDocument> buildKnowledgeBase() {
        List<KnowledgeDocument> list = new ArrayList<>();
        list.add(document("doc-scene-afternoon", "下午场景听感",
                "下午更适合明亮、松弛、推进不急的旋律型作品",
                list("下午", "治愈", "清新", "轻盈", "独立流行"), 1.02D));
        list.add(document("doc-scene-commute", "通勤场景听感",
                "通勤用户更容易收藏鼓点稳定、低频清楚、段落推进明确的歌曲",
                list("通勤", "律动", "低频", "男声", "城市感"), 1.04D));
        list.add(document("doc-scene-night", "夜晚场景听感",
                "夜晚社区讨论更偏好城市感、晚风和带一点霓虹感的氛围",
                list("夜晚", "深夜", "晚风", "城市感", "律动"), 1.06D));
        list.add(document("doc-style-indie", "独立流行偏好",
                "独立流行和治愈标签一起出现时，用户常反馈旋律耐听、适合循环",
                list("独立流行", "治愈", "女声", "轻盈", "循环"), 1.01D));
        list.add(document("doc-style-city", "城市音乐偏好",
                "城市感歌曲如果同时命中晚风或律动标签，点击后的播放完成度通常更高",
                list("城市感", "晚风", "律动", "夜晚", "播放完成度"), 1.08D));
        list.add(document("doc-community-cover", "社区互动信号",
                "近期封面拼贴、夜骑歌单和地铁低频话题的互动率高于普通动态",
                list("社区", "歌单", "夜骑", "通勤", "低频", "晚风"), 1.03D));
        return Collections.unmodifiableList(list);
    }

    private List<KnowledgeHit> retrieveKnowledge(List<String> queryTerms, int limit) {
        Map<String, Double> queryVector = vectorize(queryTerms);
        return KNOWLEDGE_BASE.stream()
                .map(document -> new KnowledgeHit(document, cosine(queryVector, vectorize(document.terms)) * document.authority))
                .filter(hit -> hit.score > 0D)
                .sorted((left, right) -> Double.compare(right.score, left.score))
                .limit(limit)
                .collect(Collectors.toList());
    }

    private double calculateRagBoost(MusicCandidate candidate, List<KnowledgeHit> evidenceList) {
        if (CollectionUtils.isEmpty(evidenceList)) {
            return 0D;
        }

        double boost = 0D;
        List<String> candidateTerms = candidate.toTerms();
        for (KnowledgeHit hit : evidenceList) {
            int overlap = overlapCount(candidateTerms, hit.document.terms);
            boost += overlap * hit.score * 4.5D;
        }
        return Math.min(boost, 18D);
    }

    private MusicCandidate findCandidate(QueryAiReasonRequest request) {
        String title = normalize(request.getTitle());
        String artist = normalize(request.getArtist());
        for (MusicCandidate candidate : CANDIDATE_POOL) {
            boolean titleMatched = StringUtils.isNotBlank(title) && Objects.equals(title, normalize(candidate.title));
            boolean artistMatched = StringUtils.isNotBlank(artist) && Objects.equals(artist, normalize(candidate.artist));
            if (titleMatched || (artistMatched && overlapCount(request.getTags(), candidate.tags) > 0)) {
                return candidate;
            }
        }
        return null;
    }

    private List<String> buildRecommendQueryTerms(MusicRecommendRequest request, String scene) {
        List<String> terms = new ArrayList<>();
        terms.add(scene);
        addAll(terms, request.getLikedTags());
        addAll(terms, request.getPreferredScenes());
        addAll(terms, request.getPreferredArtists());
        if (CollectionUtils.isEmpty(terms)) {
            terms.addAll(list("治愈", "城市感", "下午"));
        }
        return terms;
    }

    private List<String> buildReasonQueryTerms(QueryAiReasonRequest request, String scene) {
        List<String> terms = new ArrayList<>();
        terms.add(scene);
        addAll(terms, request.getTags());
        addAll(terms, request.getLikedTags());
        addText(terms, request.getTitle());
        addText(terms, request.getArtist());
        if (CollectionUtils.isEmpty(terms)) {
            terms.addAll(list("治愈", "城市感", "下午"));
        }
        return terms;
    }

    private int normalizeSize(Integer size) {
        if (Objects.isNull(size)) {
            return DEFAULT_SIZE;
        }
        return Math.max(1, Math.min(size, MAX_SIZE));
    }

    private String normalizeScene(String scene) {
        if (StringUtils.isNotBlank(scene)) {
            return scene.trim();
        }

        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour >= 5 && hour < 11) {
            return "清晨";
        }
        if (hour >= 11 && hour < 18) {
            return "下午";
        }
        if (hour >= 18 && hour < 23) {
            return "夜晚";
        }
        return "深夜";
    }

    private int toDisplayScore(double score) {
        return (int) Math.round(Math.max(60D, Math.min(score, 99D)));
    }

    private String buildEvidenceTrace(List<KnowledgeHit> evidenceList) {
        if (CollectionUtils.isEmpty(evidenceList)) {
            return "none";
        }
        return evidenceList.stream()
                .map(hit -> hit.document.id + ":" + String.format(Locale.ENGLISH, "%.2f", hit.score))
                .collect(Collectors.joining(","));
    }

    private static MusicCandidate candidate(String id, String title, String artist, String coverUrl, List<String> tags,
                                            List<String> scenes, int baseHeat, int communityHeat, int freshness) {
        return new MusicCandidate(id, title, artist, coverUrl, tags, scenes, baseHeat, communityHeat, freshness);
    }

    private static KnowledgeDocument document(String id, String title, String summary, List<String> terms, double authority) {
        return new KnowledgeDocument(id, title, summary, terms, authority);
    }

    private static List<String> list(String... values) {
        return Arrays.asList(values);
    }

    private List<String> defaultIfEmpty(List<String> source, List<String> fallback) {
        return CollectionUtils.isNotEmpty(source) ? source : fallback;
    }

    private List<String> safeList(List<String> source) {
        return Objects.nonNull(source) ? source : Collections.emptyList();
    }

    private void addAll(List<String> target, List<String> source) {
        if (CollectionUtils.isEmpty(source)) {
            return;
        }
        source.stream().filter(StringUtils::isNotBlank).map(String::trim).forEach(target::add);
    }

    private void addText(List<String> target, String text) {
        if (StringUtils.isBlank(text)) {
            return;
        }
        target.addAll(splitTerms(text));
    }

    private List<String> intersection(List<String> left, List<String> right) {
        if (CollectionUtils.isEmpty(left) || CollectionUtils.isEmpty(right)) {
            return Collections.emptyList();
        }
        return left.stream()
                .filter(item -> containsIgnoreCase(right, item))
                .distinct()
                .collect(Collectors.toList());
    }

    private int overlapCount(List<String> left, List<String> right) {
        if (CollectionUtils.isEmpty(left) || CollectionUtils.isEmpty(right)) {
            return 0;
        }
        int count = 0;
        for (String item : left) {
            if (containsIgnoreCase(right, item)) {
                count++;
            }
        }
        return count;
    }

    private boolean containsIgnoreCase(List<String> source, String target) {
        if (CollectionUtils.isEmpty(source) || StringUtils.isBlank(target)) {
            return false;
        }
        String normalizedTarget = normalize(target);
        for (String item : source) {
            if (Objects.equals(normalize(item), normalizedTarget)) {
                return true;
            }
        }
        return false;
    }

    private Map<String, Double> vectorize(List<String> terms) {
        Map<String, Double> vector = new HashMap<>();
        if (CollectionUtils.isEmpty(terms)) {
            return vector;
        }

        for (String term : terms) {
            for (String token : splitTerms(term)) {
                vector.put(token, vector.getOrDefault(token, 0D) + 1D);
            }
        }
        return vector;
    }

    private List<String> splitTerms(String text) {
        if (StringUtils.isBlank(text)) {
            return Collections.emptyList();
        }

        List<String> terms = new ArrayList<>();
        String normalized = normalize(text);
        terms.add(normalized);

        String[] parts = normalized.split("[\\s,，、/|#]+");
        for (String part : parts) {
            if (StringUtils.isBlank(part)) {
                continue;
            }
            terms.add(part);
            if (part.length() > 2) {
                for (int i = 0; i <= part.length() - 2; i++) {
                    terms.add(part.substring(i, i + 2));
                }
            }
        }
        return terms;
    }

    private String normalize(String text) {
        return StringUtils.defaultString(text).trim().toLowerCase(Locale.ENGLISH);
    }

    private double cosine(Map<String, Double> left, Map<String, Double> right) {
        if (left.isEmpty() || right.isEmpty()) {
            return 0D;
        }

        double dot = 0D;
        double leftNorm = 0D;
        double rightNorm = 0D;

        for (Map.Entry<String, Double> entry : left.entrySet()) {
            double value = entry.getValue();
            leftNorm += value * value;
            dot += value * right.getOrDefault(entry.getKey(), 0D);
        }

        for (Double value : right.values()) {
            rightNorm += value * value;
        }

        if (leftNorm == 0D || rightNorm == 0D) {
            return 0D;
        }
        return dot / (Math.sqrt(leftNorm) * Math.sqrt(rightNorm));
    }

    private static class MusicCandidate {

        private final String id;
        private final String title;
        private final String artist;
        private final String coverUrl;
        private final List<String> tags;
        private final List<String> scenes;
        private final int baseHeat;
        private final int communityHeat;
        private final int freshness;

        private MusicCandidate(String id, String title, String artist, String coverUrl, List<String> tags,
                               List<String> scenes, int baseHeat, int communityHeat, int freshness) {
            this.id = id;
            this.title = title;
            this.artist = artist;
            this.coverUrl = coverUrl;
            this.tags = tags;
            this.scenes = scenes;
            this.baseHeat = baseHeat;
            this.communityHeat = communityHeat;
            this.freshness = freshness;
        }

        private List<String> toTerms() {
            List<String> terms = new ArrayList<>();
            terms.add(title);
            terms.add(artist);
            terms.addAll(tags);
            terms.addAll(scenes);
            return terms;
        }
    }

    private static class KnowledgeDocument {

        private final String id;
        private final String title;
        private final String summary;
        private final List<String> terms;
        private final double authority;

        private KnowledgeDocument(String id, String title, String summary, List<String> terms, double authority) {
            this.id = id;
            this.title = title;
            this.summary = summary;
            this.terms = terms;
            this.authority = authority;
        }
    }

    private static class KnowledgeHit {

        private final KnowledgeDocument document;
        private final double score;

        private KnowledgeHit(KnowledgeDocument document, double score) {
            this.document = document;
            this.score = score;
        }
    }

    private static class ScoredCandidate {

        private final MusicCandidate candidate;
        private final double score;
        private final int tagHitCount;
        private final boolean sceneMatched;
        private final double ragBoost;

        private ScoredCandidate(MusicCandidate candidate, double score, int tagHitCount, boolean sceneMatched, double ragBoost) {
            this.candidate = candidate;
            this.score = score;
            this.tagHitCount = tagHitCount;
            this.sceneMatched = sceneMatched;
            this.ragBoost = ragBoost;
        }
    }
}
