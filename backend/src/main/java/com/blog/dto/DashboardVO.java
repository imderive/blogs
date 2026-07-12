package com.blog.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class DashboardVO {
    private int articleCount;
    private int categoryCount;
    private int tagCount;
    private int commentCount;
    private int totalViews;
    private List<Map<String, Object>> weeklyViews;
}
