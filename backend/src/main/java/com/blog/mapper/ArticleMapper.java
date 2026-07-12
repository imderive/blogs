package com.blog.mapper;

import com.blog.dto.ArticleQueryDTO;
import com.blog.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

@Mapper
public interface ArticleMapper {

    List<Article> selectPage(ArticleQueryDTO query);

    @Select("SELECT a.*, c.name AS category_name FROM article a LEFT JOIN category c ON a.category_id = c.id WHERE a.id = #{id}")
    Article selectById(Long id);

    int insert(Article article);

    int update(Article article);

    int deleteById(Long id);

    int insertArticleTags(@Param("articleId") Long articleId, @Param("tagIds") List<Long> tagIds);

    int deleteArticleTags(Long articleId);

    @Select("SELECT tag_id FROM article_tag WHERE article_id = #{articleId}")
    List<Long> selectTagIdsByArticleId(Long articleId);

    @Update("UPDATE article SET view_count = view_count + 1 WHERE id = #{id}")
    int incrementViewCount(Long id);

    @Update("UPDATE article SET like_count = like_count + 1 WHERE id = #{id}")
    int incrementLikeCount(Long id);

    @Select("SELECT COUNT(*) FROM article WHERE status = 1")
    int countPublished();

    @Select("SELECT COALESCE(SUM(view_count), 0) FROM article")
    int totalViews();

    @Select("SELECT * FROM article WHERE status = 1 ORDER BY view_count DESC LIMIT #{limit}")
    List<Article> selectHot(@Param("limit") int limit);

    @Select("SELECT a.*, c.name AS category_name FROM article a LEFT JOIN category c ON a.category_id = c.id WHERE a.status = 1 ORDER BY a.create_time DESC")
    List<Article> selectArchive();

    List<Map<String, Object>> selectWeeklyViews();
}
