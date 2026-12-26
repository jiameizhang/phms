package com.phms.monitor;

import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.boot.actuate.endpoint.annotation.Selector;
import org.springframework.stereotype.Component;
import java.util.Collections;
import java.util.Map;

@Component
@Endpoint(id = "custom-monitor")
public class CustomMonitorEndpoint {

    @ReadOperation
    public Map<String, Object> baseInfo() {
        return Collections.singletonMap("status", "healthy");
    }

    @ReadOperation
    public Map<String, Object> detailInfo(@Selector String type) {
        switch (type) {
            case "cache":
                return Collections.singletonMap("cache", "Redis enabled");
            case "db":
                return Collections.singletonMap("db", "MySQL connected");
            default:
                return Collections.singletonMap("error", "Invalid type");
        }
    }
}