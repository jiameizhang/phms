package com.phms.listener;

import com.phms.event.SymptomSavedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class SymptomEventListener {

    @EventListener
    public void handleSymptomSaved(SymptomSavedEvent event) {
        System.out.println(">>> 接收到症状保存事件，症状名称: " + event.getSymptom().getSymptom_name());
    }
}
