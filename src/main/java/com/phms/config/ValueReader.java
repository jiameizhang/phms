package com.phms.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Component
public class ValueReader {

    @Value("${server.port}")
    private int serverPort;

    @PostConstruct
    public void printValue() {
        System.out.println("【@Value】server.port = " + serverPort);
    }
}
