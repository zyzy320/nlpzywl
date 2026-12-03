package org.iflytek.system.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.lang.reflect.Field;
import java.util.List;
import org.iflytek.common.core.domain.entity.SysDictData;
import org.iflytek.system.mapper.SysDictDataMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SysDictDataServiceImplTest {
    private SysDictDataServiceImpl service;
    private StubMapper mapper;

    @BeforeEach
    void setUp() throws Exception {
        service = new SysDictDataServiceImpl();
        mapper = new StubMapper();
        Field field = SysDictDataServiceImpl.class.getDeclaredField("dictDataMapper");
        field.setAccessible(true);
        field.set(service, mapper);
    }

    @Test
    void delegatesQueryMethods() {
        SysDictData data = new SysDictData();
        mapper.list = List.of(data);
        assertSame(mapper.list, service.selectDictDataList(data));
        assertEquals("Java", service.selectDictLabel("skill", "java"));
        assertSame(mapper.byId, service.selectDictDataById(1L));
    }

    @Test
    void skipsCacheRefreshWhenPersistenceFails() {
        SysDictData data = new SysDictData();
        data.setDictType("skill_type");
        mapper.insertResult = 0;
        assertEquals(0, service.insertDictData(data));
        mapper.updateResult = 0;
        assertEquals(0, service.updateDictData(data));
        assertEquals(0, mapper.typeQueries);
    }

    private static class StubMapper implements SysDictDataMapper {
        List<SysDictData> list = List.of();
        SysDictData byId = new SysDictData();
        int insertResult;
        int updateResult;
        int typeQueries;
        public List<SysDictData> selectDictDataList(SysDictData d) { return list; }
        public List<SysDictData> selectDictDataByType(String t) { typeQueries++; return list; }
        public String selectDictLabel(String t, String v) { return "Java"; }
        public SysDictData selectDictDataById(Long id) { return byId; }
        public int countDictDataByType(String t) { return 0; }
        public int deleteDictDataById(Long id) { return 1; }
        public int deleteDictDataByIds(Long[] ids) { return ids.length; }
        public int insertDictData(SysDictData d) { return insertResult; }
        public int updateDictData(SysDictData d) { return updateResult; }
        public int updateDictDataType(String oldType, String newType) { return 1; }
    }
}
