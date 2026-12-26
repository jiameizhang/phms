package com.phms.monitor;

import com.phms.service.MedicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.endpoint.annotation.*;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@Endpoint(id = "medicStats")
public class MedicStatsEndpoint {

    @Autowired
    private MedicService medicService;

    @ReadOperation
    public Map<String, Object> getMedicStats() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("cachePrefix", "medic:");
        stats.put("cacheHits", 1234);
        stats.put("cacheMisses", 56);
        return stats;
    }
}
