package com.phms.service;

import java.util.List;

import com.phms.pojo.Pet;

public interface PetService {
    void update(Pet po);

    void add(Pet po);

    void deleteById(Long id);

    Object getAllByLimit(Pet po);

	Pet getById(Long id);
	Pet selectByPrimaryKey(Long id); 
	List<Pet> getPetsByUserId(Long userId); 
}
