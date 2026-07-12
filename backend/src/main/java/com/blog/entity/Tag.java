package com.blog.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Tag {
    private Long id;
    private String name;
    private String color;
    private LocalDateTime createTime;
    private Integer articleCount;
}
