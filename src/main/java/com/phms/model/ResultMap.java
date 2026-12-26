package com.phms.model;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class ResultMap extends HashMap<String, Object> {
    private static final long serialVersionUID = 1L;

    public ResultMap() {
    }

    public static ResultMap success() {
        ResultMap resultMap = new ResultMap();
        resultMap.put("result", "success");
        return resultMap;
    }

    public ResultMap fail() {
        ResultMap result = new ResultMap();
        result.put("result", "fail");
        return result;
    }

    public ResultMap message(Object message) {
        this.put("message", message);
        return this;
    }

    public ResultMap data(String key, Object value) {
        this.put(key, value);
        return this;
    }

    public ResultMap data(Map<String, Object> dataMap) {
        this.putAll(dataMap);
        return this;
    }

    public static ResultMap error(String message) {
        ResultMap resultMap = new ResultMap();
        resultMap.put("result", "fail");
        resultMap.put("message", message);
        return resultMap;
    }
}
