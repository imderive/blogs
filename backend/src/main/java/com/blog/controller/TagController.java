package com.blog.controller;

import com.blog.common.Result;
import com.blog.entity.Tag;
import com.blog.service.TagService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@io.swagger.v3.oas.annotations.tags.Tag(name = "标签接口")
@RestController
@RequestMapping("/api")
public class TagController {

    @Autowired
    private TagService tagService;

    @Operation(summary = "获取标签列表")
    @GetMapping("/tags")
    public Result<List<Tag>> list() {
        return Result.success(tagService.list());
    }

    @Operation(summary = "后台-新增/编辑标签")
    @PostMapping("/admin/tags")
    public Result<?> save(@RequestBody Tag tag) {
        tagService.save(tag);
        return Result.success();
    }

    @Operation(summary = "后台-删除标签")
    @DeleteMapping("/admin/tags/{id}")
    public Result<?> delete(@PathVariable Long id) {
        tagService.delete(id);
        return Result.success();
    }
}
