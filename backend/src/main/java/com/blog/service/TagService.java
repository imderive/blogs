package com.blog.service;

import com.blog.entity.Tag;
import com.blog.mapper.TagMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TagService {

    @Autowired
    private TagMapper tagMapper;

    public List<Tag> list() {
        return tagMapper.selectAll();
    }

    public void save(Tag tag) {
        if (tag.getId() != null) {
            tagMapper.update(tag);
        } else {
            tagMapper.insert(tag);
        }
    }

    public void delete(Long id) {
        tagMapper.deleteById(id);
    }
}
