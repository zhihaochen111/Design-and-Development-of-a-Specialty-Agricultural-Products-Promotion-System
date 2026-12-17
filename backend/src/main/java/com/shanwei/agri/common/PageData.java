package com.shanwei.agri.common;

import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PageData {
    private PageData() {
    }

    public static Map<String, Object> of(List<?> list, long total, long page, long size) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("list", list);
        map.put("total", total);
        map.put("page", page);
        map.put("size", size);
        map.put("pages", size <= 0 ? 0 : (total + size - 1) / size);
        return map;
    }

    public static Map<String, Object> of(IPage<?> p) {
        return of(p.getRecords(), p.getTotal(), p.getCurrent(), p.getSize());
    }
}
