package com.hao.hao_blog_backend.model.dto.component;

import lombok.Data;

@Data
public class ComponentPushRequest {
    /**
     * 文章ID
     */
    private Long articleId;

    /**
     * 回复的用户ID（null表示评论文章）
     */
    private Long replyUserId;
    /**
     * 父评论ID（null表示顶级评论）
     */
    private Long parentId;

    /**
     * 评论内容
     */
    private String content;

}
