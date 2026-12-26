package com.phms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.phms.pojo.Medic;

public interface MedicRepository extends JpaRepository<Medic, Integer> {
    @Query("SELECT m FROM Medic m LEFT JOIN FETCH m.symptoms WHERE m.medicId = :id")
    Medic findWithSymptoms(@Param("id") Integer id);
}