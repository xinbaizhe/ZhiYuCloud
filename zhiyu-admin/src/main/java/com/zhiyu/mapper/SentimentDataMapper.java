package com.zhiyu.mapper;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhiyu.entity.SentimentData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * 舆情数据Mapper - 使用RestTemplate操作ES
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class SentimentDataMapper {

    private static final String INDEX_NAME = "sentiment_data";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    private String getBaseUrl() {
        return "http://es-cn-k963tmw3v00033gow.elasticsearch.aliyuncs.com:9200";
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBasicAuth("elastic", "RQt&1sCzP3v^jNsG");
        return headers;
    }

    /**
     * 保存舆情数据
     */
    public SentimentData save(SentimentData sentimentData) {
        String url = getBaseUrl() + "/" + INDEX_NAME + "/_doc/" + sentimentData.getId();
        try {
            String json = objectMapper.writeValueAsString(sentimentData);
            HttpEntity<String> request = new HttpEntity<>(json, createHeaders());
            restTemplate.exchange(url, HttpMethod.PUT, request, Map.class);
            log.debug("保存舆情数据成功: id={}", sentimentData.getId());
            return sentimentData;
        } catch (Exception e) {
            log.error("保存舆情数据失败: id={}", sentimentData.getId(), e);
            throw new RuntimeException("保存舆情数据失败", e);
        }
    }

    /**
     * 根据ID查询
     */
    public Optional<SentimentData> findById(String id) {
        String url = getBaseUrl() + "/" + INDEX_NAME + "/_doc/" + id;
        try {
            HttpEntity<String> request = new HttpEntity<>(createHeaders());
            ResponseEntity<JsonNode> response = restTemplate.exchange(url, HttpMethod.GET, request, JsonNode.class);
            JsonNode body = response.getBody();
            if (body != null && body.has("found") && body.get("found").asBoolean()) {
                JsonNode source = body.get("_source");
                SentimentData data = objectMapper.treeToValue(source, SentimentData.class);
                return Optional.of(data);
            }
            return Optional.empty();
        } catch (Exception e) {
            log.error("查询舆情数据失败: id={}", id, e);
            return Optional.empty();
        }
    }

    /**
     * 查询所有
     */
    public Iterable<SentimentData> findAll() {
        String url = getBaseUrl() + "/" + INDEX_NAME + "/_search?size=10000";
        try {
            String query = "{\"query\": {\"match_all\": {}}}";
            HttpEntity<String> request = new HttpEntity<>(query, createHeaders());
            ResponseEntity<JsonNode> response = restTemplate.exchange(url, HttpMethod.POST, request, JsonNode.class);
            JsonNode body = response.getBody();

            List<SentimentData> list = new ArrayList<>();
            if (body != null && body.has("hits")) {
                JsonNode hits = body.get("hits").get("hits");
                if (hits.isArray()) {
                    for (JsonNode hit : hits) {
                        JsonNode source = hit.get("_source");
                        if (source != null) {
                            SentimentData data = objectMapper.treeToValue(source, SentimentData.class);
                            list.add(data);
                        }
                    }
                }
            }
            return list;
        } catch (Exception e) {
            log.error("查询所有舆情数据失败", e);
            return new ArrayList<>();
        }
    }

    /**
     * 根据uniqueId查询
     */
    public SentimentData findByUniqueId(String uniqueId) {
        String url = getBaseUrl() + "/" + INDEX_NAME + "/_search";
        try {
            String query = "{\"query\": {\"term\": {\"uniqueId\": \"" + uniqueId + "\"}}, \"size\": 1}";
            HttpEntity<String> request = new HttpEntity<>(query, createHeaders());
            ResponseEntity<JsonNode> response = restTemplate.exchange(url, HttpMethod.POST, request, JsonNode.class);
            JsonNode body = response.getBody();

            if (body != null && body.has("hits")) {
                JsonNode hits = body.get("hits").get("hits");
                if (hits.isArray() && hits.size() > 0) {
                    JsonNode source = hits.get(0).get("_source");
                    return objectMapper.treeToValue(source, SentimentData.class);
                }
            }
            return null;
        } catch (Exception e) {
            log.error("根据uniqueId查询失败: uniqueId={}", uniqueId, e);
            return null;
        }
    }
}
