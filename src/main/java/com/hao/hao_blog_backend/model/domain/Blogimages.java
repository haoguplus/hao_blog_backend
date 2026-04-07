package com.hao.hao_blog_backend.model.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 博客图片资源表（驼峰）
 * @TableName blogimages
 */
@TableName(value ="blogimages")
@Data
public class Blogimages {
    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 原始文件名
     */
    private String imageName;

    /**
     * 存储文件名（唯一）
     */
    private String saveName;

    /**
     * 文件相对路径
     */
    private String filePath;

    /**
     * 完整访问URL
     */
    private String fileUrl;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * MIME类型
     */
    private String fileType;

    /**
     * 文件后缀 jpg/png/webp
     */
    private String fileExt;

    /**
     * 图片宽度
     */
    private Integer width;

    /**
     * 图片高度
     */
    private Integer height;

    /**
     * 缩略图路径
     */
    private String thumbPath;

    /**
     * 来源 1文章配图 2封面 3头像 4其他
     */
    private Integer sourceType;

    /**
     * 关联ID（文章ID/用户ID）
     */
    private Long sourceId;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 状态 1正常 0禁用 2已删除
     */
    private Integer status;

    /**
     * 上传时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}