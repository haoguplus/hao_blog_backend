package com.hao.hao_blog_backend.constan;

import com.hao.hao_blog_backend.model.dto.vo.CategoriesVo;
import com.hao.hao_blog_backend.model.dto.vo.TagsVo;

import java.util.ArrayList;
import java.util.List;

public interface ArticleConstan {
    List<CategoriesVo> CATEGORIES = List.of(
          new CategoriesVo(1,"前后端"),
          new CategoriesVo(2,"AI学习"),
          new CategoriesVo(3,"算法基础"),
          new CategoriesVo(4,"生活分享"),
          new CategoriesVo(5,"学习记录")
    );

    List<TagsVo> TAGS = List.of(
            new TagsVo(1, "Java"),
            new TagsVo(2, "SpringBoot"),
            new TagsVo(3, "Vue"),
            new TagsVo(4, "JavaScript"),
            new TagsVo(5, "MySQL"),
            new TagsVo(6, "Redis"),
            new TagsVo(7, "MyBatis"),
            new TagsVo(8, "HTML"),
            new TagsVo(9, "CSS"),
            new TagsVo(10, "React"),
            new TagsVo(11, "微服务"),
            new TagsVo(12, "Linux"),
            new TagsVo(13, "Git"),
            new TagsVo(14, "Python"),
            new TagsVo(15, "面试"),
            new TagsVo(16, "后端"),
            new TagsVo(17, "前端"),
            new TagsVo(18, "小程序"),
            new TagsVo(19, "Docker"),
            new TagsVo(20, "计算机基础"),
            // 生活类标签（新增）
            new TagsVo(21, "日常随笔"),
            new TagsVo(22, "读书笔记"),
            new TagsVo(23, "心情日记"),
            new TagsVo(24, "美食"),
            new TagsVo(25, "旅行"),
            new TagsVo(26, "摄影"),
            new TagsVo(27, "电影"),
            new TagsVo(28, "音乐"),
            new TagsVo(29, "健身"),
            new TagsVo(30, "学习打卡"),
            new TagsVo(31, "成长感悟"),
            new TagsVo(32, "自律"),
            new TagsVo(33, "生活记录"),
            new TagsVo(34, "职场"),
            new TagsVo(35, "情感")
    );
}
