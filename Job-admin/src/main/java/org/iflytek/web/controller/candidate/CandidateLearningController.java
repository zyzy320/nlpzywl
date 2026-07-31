package org.iflytek.web.controller.candidate;

import java.util.LinkedHashMap;
import java.util.Map;
import org.iflytek.common.core.domain.R;
import org.iflytek.system.domain.LearningResourceCache;
import org.iflytek.system.service.candidate.BilibiliResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/candidate/learning")
public class CandidateLearningController
{
    @Autowired private BilibiliResourceService bilibiliResourceService;

    @GetMapping("/bilibili/first")
    public R<Map<String, Object>> firstBilibiliVideo(@RequestParam String keyword)
    {
        if (keyword == null || keyword.trim().isEmpty()) return R.fail("视频主题不能为空");
        LearningResourceCache resource = bilibiliResourceService.findFirst(keyword);
        if (resource == null) return R.fail("暂未找到与主题对应的哔哩哔哩视频");
        Map<String, Object> video = new LinkedHashMap<>();
        video.put("title", resource.getResourceTitle());
        video.put("bvid", resource.getResourceBvid());
        video.put("url", resource.getResourceUrl());
        video.put("cover", resource.getResourceCover());
        video.put("author", resource.getResourceAuthor());
        video.put("keyword", resource.getKeyword());
        return R.ok(video);
    }
}
