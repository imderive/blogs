package com.blog.service;

import com.blog.dto.CommentDTO;
import com.blog.entity.Comment;
import com.blog.mapper.CommentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {

    @Autowired
    private CommentMapper commentMapper;

    public List<Comment> listByArticle(Long articleId) {
        List<Comment> comments = commentMapper.selectByArticleId(articleId);
        for (Comment comment : comments) {
            List<Comment> children = commentMapper.selectByParentId(comment.getId());
            comment.setChildren(children);
        }
        return comments;
    }

    public void add(CommentDTO dto) {
        Comment comment = new Comment();
        comment.setArticleId(dto.getArticleId());
        comment.setParentId(dto.getParentId());
        comment.setNickname(dto.getNickname());
        comment.setEmail(dto.getEmail());
        comment.setWebsite(dto.getWebsite());
        comment.setContent(dto.getContent());
        comment.setIsAdmin(0);
        commentMapper.insert(comment);
    }

    public void delete(Long id) {
        commentMapper.deleteById(id);
    }
}
