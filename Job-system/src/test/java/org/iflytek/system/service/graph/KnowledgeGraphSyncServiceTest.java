package org.iflytek.system.service.graph;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;

class KnowledgeGraphSyncServiceTest {
    @Test
    void normalizesGraphSkillAndLocationHelpers() throws Exception {
        KnowledgeGraphSyncService service = new KnowledgeGraphSyncService();
        assertTrue(((String) invoke(service, "categorizeSkill", "Java")).length() > 0);
        assertTrue(((String) invoke(service, "categorizeSkill", "MySQL")).length() > 0);
        assertTrue(((String) invoke(service, "extractCity", "安徽省合肥市高新区")).contains("合肥"));
        assertEquals("远程办公", invoke(service, "extractCity", "远程办公"));
        assertTrue((Boolean) invoke(service, "isRealSkillTag", "Spring Boot"));
        assertTrue((Boolean) invoke(service, "isRealSkillTag", "熟悉"));
        assertEquals("abcdef", invoke(service, "truncate", "abcdefghijklmnop", 6));
    }

    private Object invoke(Object target, String name, Object... args) throws Exception {
        Class<?>[] types = new Class<?>[args.length];
        for (int i = 0; i < args.length; i++) types[i] = args[i] instanceof Integer ? int.class : String.class;
        Method method = target.getClass().getDeclaredMethod(name, types);
        method.setAccessible(true);
        return method.invoke(target, args);
    }
}
