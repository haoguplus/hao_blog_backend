package com.hao.hao_blog_backend.model.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 文章评论表
 * @TableName blog_comment
 */
@TableName(value ="blog_comment")
@Data
public class BlogComment {
    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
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

    /**
     * 点赞数量
     */
    private Integer likeCount;

    /**
     * 软删除 0-未删除 1-已删除
     */
    @TableLogic
    private Integer isDeleted;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}