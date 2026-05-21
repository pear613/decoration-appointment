package com.decoration.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.decoration.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ReviewMapper extends BaseMapper<Review> {
    @Select("SELECT AVG(rating) FROM review WHERE status = 1")
    Double selectAvgRating();
}
