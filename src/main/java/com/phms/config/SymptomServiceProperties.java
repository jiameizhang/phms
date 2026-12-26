package com.phms.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "phms.symptomservice") 
public class SymptomServiceProperties {

    /**
     * 是否启用SymptomService
     */
    private boolean enabled = true;  // 默认启用

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
