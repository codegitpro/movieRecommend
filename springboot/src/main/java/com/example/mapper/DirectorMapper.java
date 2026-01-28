package com.example.mapper;

import com.example.entity.Director;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作director相关数据接口
*/
public interface DirectorMapper {

    /**
      * 新增
    */
    int insert(Director director);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(Director director);

    /**
      * 根据ID查询
    */
    Director selectById(Integer id);

    /**
      * 查询所有
    */
    List<Director> selectAll(Director director);

    @Select("select * from director where username = #{username}")
    Director selectByUsername(String username);
}
