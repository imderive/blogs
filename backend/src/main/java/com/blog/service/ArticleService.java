package com.blog.service;

import com.blog.dto.ArticleDTO;
import com.blog.dto.ArticleQueryDTO;
import com.blog.dto.DashboardVO;
import com.blog.entity.Article;
import com.blog.entity.Tag;
import com.blog.mapper.ArticleMapper;
import com.blog.mapper.CategoryMapper;
import com.blog.mapper.CommentMapper;
import com.blog.mapper.TagMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class ArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private CommentMapper commentMapper;

    public PageInfo<Article> page(ArticleQueryDTO query) {
        PageHelper.startPage(query.getPage(), query.getPageSize());
        List<Article> list = articleMapper.selectPage(query);
        // 加载标签
        for (Article article : list) {
            List<Tag> tags = tagMapper.selectByArticleId(article.getId());
            article.setTagNames(tags.stream().map(Tag::getName).reduce((a, b) -> a + "," + b).orElse(""));
        }
        return new PageInfo<>(list);
    }

    public Article detail(Long id) {
        articleMapper.incrementViewCount(id);
        Article article = articleMapper.selectById(id);
        if (article != null) {
            List<Tag> tags = tagMapper.selectByArticleId(article.getId());
            article.setTagNames(tags.stream().map(Tag::getName).reduce((a, b) -> a + "," + b).orElse(""));
        }
        return article;
    }

    @Transactional
    @CacheEvict(value = "homeCache", allEntries = true)
    public void save(ArticleDTO dto) {
        Article article = new Article();
        article.setTitle(dto.getTitle());
        article.setSummary(dto.getSummary());
        article.setContent(dto.getContent());
        article.setCoverImage(dto.getCoverImage());
        article.setCategoryId(dto.getCategoryId());
        article.setIsTop(dto.getIsTop() != null ? dto.getIsTop() : 0);
        article.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);

        if (dto.getId() != null) {
            article.setId(dto.getId());
            articleMapper.update(article);
            articleMapper.deleteArticleTags(dto.getId());
        } else {
            articleMapper.insert(article);
        }

        if (dto.getTagIds() != null && !dto.getTagIds().isEmpty()) {
            articleMapper.insertArticleTags(article.getId(), dto.getTagIds());
        }
    }

    @Transactional
    @CacheEvict(value = "homeCache", allEntries = true)
    public void delete(Long id) {
        articleMapper.deleteArticleTags(id);
        commentMapper.deleteByArticleId(id);
        articleMapper.deleteById(id);
    }

    @Cacheable(value = "homeCache", key = "'hotArticles'")
    public List<Article> hotArticles() {
        return articleMapper.selectHot(5);
    }

    public List<Article> archive() {
        List<Article> list = articleMapper.selectArchive();
        for (Article article : list) {
            List<Tag> tags = tagMapper.selectByArticleId(article.getId());
            article.setTagNames(tags.stream().map(Tag::getName).reduce((a, b) -> a + "," + b).orElse(""));
        }
        return list;
    }

    public DashboardVO dashboard() {
        return DashboardVO.builder()
                .articleCount(articleMapper.countPublished())
                .categoryCount(categoryMapper.count())
                .tagCount(tagMapper.count())
                .commentCount(commentMapper.count())
                .totalViews(articleMapper.totalViews())
                .weeklyViews(articleMapper.selectWeeklyViews())
                .build();
    }
}
