package com.hao.hao_blog_backend.model.dto.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.hao.hao_blog_backend.model.domain.Postcomments;
import com.hao.hao_blog_backend.model.domain.User;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.util.Date;

@Data
public class PostCommentVo {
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
     * 评论者ID
     */
    private UserVo user;


    /**
     * 回复的评论ID（0=一级评论）
     */
    private Long replyId;

    /**
     * 评论内容
     */
    private String content;
    /**
     *
     */
    private Date createdAt;

    public static PostCommentVo toCommentVo(Postcomments postcomments){
        if(postcomments == null)return null;
        PostCommentVo postCommentVo = new PostCommentVo();
        BeanUtils.copyProperties(postcomments,postCommentVo);
        return postCommentVo;
    }
}
