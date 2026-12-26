package com.phms.event;

import com.phms.pojo.Symptom;
import org.springframework.context.ApplicationEvent;

public class SymptomSavedEvent extends ApplicationEvent {
    private final Symptom symptom;

    public SymptomSavedEvent(Object source, Symptom symptom) {
        super(source);
        this.symptom = symptom;
    }

    public Symptom getSymptom() {
        return symptom;
    }
}
