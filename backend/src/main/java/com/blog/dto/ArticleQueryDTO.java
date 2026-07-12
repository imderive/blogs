package com.blog.dto;

import lombok.Data;

@Data
public class ArticleQueryDTO {
    private Integer page = 1;
    private Integer pageSize = 10;
    private String keyword;
    private Long categoryId;
    private Long tagId;
    private Integer status;
}
