package com.phms.pojo;

import javax.persistence.*;
import java.util.Date;
import java.util.List;
import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "medic")
@JsonIgnoreProperties(value = {"hibernateLazyInitializer"})
public class Medic implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer medicId;
    
    @Column(name = "medic_name", length = 100, nullable = false)
    private String medic_name;
    
    @Column(name = "medic_price", length = 20)
    private String medic_price;
    
    @Column(name = "medic_info", columnDefinition = "TEXT")
    private String medic_info;
    
    @Temporal(TemporalType.DATE)
    @Column(name = "produce_time")
    private Date produce_time;
    
    @Temporal(TemporalType.DATE)
    @Column(name = "out_time")
    private Date out_time;

    @OneToMany(mappedBy = "medic", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Symptom> symptoms;

    public Medic() {
        super();
    }

    // Getter 和 Setter 方法
    public Integer getMedicId() {
        return medicId;
    }

    public void setMedicId(Integer medicId) {
        this.medicId = medicId;
    }

    public String getMedic_name() {
        return medic_name;
    }

    public void setMedic_name(String medic_name) {
        this.medic_name = medic_name;
    }

    public String getMedic_price() {
        return medic_price;
    }

    public void setMedic_price(String medic_price) {
        this.medic_price = medic_price;
    }

    public String getMedic_info() {
        return medic_info;
    }

    public void setMedic_info(String medic_info) {
        this.medic_info = medic_info;
    }

    public Date getProduce_time() {
        return produce_time;
    }

    public void setProduce_time(Date produce_time) {
        this.produce_time = produce_time;
    }

    public Date getOut_time() {
        return out_time;
    }

    public void setOut_time(Date out_time) {
        this.out_time = out_time;
    }

    public List<Symptom> getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(List<Symptom> symptoms) {
        this.symptoms = symptoms;
    }
}