package com.hao.hao_blog_backend.model.domain;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;
import java.util.List;

import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.v3.core.util.Json;
import lombok.Data;
import org.apache.ibatis.type.TypeHandler;

/**
 * 用户说说表
 * @TableName userposts
 */

@TableName(value ="userposts",autoResultMap = true)
@Data
public class Userposts {
    /**
     * 说说唯一ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 发布者用户ID
     */
    private Long userId;

    /**
     * 文字内容
     */
    private String content;

    /**
     * 图片/视频列表
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> imageList;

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

    /**
     * 是否置顶
     */
    private Integer isTop;

    /**
     * 是否删除
     */
    @TableLogic
    private Integer isDeleted;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 评论数
     */
    private Integer commentCount;

    /**
     * 分享数
     */
    private Integer shareCount;

    /**
     * 发布时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
}