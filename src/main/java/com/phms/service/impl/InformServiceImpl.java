package com.phms.service.impl;

import com.github.pagehelper.PageHelper;
import com.phms.mapper.InformMapper;
import com.phms.pojo.Inform;
import com.phms.service.InformService;

import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class InformServiceImpl implements InformService {
    @Autowired
    private InformMapper informMapper;

    @Override
    public List<Inform> getLatestInform(int limit) {
        return informMapper.selectLatestInform(limit);
    }

    @Override
    public List<Inform> findAll() {
        return informMapper.findAll();
    }

    @Override
    public Inform view(Long id) {
        incrementViewCount(id); // 增加浏览次数
        return informMapper.selectById(id);
    }

    @Override
    public Inform getInformById(Long id) {
        return informMapper.selectById(id);
    }

    @Override
    public List<Inform> getLatestInforms(int limit) {
        return informMapper.selectLatestInform(limit);
    }

    @Override
    public List<Inform> getAllInforms() {
        return informMapper.findAll();
    }

    @Override
    public Inform getById(Long id) {
        return informMapper.selectById(id);
    }

    @Override
    public boolean add(Inform inform) {
        return informMapper.insert(inform) > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        return informMapper.deleteById(id) > 0;
    }

    @Override
    public boolean update(Inform inform) {
        return informMapper.update(inform) > 0;
    }

    @Override
    public void incrementViewCount(Long id) {
        informMapper.incrementViewCount(id);
    }

    @Override
    public long getTotalCount() {
        return informMapper.count();
    }
    @Override
    public List<Inform> getInformList(int page, int limit, String search, String orderBy) {
        try {
            if (orderBy == null || orderBy.isEmpty()) {
                orderBy = "createTime DESC"; // 修改为createTime
            }
            // 使用PageHelper的分页
            PageHelper.startPage(page, limit);
            return informMapper.findByPage(search, orderBy);
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }
	@Override
	public long countWithSearch(String search) {
		return informMapper.countWithSearch(search);
	}
}