package com.phms.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Component
@PropertySource("classpath:custom.properties")
public class PropertySourceReader {

    @Value("${phms.symptomservice.enabled}")
    private boolean enabled;

    @PostConstruct
    public void printSource() {
        System.out.println("【@PropertySource】phms.symptomservice.enabled = " + enabled);
    }
}
