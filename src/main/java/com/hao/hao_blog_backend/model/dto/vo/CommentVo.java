package com.hao.hao_blog_backend.model.dto.vo;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.util.Date;
@Data
public class CommentVo {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 文章ID
     */
    private Long articleId;

    /**
     * 评论用户
     */
    private UserVo user;


    /**
     * 评论用户ID
     */
    private Long userId;

    /**
     * 回复的用户
     */
    private UserVo replyUser;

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
     * 点赞数量
     */
    private Integer likeCount;

    /**
     * 当前用户是否点赞
     */
    private Boolean isLike;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;


}
