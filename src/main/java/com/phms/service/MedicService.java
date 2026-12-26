package com.phms.service;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.phms.pojo.Appointment;
import com.phms.pojo.Medic;
import com.phms.repository.MedicRepository;


@Service
public class MedicService {
    @org.springframework.beans.factory.annotation.Autowired
    private org.springframework.core.env.Environment environment;
    private boolean messaging() { return environment.acceptsProfiles(org.springframework.core.env.Profiles.of("messaging")); }

    @Autowired
    private MedicRepository medicRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_PREFIX = "medic:";

    public Medic getMedicWithSymptomsById(Integer id) {
        String key = CACHE_PREFIX + id;
        Medic medic = messaging() ? (Medic) redisTemplate.opsForValue().get(key) : null;
        if (medic != null) {

            return medic;
        }

        medic = medicRepository.findWithSymptoms(id);
        if (medic != null) {
            if (messaging()) redisTemplate.opsForValue().set(key, medic, Duration.ofHours(6));

        }
        return medic;
    }
    
    public Medic saveMedic(Medic medic) {
        Medic saved = medicRepository.save(medic);
        // 清除旧缓存
        if (messaging()) redisTemplate.delete(CACHE_PREFIX + saved.getMedicId());
        return saved;
    }
}
