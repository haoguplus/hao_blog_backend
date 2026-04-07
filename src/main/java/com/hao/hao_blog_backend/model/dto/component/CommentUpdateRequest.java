package com.hao.hao_blog_backend.model.dto.component;

import lombok.Data;

@Data
public class CommentUpdateRequest {
    /**
     * 评论id
     */
    private Long id;
    /**
     * 状态 0-正常 1-待审核
     */
    private Integer status;
}
