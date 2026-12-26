package com.phms.service;

import java.util.List;

import com.phms.pojo.Inform;

public interface InformService {
    List<Inform> getLatestInform(int limit);
    Inform getById(Long id);
    boolean add(Inform inform);
    boolean deleteById(Long id);
    boolean update(Inform inform);
    Inform view(Long id);
    List<Inform> getAllInforms();
	long getTotalCount();
	List<Inform> getLatestInforms(int limit);
	Inform getInformById(Long id);
	void incrementViewCount(Long id);
	List<Inform> findAll();
    List<Inform> getInformList(int page, int limit, String search, String orderBy);
    long countWithSearch(String search);
	
}
