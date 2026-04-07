package com.hao.hao_blog_backend.model.dto.posts;

import com.hao.hao_blog_backend.Request.PageRequest;
import lombok.Data;

import java.util.List;

@Data
public class PostsQueryRequest extends PageRequest {
    private Long id;
    /**
     * 文字内容
     */
    private String content;

    /**
     * 类型：1=图文 2=视频 3=分享
     */
    private Integer postType;

    /**
     * 标签，序列化json
     */
    private String tags;
    /**
     * 心情：0=无 1=开心 2=难过 3=激动 4=平静 5=失落 6=治愈
     */
    private Integer mood;

    /**
     * 权限：1=公开 2=仅自己
     */
    private Integer privacy;
}
