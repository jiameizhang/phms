package com.phms.pojo;

import java.io.Serializable;

import javax.persistence.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "symptom") // 确保表名与数据库一致
public class Symptom implements Serializable{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer symptomId;

    @Column(name = "symptom_name", nullable = false) // 确保列名与数据库一致
    private String symptom_name;

    @Column(name = "symptom_info")
    private String symptom_info;

    @ManyToOne
    @JoinColumn(name = "medic_id")
    @JsonIgnore // 添加这行防止循环序列化
    private Medic medic;

    public Integer getSymptomId() {
        return symptomId;
    }

    public void setSymptomId(Integer symptomId) {
        this.symptomId = symptomId;
    }

    public String getSymptom_name() {
        return symptom_name;
    }

    public void setSymptom_name(String symptom_name) {
        this.symptom_name = symptom_name;
    }

    public String getSymptom_info() {
        return symptom_info;
    }

    public void setSymptom_info(String symptom_info) {
        this.symptom_info = symptom_info;
    }

    public Medic getMedic() {
        return medic;
    }

    public void setMedic(Medic medic) {
        this.medic = medic;
    }
}