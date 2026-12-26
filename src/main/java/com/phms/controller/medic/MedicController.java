package com.phms.controller.medic;

import com.phms.mapper.MedicMapper;
import com.phms.pojo.Medic;
import com.phms.repository.MedicRepository;
import com.phms.repository.SymptomRepository;
import com.phms.service.MedicService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/medic") 
public class MedicController {
	@Autowired
	private MedicService medicService;

    @Autowired
    private MedicRepository medicRepository;

    @Autowired
    private SymptomRepository symptomRepository;
    @Autowired
    private MedicMapper medicMapper;

    /**
     * 获取药品及其症状（级联查询）
     * @param id 药品ID
     * @return 药品和症状数据
     */
    @GetMapping("/getOneWithSymptoms/{id}")
    public ResponseEntity<?> getOneWithSymptoms(@PathVariable("id") Integer id) {
        Medic medic = medicService.getMedicWithSymptomsById(id); 
        if (medic != null) {
            System.out.println(">>> Controller 返回 medic: " + medic);
            return ResponseEntity.ok(medic);
        } else {
            return ResponseEntity.status(404).body("药品未找到");
        }
    }

    /**
     * 示例：保存药品和症状
     */
    @PostMapping("/save")
    public ResponseEntity<?> saveMedicWithSymptoms(@RequestBody Medic medic) {
        medicRepository.save(medic);
        return ResponseEntity.ok("保存成功");
    }
    @GetMapping("/getOneWithSymptoms")
    public ResponseEntity<?> getOneWithSymptoms() {
        System.out.println("接口被调用"); 
        return ResponseEntity.ok("测试数据");
    }
    @GetMapping("/getOne/{id}")
    public ResponseEntity<Medic> getMedicById(@PathVariable Integer id) {
        Optional<Medic> medic = medicRepository.findById(id);
        return medic.map(ResponseEntity::ok)
                     .orElseGet(() -> ResponseEntity.notFound().build());
    }
    @GetMapping("/available")
    public List<Medic> getAvailable() {
        return medicMapper.getAvailableMedic(); 
    }
}