package com.zoujiangping.t3a.system.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.zoujiangping.t3a.common.domain.dto.page.PageQuery;
import com.zoujiangping.t3a.system.domain.dto.SortDTO;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;


@Data
@AllArgsConstructor(staticName = "of")
public class SysUserQuery extends PageQuery {
    private Long id;
    private String username;
    private String email;

    @JsonProperty("is_enabled") // 防以后有 POST 请求体接收 JSON 的需求
    private Boolean isEnabled;
    private Boolean deleted;

    // 使用 @JsonIgnore 告诉 Jackson 彻底忽略这个非标准的 Setter 方法，不要把它当成一个独立的属性
    @JsonIgnore
    public void setIs_enabled(Boolean isEnabled) {
        this.isEnabled = isEnabled;
    }

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    // 👇 多字段排序参数
    private List<SortDTO> sorts;
}
