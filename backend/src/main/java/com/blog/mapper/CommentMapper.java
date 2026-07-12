package com.blog.mapper;

import com.blog.entity.Comment;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CommentMapper {

    @Select("SELECT * FROM comment WHERE article_id = #{articleId} AND parent_id IS NULL ORDER BY create_time DESC")
    List<Comment> selectByArticleId(Long articleId);

    @Select("SELECT * FROM comment WHERE parent_id = #{parentId} ORDER BY create_time ASC")
    List<Comment> selectByParentId(Long parentId);

    @Insert("INSERT INTO comment (article_id, parent_id, nickname, email, website, content, avatar, is_admin, create_time) " +
            "VALUES (#{articleId}, #{parentId}, #{nickname}, #{email}, #{website}, #{content}, #{avatar}, #{isAdmin}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Comment comment);

    @Delete("DELETE FROM comment WHERE id = #{id}")
    int deleteById(Long id);

    @Delete("DELETE FROM comment WHERE article_id = #{articleId}")
    int deleteByArticleId(Long articleId);

    @Select("SELECT COUNT(*) FROM comment")
    int count();
}
