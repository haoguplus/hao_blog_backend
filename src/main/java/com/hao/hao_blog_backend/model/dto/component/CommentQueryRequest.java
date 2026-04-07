package com.hao.hao_blog_backend.model.dto.component;


import com.hao.hao_blog_backend.Request.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
public class CommentQueryRequest extends PageRequest {

    private Long id;

    /**
     * 文章ID
     */
    private Long articleId;

    /**
     * 评论用户ID
     */
    private Long userId;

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

    /**
     * 状态 0-正常 1-待审核
     */
    private Integer status;


}
