package com.hao.hao_blog_backend.model.dto.posts;

import lombok.Data;

import java.util.List;

@Data
public class PostUpdateRequest {
    private Long id;
    /**
     * 文字内容
     */
    private String content;

    /**
     * 图片/视频列表
     */
    private List<String> imageList;

    /**
     * 类型：1=图文 2=视频 3=分享
     */
    private Integer postType;

    /**
     * 标签，序列化json
     */
    private List<String> tags;

    /**
     * 心情：0=无 1=开心 2=难过 3=激动 4=平静 5=失落 6=治愈
     */
    private Integer mood = 0;

    /**
     * 权限：1=公开 2=仅自己
     */
    private Integer privacy = 1;

    /**
     * 是否置顶
     */
    private Integer isTop = 0;
}
