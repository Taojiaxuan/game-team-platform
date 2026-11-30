package com.gameteam.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 战队
 */
@Data
public class Team {

    private Long id;

    /** 战队名称 */
    private String name;

    /** 战队标签 / 口号 */
    private String tag;

    /** 队长姓名 */
    private String captainName;

    /** 联系方式 */
    private String contactPhone;

    /** 战队介绍 */
    private String description;

    private LocalDateTime createTime;
}
