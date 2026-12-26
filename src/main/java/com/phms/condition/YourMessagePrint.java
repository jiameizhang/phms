package com.phms.condition;

public class YourMessagePrint implements MessagePrint {
    @Override
    public String showMessage() {
        return "custom.properties 文件不存在！";
    }
}
