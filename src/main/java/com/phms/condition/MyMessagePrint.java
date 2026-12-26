package com.phms.condition;

public class MyMessagePrint implements MessagePrint {
    @Override
    public String showMessage() {
        return "custom.properties 文件存在。";
    }
}