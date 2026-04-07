package com.hao.hao_blog_backend.model.dto.posts;

import com.hao.hao_blog_backend.Request.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class PostCommentQueryRequest extends PageRequest {
    /**
     * 说说ID
     */
    private Long postId;
}
