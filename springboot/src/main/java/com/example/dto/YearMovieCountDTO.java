package com.example.dto;

/**
 * @Author: Ynw
 * @Date: 2026/01/26/20:17
 * @Description:
 */
public class YearMovieCountDTO {
    private String year;    // 年份
    private Integer count;  // 电影数量

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }
}
