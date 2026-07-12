package com.blog.controller;

import com.blog.common.Result;
import com.blog.dto.ArticleDTO;
import com.blog.dto.ArticleQueryDTO;
import com.blog.entity.Article;
import com.blog.service.ArticleService;
import com.github.pagehelper.PageInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "文章接口")
@RestController
@RequestMapping("/api")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @Operation(summary = "前台-文章分页列表")
    @GetMapping("/articles")
    public Result<PageInfo<Article>> list(ArticleQueryDTO query) {
        query.setStatus(1); // 前台只查已发布
        return Result.success(articleService.page(query));
    }

    @Operation(summary = "前台-文章详情")
    @GetMapping("/articles/{id}")
    public Result<Article> detail(@PathVariable Long id) {
        return Result.success(articleService.detail(id));
    }

    @Operation(summary = "前台-归档列表")
    @GetMapping("/articles/archive")
    public Result<List<Article>> archive() {
        return Result.success(articleService.archive());
    }

    @Operation(summary = "前台-热门文章")
    @GetMapping("/articles/hot")
    public Result<List<Article>> hot() {
        return Result.success(articleService.hotArticles());
    }

    @Operation(summary = "后台-文章分页列表")
    @GetMapping("/admin/articles")
    public Result<PageInfo<Article>> adminList(ArticleQueryDTO query) {
        return Result.success(articleService.page(query));
    }

    @Operation(summary = "后台-新增/编辑文章")
    @PostMapping("/admin/articles")
    public Result<?> save(@Valid @RequestBody ArticleDTO dto) {
        articleService.save(dto);
        return Result.success();
    }

    @Operation(summary = "后台-删除文章")
    @DeleteMapping("/admin/articles/{id}")
    public Result<?> delete(@PathVariable Long id) {
        articleService.delete(id);
        return Result.success();
    }

    @Operation(summary = "后台-仪表盘数据")
    @GetMapping("/admin/dashboard")
    public Result<?> dashboard() {
        return Result.success(articleService.dashboard());
    }
}
