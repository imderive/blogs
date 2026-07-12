package com.blog.mapper;

import com.blog.entity.Category;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CategoryMapper {

    @Select("SELECT c.*, (SELECT COUNT(*) FROM article WHERE category_id = c.id AND status = 1) AS article_count FROM category c ORDER BY sort ASC")
    List<Category> selectAll();

    @Select("SELECT c.*, (SELECT COUNT(*) FROM article WHERE category_id = c.id AND status = 1) AS article_count FROM category c WHERE c.id = #{id}")
    Category selectById(Long id);

    @Insert("INSERT INTO category (name, description, sort, create_time) VALUES (#{name}, #{description}, #{sort}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Category category);

    @Update("UPDATE category SET name = #{name}, description = #{description}, sort = #{sort} WHERE id = #{id}")
    int update(Category category);

    @Delete("DELETE FROM category WHERE id = #{id}")
    int deleteById(Long id);

    @Select("SELECT COUNT(*) FROM category")
    int count();
}
