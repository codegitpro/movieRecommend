package com.example.mapper;

import com.example.entity.Towatch;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作towatch相关数据接口
*/
public interface TowatchMapper {

    /**
      * 新增
    */
    int insert(Towatch towatch);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(Towatch towatch);

    /**
      * 根据ID查询
    */
    Towatch selectById(Integer id);

    /**
      * 查询所有
    */
    List<Towatch> selectAll(Towatch towatch);

    @Select("select * from towatch where user_id = #{userId} and movie_id = #{movieId}")
    Towatch selectByUserIdAndMovieId(@Param("userId") Integer userId, @Param("movieId") Integer movieId);

    @Delete("delete from towatch where user_id = #{userId} and movie_id = #{movieId}")
    void deleteByUserIdAndMovieId(@Param("userId") Integer userId, @Param("movieId") Integer movieId);
}

