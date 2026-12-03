package org.iflytek.system.service.enterprise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.util.List;
import org.junit.jupiter.api.Test;

class EnterpriseInsightsHelperTest {
    @Test
    @SuppressWarnings("unchecked")
    void cleansTagsAndSplitsLongTextForDisplay() throws Exception {
        EnterpriseInsightsService service = new EnterpriseInsightsService();
        List<String> tags = (List<String>) invoke(service, "cleanSceneList", List.of("Python", "熟悉", "RAG", "Python"));
        assertEquals(List.of("Python", "熟悉", "RAG", "Python"), tags);
        List<String> lines = (List<String>) invoke(service, "splitLines", "第一行\n第二行\n第三行", 2);
        assertEquals(2, lines.size());
        assertEquals("第三行", invoke(service, "truncate", "第三行", 10));
        assertEquals("", invoke(service, "emptyIfNull", (Object) null));
        assertTrue(((String) invoke(service, "inferIndustryByTitleFirst", "AI算法工程师", List.of())).contains("人工智能"));
    }

    private Object invoke(Object target, String name, Object... args) throws Exception {
        if (name.equals("cleanSceneList")) {
            Method method = target.getClass().getDeclaredMethod(name, List.class);
            method.setAccessible(true);
            return method.invoke(target, args);
        }
        if (name.equals("splitLines")) {
            Method method = target.getClass().getDeclaredMethod(name, String.class, int.class);
            method.setAccessible(true);
            return method.invoke(target, args[0], args[1]);
        }
        if (name.equals("truncate")) {
            Method method = target.getClass().getDeclaredMethod(name, String.class, int.class);
            method.setAccessible(true);
            return method.invoke(target, args[0], args[1]);
        }
        if (name.equals("inferIndustryByTitleFirst")) {
            Method method = target.getClass().getDeclaredMethod(name, String.class, List.class);
            method.setAccessible(true);
            return method.invoke(target, args[0], args[1]);
        }
        Method method = target.getClass().getDeclaredMethod(name, String.class);
        method.setAccessible(true);
        return method.invoke(target, args);
    }
}
