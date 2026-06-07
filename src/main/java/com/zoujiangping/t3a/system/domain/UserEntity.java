package com.zoujiangping.t3a.system.domain;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor(staticName = "of")
public class UserEntity
{
    private String username;
    private Integer age;
}
