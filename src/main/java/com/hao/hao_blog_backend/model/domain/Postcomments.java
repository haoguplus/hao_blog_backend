package com.hao.hao_blog_backend.model.domain;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;
import lombok.Data;

/**
 * 说说评论表
 * @TableName postcomments
 */
@TableName(value ="postcomments")
@Data
public class Postcomments {
    /**
     * 
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 说说ID
     */
    private Long postId;

    /**
     * 评论者ID
     */
    private Long userId;

    /**
     * 回复的评论ID（0=一级评论）
     */
    private Long replyId;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 是否删除
     */
    @TableLogic
    private Integer isDeleted;

    /**
     * 
     */
    private Date createdAt;
}