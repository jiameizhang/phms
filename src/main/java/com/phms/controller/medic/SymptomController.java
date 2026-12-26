package com.phms.controller.medic;

import com.phms.pojo.Symptom;
import com.phms.service.SymptomService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/symptom")
public class SymptomController {

    @Autowired
    private SymptomService symptomService;

    /**
     * 保存症状
     * @param symptom 症状对象
     * @return 保存结果
     */
    @PostMapping("/save")
    public ResponseEntity<?> saveSymptom(@RequestBody Symptom symptom) {
        symptomService.saveSymptom(symptom);
        return ResponseEntity.ok("症状保存成功");
    }

    @GetMapping("/testSymptoms/{medicId}")
    public ResponseEntity<?> testSymptoms(@PathVariable("medicId") Integer medicId) {
        List<Symptom> symptoms = symptomService.getSymptomsByMedicId(medicId);
        return ResponseEntity.ok(symptoms);
    }
}
