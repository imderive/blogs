package com.blog.service;

import com.blog.entity.Category;
import com.blog.mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    public List<Category> list() {
        return categoryMapper.selectAll();
    }

    public void save(Category category) {
        if (category.getId() != null) {
            categoryMapper.update(category);
        } else {
            categoryMapper.insert(category);
        }
    }

    public void delete(Long id) {
        categoryMapper.deleteById(id);
    }
}
