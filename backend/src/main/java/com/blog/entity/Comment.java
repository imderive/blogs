package com.blog.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Comment {
    private Long id;
    private Long articleId;
    private Long parentId;
    private String nickname;
    private String email;
    private String website;
    private String content;
    private String avatar;
    private Integer isAdmin;
    private LocalDateTime createTime;

    // 子回复
    private List<Comment> children;
}
