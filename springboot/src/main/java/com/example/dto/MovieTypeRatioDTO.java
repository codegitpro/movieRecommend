package com.example.dto;

/**
 * @Author: Ynw
 * @Date: 2026/01/26/20:17
 * @Description:
 */
public class MovieTypeRatioDTO {
    private String name;    // 分类名称
    private Integer value;  // 占比（百分比）

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }
}
