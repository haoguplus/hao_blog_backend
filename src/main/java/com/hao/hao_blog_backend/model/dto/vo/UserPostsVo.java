package com.hao.hao_blog_backend.model.dto.vo;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.hao.hao_blog_backend.execption.ThrowUtils;
import com.hao.hao_blog_backend.model.domain.Userposts;
import io.swagger.v3.core.util.Json;
import lombok.Data;
import nonapi.io.github.classgraph.json.JSONUtils;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
public class UserPostsVo {
    /**
     * 说说唯一ID
     */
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
    private List<String> imageList;

    /**
     * 类型：1=图文 2=视频 3=分享
     */
    private Integer postType;

    /**
     * 标签，序列化json
     */
    private List<String> tags;

    /**
     * 心情：0=无 1=开心 2=难过 3=激动 4=平静 5=失落 6=治愈
     */
    private Integer mood;


    /**
     * 是否置顶
     */
    private Integer isTop;

    /**
     * 是否点赞
     */
    private Boolean isLike;


    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 评论数
     */
    private Integer commentCount;

    /**
     * 发布时间
     */
    private Date createdAt;

    public static Userposts toUserposts(UserPostsVo userPostsVo) {
        if (userPostsVo == null) return null;
        Userposts userposts = new Userposts();
        BeanUtils.copyProperties(userPostsVo, userposts);
        userposts.setTags(JSONUtil.toJsonStr(userPostsVo.getTags()));
        return userposts;
    }
    public static UserPostsVo toUserPostsVo(Userposts userposts){
        if(userposts == null)return null;
        UserPostsVo userPostsVo = new UserPostsVo();
        BeanUtils.copyProperties(userposts, userPostsVo);
        if(StrUtil.isNotBlank(userposts.getTags()))userPostsVo.setTags(JSONUtil.toList(userposts.getTags(), String.class));
        else{
            userPostsVo.setTags(new ArrayList<String>());
        }

        return userPostsVo;
    }

}
