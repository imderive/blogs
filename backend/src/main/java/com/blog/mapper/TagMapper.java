package com.blog.mapper;

import com.blog.entity.Tag;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TagMapper {

    @Select("SELECT t.*, (SELECT COUNT(*) FROM article_tag WHERE tag_id = t.id) AS article_count FROM tag t ORDER BY t.create_time DESC")
    List<Tag> selectAll();

    @Select("SELECT t.*, (SELECT COUNT(*) FROM article_tag WHERE tag_id = t.id) AS article_count FROM tag t WHERE t.id = #{id}")
    Tag selectById(Long id);

    @Insert("INSERT INTO tag (name, color, create_time) VALUES (#{name}, #{color}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Tag tag);

    @Update("UPDATE tag SET name = #{name}, color = #{color} WHERE id = #{id}")
    int update(Tag tag);

    @Delete("DELETE FROM tag WHERE id = #{id}")
    int deleteById(Long id);

    @Select("SELECT COUNT(*) FROM tag")
    int count();

    @Select("SELECT t.* FROM tag t INNER JOIN article_tag at ON t.id = at.tag_id WHERE at.article_id = #{articleId}")
    List<Tag> selectByArticleId(Long articleId);
}
