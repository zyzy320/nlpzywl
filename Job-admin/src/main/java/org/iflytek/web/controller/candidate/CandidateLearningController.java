package org.iflytek.web.controller.candidate;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.iflytek.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 求职者学习资源检索。
 */
@RestController
@RequestMapping("/candidate/learning")
public class CandidateLearningController
{
    private static final int[] MIXIN_KEY_ENC_TAB = {
        46, 47, 18, 2, 53, 8, 23, 32, 15, 50, 10, 31, 58, 3, 45, 35,
        27, 43, 5, 49, 33, 9, 42, 19, 29, 28, 14, 39, 12, 38, 41, 13,
        37, 48, 7, 16, 24, 55, 40, 61, 26, 17, 0, 1, 60, 51, 30, 4,
        22, 25, 54, 21, 56, 59, 6, 63, 57, 62, 11, 36, 20, 34, 44, 52
    };
    private static final Pattern HTML_TAG = Pattern.compile("<[^>]+>");
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(8))
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build();

    private volatile String cachedMixinKey;
    private volatile long mixinKeyExpiresAt;

    @Autowired
    private ObjectMapper objectMapper;

    @GetMapping("/bilibili/first")
    public R<Map<String, Object>> firstBilibiliVideo(@RequestParam String keyword)
    {
        String normalizedKeyword = keyword == null ? "" : keyword.trim();
        if (normalizedKeyword.isEmpty())
        {
            return R.fail("视频主题不能为空");
        }

        try
        {
            Map<String, String> params = new TreeMap<>();
            params.put("keyword", normalizedKeyword);
            params.put("page", "1");
            params.put("search_type", "video");
            params.put("wts", String.valueOf(Instant.now().getEpochSecond()));

            String query = toQueryString(params);
            String wrid = md5(query + getMixinKey());
            URI uri = URI.create("https://api.bilibili.com/x/web-interface/wbi/search/type?"
                + query + "&w_rid=" + wrid);
            JsonNode root = objectMapper.readTree(sendGet(uri));
            JsonNode results = root.path("data").path("result");
            if (root.path("code").asInt(-1) != 0 || !results.isArray() || results.isEmpty())
            {
                return R.fail("未找到与主题对应的哔哩哔哩视频");
            }

            JsonNode first = results.get(0);
            String bvid = first.path("bvid").asText();
            Map<String, Object> video = new LinkedHashMap<>();
            video.put("title", cleanTitle(first.path("title").asText()));
            video.put("bvid", bvid);
            video.put("url", "https://www.bilibili.com/video/" + bvid);
            video.put("cover", normalizeImageUrl(first.path("pic").asText()));
            video.put("author", first.path("author").asText());
            video.put("keyword", normalizedKeyword);
            return R.ok(video);
        }
        catch (Exception exception)
        {
            return R.fail("哔哩哔哩视频检索暂时不可用");
        }
    }

    private synchronized String getMixinKey() throws Exception
    {
        long now = System.currentTimeMillis();
        if (cachedMixinKey != null && now < mixinKeyExpiresAt)
        {
            return cachedMixinKey;
        }

        JsonNode wbiImage = objectMapper.readTree(sendGet(
            URI.create("https://api.bilibili.com/x/web-interface/nav")))
            .path("data").path("wbi_img");
        String rawKey = fileStem(wbiImage.path("img_url").asText())
            + fileStem(wbiImage.path("sub_url").asText());
        StringBuilder mixed = new StringBuilder();
        for (int index : MIXIN_KEY_ENC_TAB)
        {
            mixed.append(rawKey.charAt(index));
        }
        cachedMixinKey = mixed.substring(0, 32);
        mixinKeyExpiresAt = now + Duration.ofMinutes(30).toMillis();
        return cachedMixinKey;
    }

    private String sendGet(URI uri) throws Exception
    {
        HttpRequest request = HttpRequest.newBuilder(uri)
            .timeout(Duration.ofSeconds(12))
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/124 Safari/537.36")
            .header("Referer", "https://search.bilibili.com/")
            .GET()
            .build();
        HttpResponse<String> response = HTTP_CLIENT.send(request,
            HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() < 200 || response.statusCode() >= 300)
        {
            throw new IllegalStateException("Bilibili HTTP " + response.statusCode());
        }
        return response.body();
    }

    private String toQueryString(Map<String, String> params)
    {
        StringBuilder query = new StringBuilder();
        params.forEach((key, value) -> {
            if (!query.isEmpty())
            {
                query.append('&');
            }
            String filtered = value.replaceAll("[!'()*]", "");
            query.append(encode(key)).append('=').append(encode(filtered));
        });
        return query.toString();
    }

    private String encode(String value)
    {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private String md5(String value) throws Exception
    {
        byte[] digest = MessageDigest.getInstance("MD5")
            .digest(value.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder();
        for (byte item : digest)
        {
            hex.append(String.format("%02x", item & 0xff));
        }
        return hex.toString();
    }

    private String fileStem(String url)
    {
        String filename = url.substring(url.lastIndexOf('/') + 1);
        int dot = filename.indexOf('.');
        return dot > 0 ? filename.substring(0, dot) : filename;
    }

    private String cleanTitle(String title)
    {
        return HTML_TAG.matcher(title).replaceAll("")
            .replace("&quot;", "\"").replace("&amp;", "&")
            .replace("&#39;", "'").replace("&lt;", "<").replace("&gt;", ">");
    }

    private String normalizeImageUrl(String url)
    {
        return url.startsWith("//") ? "https:" + url : url;
    }
}
