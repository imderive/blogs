package com.blog.controller;

import com.blog.common.Result;
import com.blog.dto.CommentDTO;
import com.blog.entity.Comment;
import com.blog.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "评论接口")
@RestController
@RequestMapping("/api")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @Operation(summary = "获取文章评论列表")
    @GetMapping("/articles/{articleId}/comments")
    public Result<List<Comment>> list(@PathVariable Long articleId) {
        return Result.success(commentService.listByArticle(articleId));
    }

    @Operation(summary = "发表评论")
    @PostMapping("/comments")
    public Result<?> add(@Valid @RequestBody CommentDTO dto) {
        commentService.add(dto);
        return Result.success();
    }

    @Operation(summary = "后台-删除评论")
    @DeleteMapping("/admin/comments/{id}")
    public Result<?> delete(@PathVariable Long id) {
        commentService.delete(id);
        return Result.success();
    }
}
