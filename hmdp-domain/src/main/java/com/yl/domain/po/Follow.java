package com.yl.domain.po;

import java.io.Serial;
import java.time.LocalDateTime;
import java.io.Serializable;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Follow implements Serializable {

    @Serial
    private static final long serialVersionUID = 6153002737380827148L;
    /**
     * 主键
     */
    private Long id;
    /**
     * 用户id
     */
    private Long userId;
    /**
     * 关联的用户id
     */
    private Long followUserId;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
