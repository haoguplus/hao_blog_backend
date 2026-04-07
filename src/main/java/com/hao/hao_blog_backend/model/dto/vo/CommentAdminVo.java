package com.hao.hao_blog_backend.model.dto.vo;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.util.Date;

@Data
public class CommentAdminVo {
        /**
         * 主键ID
         */
        private Long id;

        /**
         * 文章ID
         */
        private Long articleId;

        /**
         * 评论用户ID
         */
        private UserVo user;

        /**
         * 回复的用户ID（null表示评论文章）
         */
        private UserVo replyUser;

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
         * 创建时间
         */
        private Date createTime;

        /**
         * 更新时间
         */
        private Date updateTime;


}
