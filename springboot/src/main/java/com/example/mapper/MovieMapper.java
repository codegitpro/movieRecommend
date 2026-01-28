package com.example.mapper;

import com.example.entity.Movie;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作movie相关数据接口
*/
public interface MovieMapper {

    /**
      * 新增
    */
    int insert(Movie movie);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(Movie movie);

    /**
      * 根据ID查询
    */
    Movie selectById(Integer id);

    /**
      * 查询所有
    */
    List<Movie> selectAll(Movie movie);

    @Select("select * from movie where str_to_date(date, '%Y-%m-%d') > '2025-01-01' order by count desc limit 15")
    List<Movie> selectTop15();

    @Select("select * from movie where type_id = #{id}")
    List<Movie> selectByTypeId(Integer id);

    @Select("select * from movie where director_id = #{id}")
    List<Movie> selectByDirectorId(Integer id);

    @Select("select * from movie where name like concat('%', #{name}, '%')")
    List<Movie> selectByName(String name);

   @Select("select * from movie where str_to_date(date, '%Y-%m-%d') > '2025-01-01' order by score desc limit 15;")
    List<Movie> selectRankTop15();

    @Select("select * from movie where director_id = #{id} order by count desc, score desc limit 5" )
    List<Movie> selectByDRank(Integer id);

    @Select("select count(*) from movie where type_id = #{typeId} and score < #{score}")
    int countMoviesHigherThanScoreByType(@Param("typeId") Integer typeId,@Param("score") Float score);

    @Select("select count(*) from movie where type_id = #{typeId}")
    int countMoviesByType(@Param("typeId") Integer typeId);
}
