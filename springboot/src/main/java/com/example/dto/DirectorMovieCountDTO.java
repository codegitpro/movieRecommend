package com.example.dto;

/**
 * @Author: Ynw
 * @Date: 2026/01/26/20:17
 * @Description:
 */
public class DirectorMovieCountDTO {
    private String name;    // 导演姓名
    private Integer count;  // 电影数量

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }
}
