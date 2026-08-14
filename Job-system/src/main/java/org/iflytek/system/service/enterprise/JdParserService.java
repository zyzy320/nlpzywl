package org.iflytek.system.service.enterprise;

import java.util.Map;

/** 岗位JD结构化解析服务。实现必须只抽取原文信息，不补写或猜测。 */
public interface JdParserService {
    Map<String, Object> parse(String rawJd);
    String version();
}
