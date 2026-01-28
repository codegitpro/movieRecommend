package com.example.mapper;

import com.example.entity.Seen;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作seen相关数据接口
*/
public interface SeenMapper {

    /**
      * 新增
    */
    int insert(Seen seen);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(Seen seen);

    /**
      * 根据ID查询
    */
    Seen selectById(Integer id);

    /**
      * 查询所有
    */
    List<Seen> selectAll(Seen seen);

    @Select("select * from seen where user_id = #{userId} and movie_id = #{movieId}")
    Seen selectByUserIdAndMovieId(@Param("userId") Integer userId, @Param("movieId") Integer movieId);
}

