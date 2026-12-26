package com.phms.listener;

import com.phms.config.RabbitConfig;
import com.phms.pojo.Symptom;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class SymptomRabbitListener {

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void receiveSymptom(Symptom symptom) {
        System.out.println(">>> [RabbitMQ] 接收到症状消息：" + symptom.getSymptom_name());
    }
}
