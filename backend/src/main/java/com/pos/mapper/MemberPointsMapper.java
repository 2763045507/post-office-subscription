package com.pos.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pos.entity.MemberPoints;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface MemberPointsMapper extends BaseMapper<MemberPoints> {

    @Update("UPDATE member_points SET points = points + #{amount}, updated_at = NOW() WHERE subscriber_id = #{subscriberId}")
    int addPoints(@Param("subscriberId") Long subscriberId, @Param("amount") Integer amount);

    @Update("UPDATE member_points SET points = points - #{amount}, updated_at = NOW() WHERE subscriber_id = #{subscriberId} AND points >= #{amount}")
    int deductPoints(@Param("subscriberId") Long subscriberId, @Param("amount") Integer amount);

    @Update("UPDATE member_points SET total_spent = total_spent + #{amount}, level = #{level}, updated_at = NOW() WHERE subscriber_id = #{subscriberId}")
    int updateTotalSpent(@Param("subscriberId") Long subscriberId, @Param("amount") java.math.BigDecimal amount, @Param("level") String level);

    @Update("UPDATE member_points SET points = points + #{amount}, updated_at = NOW() WHERE user_id = #{userId}")
    int addPointsByUserId(@Param("userId") Long userId, @Param("amount") Integer amount);

    @Update("UPDATE member_points SET points = points - #{amount}, updated_at = NOW() WHERE user_id = #{userId} AND points >= #{amount}")
    int deductPointsByUserId(@Param("userId") Long userId, @Param("amount") Integer amount);

    @Update("UPDATE member_points SET total_spent = total_spent + #{amount}, level = #{level}, updated_at = NOW() WHERE user_id = #{userId}")
    int updateTotalSpentByUserId(@Param("userId") Long userId, @Param("amount") java.math.BigDecimal amount, @Param("level") String level);
}