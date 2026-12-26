package com.phms.condition;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class TestMain {
    public static void main(String[] args) {
        AnnotationConfigApplicationContext context = 
            new AnnotationConfigApplicationContext(ConditionConfig.class);
        
        // 获取所有MessagePrint类型的bean
        String[] beanNames = context.getBeanNamesForType(MessagePrint.class);
        for (String beanName : beanNames) {
            MessagePrint mp = context.getBean(beanName, MessagePrint.class);
            System.out.println(mp.showMessage());
        }
        
        context.close();
    }
}