package com.phms.service;

import com.phms.config.RabbitConfig;
import com.alibaba.fastjson.JSON;
import com.phms.condition.OnSymptomServiceCondition;
import com.phms.event.SymptomSavedEvent;
import com.phms.pojo.Symptom;
import com.phms.repository.SymptomRepository;

import java.util.List;

import javax.annotation.Resource;

import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Conditional;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@Conditional(OnSymptomServiceCondition.class)
public class SymptomService {
    @org.springframework.beans.factory.annotation.Autowired
    private org.springframework.core.env.Environment environment;
    private boolean messaging() { return environment.acceptsProfiles(org.springframework.core.env.Profiles.of("messaging")); }

    @Autowired
    private SymptomRepository symptomRepository;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private AmqpTemplate amqpTemplate;
    
    @Resource(name = "stringRedisTemplate")
    private StringRedisTemplate redisTemplate;
    
    @CacheEvict(
    	    value = "symptomsByMedicId",
    	    key = "#symptom?.medic?.medicId",
    	    condition = "#symptom?.medic != null"
    	)

    public Symptom saveSymptom(Symptom symptom) {
        Symptom saved = symptomRepository.save(symptom);

        // 发布本地事件
        eventPublisher.publishEvent(new SymptomSavedEvent(this, saved));

        // 发送MQ消息
        if (messaging()) amqpTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY, saved);

        return saved;
    }

    @Cacheable(value = "symptomsByMedicId", key = "#medicId")
    public List<Symptom> getSymptomsByMedicId(Integer medicId) {
        String key = "symptom::medicId::" + medicId;

        String json = messaging() ? redisTemplate.opsForValue().get(key) : null;
        if (json != null) {

            return JSON.parseArray(json, Symptom.class);
        }



        List<Symptom> list = symptomRepository.findByMedic_MedicId(medicId);
        if (messaging()) redisTemplate.opsForValue().set(key, JSON.toJSONString(list));

        return list;
    }

    public SymptomService() {

    }
}
