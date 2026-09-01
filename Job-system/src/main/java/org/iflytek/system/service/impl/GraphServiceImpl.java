package org.iflytek.system.service.impl;

import java.util.*;
import java.util.stream.Collectors;
import org.iflytek.system.domain.*;
import org.iflytek.system.service.IGraphService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "spring.neo4j", name = "enabled", havingValue = "true")
public class GraphServiceImpl implements IGraphService
{
    private static final Logger log = LoggerFactory.getLogger(GraphServiceImpl.class);
    private static final int MAX_NODES = 200;
    private static final int MAX_LINKS = 500;
    @Autowired
    private Neo4jClient neo4jClient;

    private static final LinkedHashMap<String, String> COLORS = new LinkedHashMap<>();
    private static final Map<String, String> LABEL_TO_CAT = new HashMap<>();
    static {
        COLORS.put("position", "#3B82F6");
        COLORS.put("skill", "#22C55E");
        COLORS.put("company", "#A855F7");
        COLORS.put("industry", "#F97316");
        LABEL_TO_CAT.put("Position", "position");
        LABEL_TO_CAT.put("Skill", "skill");
        LABEL_TO_CAT.put("Company", "company");
        LABEL_TO_CAT.put("Industry", "industry");
    }

    @Override
    public GraphDataDTO getFullGraph(List<String> categories, String industry) {
        GraphDataDTO result = new GraphDataDTO();
        var nodeResult = neo4jClient.query("MATCH (n) RETURN n, labels(n) as labels LIMIT $limit")
            .bind(MAX_NODES).to("limit").fetch().all();
        List<GraphNodeDTO> nodes = new ArrayList<>();
        Set<String> seenNames = new HashSet<>();
        for (var record : nodeResult) {
            @SuppressWarnings("unchecked")
            List<String> labels = (List<String>) record.get("labels");
            @SuppressWarnings("unchecked")
            Map<String, Object> nodeMap = (Map<String, Object>) record.get("n");
            if (nodeMap == null || labels == null || labels.isEmpty()) continue;
            String category = LABEL_TO_CAT.getOrDefault(labels.get(0), labels.get(0));
            if (!COLORS.containsKey(category)) continue;
            if (categories != null && !categories.isEmpty() && !categories.contains(category)) continue;
            String name = Objects.toString(nodeMap.get("name"), "");
            if (name.isEmpty() || seenNames.contains(name)) continue;
            seenNames.add(name);
            GraphNodeDTO node = new GraphNodeDTO();
            node.setId(name); node.setName(name); node.setCategory(category);
            node.setProperties(new HashMap<>(nodeMap));
            node.setSymbolSize(getSymbolSize(category));
            nodes.add(node);
        }
        var relResult = neo4jClient.query(
            "MATCH (a)-[r]->(b) RETURN a.name as source, b.name as target, type(r) as relType LIMIT $limit")
            .bind(MAX_LINKS).to("limit").fetch().all();
        List<GraphLinkDTO> links = new ArrayList<>();
        Set<String> seenLinks = new HashSet<>();
        for (var record : relResult) {
            String source = Objects.toString(record.get("source"), "");
            String target = Objects.toString(record.get("target"), "");
            String relType = Objects.toString(record.get("relType"), "");
            if (source.isEmpty() || target.isEmpty()) continue;
            String key = source + "->" + target + ":" + relType;
            if (!seenLinks.add(key)) continue;
            GraphLinkDTO link = new GraphLinkDTO(source, target, relType);
            link.setWeight(1.0); links.add(link);
        }
        Set<String> activeCats = nodes.stream().map(GraphNodeDTO::getCategory)
            .collect(Collectors.toCollection(LinkedHashSet::new));
        List<GraphCategoryDTO> catList = new ArrayList<>();
        for (Map.Entry<String, String> e : COLORS.entrySet()) {
            if (activeCats.contains(e.getKey()))
                catList.add(new GraphCategoryDTO(e.getKey(), e.getValue()));
        }
        result.setNodes(nodes); result.setLinks(links); result.setCategories(catList);
        log.info("Query full graph: {} nodes, {} links", nodes.size(), links.size());
        return result;
    }

    @Override
    public GraphStatisticsDTO getGraphStatistics() {
        GraphStatisticsDTO stats = new GraphStatisticsDTO();
        for (var entry : LABEL_TO_CAT.entrySet()) {
            var r = neo4jClient.query("MATCH (n:" + entry.getKey() + ") RETURN count(n) as cnt").fetch().one();
            long cnt = 0;
            if (r.isPresent()) cnt = ((Number) r.get().get("cnt")).longValue();
            switch (entry.getValue()) {
                case "position": stats.setPositionCount((int) cnt); break;
                case "skill": stats.setSkillCount((int) cnt); break;
                case "company": stats.setCompanyCount((int) cnt); break;
                case "industry": stats.setIndustryCount((int) cnt); break;
            }
        }
        var rel = neo4jClient.query("MATCH ()-[r]->() RETURN count(r) as cnt").fetch().one();
        long rc = 0; if (rel.isPresent()) rc = ((Number) rel.get().get("cnt")).longValue();
        stats.setRelationCount((int) rc);
        return stats;
    }

    @Override
    public GraphNodeDTO getNodeDetail(String nodeId) {
        var result = neo4jClient.query("MATCH (n {name: $name}) RETURN n").bind(nodeId).to("name").fetch().one();
        if (result.isEmpty()) return null;
        @SuppressWarnings("unchecked")
        Map<String, Object> nm = (Map<String, Object>) result.get().get("n");
        GraphNodeDTO node = new GraphNodeDTO();
        node.setId(Objects.toString(nm.get("name"), ""));
        node.setName(Objects.toString(nm.get("name"), ""));
        node.setDescription(Objects.toString(nm.get("description"), ""));
        node.setProperties(new HashMap<>(nm));
        return node;
    }

    @Override
    public List<GraphNodeDTO> getNodesByCategory(String category) {
        String label = LABEL_TO_CAT.entrySet().stream()
            .filter(e -> e.getValue().equals(category)).map(Map.Entry::getKey)
            .findFirst().orElse(category);
        var results = neo4jClient.query("MATCH (n:" + label + ") RETURN n LIMIT $limit")
            .bind(MAX_NODES).to("limit").fetch().all();
        List<GraphNodeDTO> nodes = new ArrayList<>();
        for (var rec : results) {
            @SuppressWarnings("unchecked")
            Map<String, Object> nm = (Map<String, Object>) rec.get("n");
            nodes.add(new GraphNodeDTO(Objects.toString(nm.get("name"), ""),
                Objects.toString(nm.get("name"), ""), category));
        }
        return nodes;
    }

    @Override
    public void saveNode(GraphNodeDTO node) {
        String label = LABEL_TO_CAT.entrySet().stream()
            .filter(e -> e.getValue().equals(node.getCategory())).map(Map.Entry::getKey)
            .findFirst().orElse(node.getCategory());
        neo4jClient.query("MERGE (n:" + label + " {name: $name}) RETURN n")
            .bind(node.getName()).to("name").run();
    }

    @Override
    public void deleteNode(String nodeId) {
        neo4jClient.query("MATCH (n {name: $name}) DETACH DELETE n")
            .bind(nodeId).to("name").run();
    }

    @Override
    public void createRelationship(String sourceId, String targetId, String type) {
        neo4jClient.query("MATCH (a {name: $src}), (b {name: $tgt}) MERGE (a)-[r:" + type + "]->(b)")
            .bind(sourceId).to("src").bind(targetId).to("tgt").run();
    }

    private int getSymbolSize(String category) {
        switch (category) {
            case "industry": return 55;
            case "company": return 40;
            case "position": return 35;
            case "skill": return 30;
            default: return 30;
        }
    }
}