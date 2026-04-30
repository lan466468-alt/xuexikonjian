package com.example.SecondStore.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.SecondStore.entity.Orders;
import com.example.SecondStore.entity.vo.OrdersInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;

import java.io.Serializable;
import java.util.List;

@Mapper
public interface OrderDao extends BaseMapper<Orders> {
    @Select("select * from orders o join sell s on o.shop_id = s.id " +
            "where o.status = #{status} and o.creat_time >= '2022-01-01 00:00:00' and o.creat_time <= now() " +
            "and (o.end_time is null or (o.end_time >= '2022-01-01 00:00:00' and o.end_time <= now()))")
    List<OrdersInfo> getOrdersByStatus(IPage<OrdersInfo> page, Serializable status);

    @Select("select o.*, c.name as commodity_name, c.photo_one as commodity_photo, c.shop_name as shop_name " +
            "from orders o left join commodity c on o.commodity_id = c.id " +
            "where o.user_id = #{userId} and o.creat_time >= '2022-01-01 00:00:00' and o.creat_time <= now() " +
            "and (o.end_time is null or (o.end_time >= '2022-01-01 00:00:00' and o.end_time <= now())) " +
            "order by o.creat_time desc")
    List<OrdersInfo> getOrdersByUserId(IPage<OrdersInfo> page, Serializable userId);

    @Select({
            "<script>",
            "select o.*, u.name as user_name, c.name as commodity_name, c.photo_one as commodity_photo, c.shop_name as shop_name ",
            "from orders o ",
            "left join user u on o.user_id = u.id ",
            "left join commodity c on o.commodity_id = c.id ",
            "where o.creat_time &gt;= '2022-01-01 00:00:00' and o.creat_time &lt;= now() ",
            "and (o.end_time is null or (o.end_time &gt;= '2022-01-01 00:00:00' and o.end_time &lt;= now())) ",
            "<if test='status != null'>",
            "and o.status = #{status} ",
            "</if>",
            "<if test='keyword != null and keyword != \"\"'>",
            "and (cast(o.id as char) like concat('%', #{keyword}, '%') ",
            "or u.name like concat('%', #{keyword}, '%') ",
            "or c.name like concat('%', #{keyword}, '%') ",
            "or c.shop_name like concat('%', #{keyword}, '%')) ",
            "</if>",
            "order by o.creat_time desc",
            "</script>"
    })
    List<OrdersInfo> getOrdersForAdmin(IPage<OrdersInfo> page, @Param("keyword") String keyword, @Param("status") Integer status);

    @Select({
            "<script>",
            "select o.*, u.name as user_name, c.name as commodity_name, c.photo_one as commodity_photo, c.shop_name as shop_name ",
            "from orders o ",
            "left join user u on o.user_id = u.id ",
            "left join commodity c on o.commodity_id = c.id ",
            "where o.id = #{id} ",
            "limit 1",
            "</script>"
    })
    OrdersInfo getOrderDetail(@Param("id") Integer id);
}
