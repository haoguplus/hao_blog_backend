package com.hao.hao_blog_backend.model.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 
 * @TableName blog_comment_like
 */
@TableName(value ="blog_comment_like")
@Data
public class BlogCommentLike {
    /**
     * 
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 评论ID
     */
    private Long comment_id;

    /**
     * 用户ID
     */
    private Long user_id;

    /**
     * 
     */
    private Date create_time;
}