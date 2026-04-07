package com.hao.hao_blog_backend.model.dto.posts;

import lombok.Data;

@Data
public class PostCommentPushRequest {
    /**
     * 说说ID
     */
    private Long postId;

    /**
     * 回复的评论ID（0=一级评论）
     */
    private Long replyId;

    /**
     * 评论内容
     */
    private String content;
}
