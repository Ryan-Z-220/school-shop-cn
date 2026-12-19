package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import com.example.entity.*;
import com.example.exception.CustomException;
import com.example.mapper.*;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 管理员业务处理
 **/
@Service
public class OrdersService {

    @Resource
    private OrdersMapper ordersMapper;
    @Resource
    private GoodsMapper goodsMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private OrderDetailMapper orderDetailMapper;
    @Resource
    private CartMapper cartMapper;

    /**
     * 购物车批量和商品单个下单通用接口
     */
    @Transactional
    public void add(Orders orders) {
        orders.setStatus("待接单");
        orders.setTime(DateUtil.now());
        String orderNo = DateUtil.format(new Date(), "yyyyMMdd") + System.currentTimeMillis() + RandomUtil.randomNumbers(4);
        orders.setOrderNo(orderNo);
        ordersMapper.insert(orders);

        Integer ordersId = orders.getId();
        List<Cart> cartList = orders.getCartList();
        BigDecimal totalPrice = new BigDecimal(0);
        User user = userMapper.selectById(orders.getUserId());

        for (Cart cart : cartList) {
            Integer goodsId = cart.getGoodsId();
            Goods goods = goodsMapper.selectById(goodsId);
            if (goods.getStore() < cart.getNum()){  /* 库存不足 */
                throw new CustomException(goods.getName()+"库存数量不足");
            }
            goods.setStore(goods.getStore() - cart.getNum());
            goodsMapper.updateById(goods);  /* 更新商品库存 */

            /* 商品快照生成 */
            OrderDetail orderDetail = new OrderDetail();
            orderDetail.setOrderId(ordersId);
            orderDetail.setGoodsId(goods.getId());
            orderDetail.setGoodsName(goods.getName());
            orderDetail.setNum(cart.getNum());
            orderDetail.setGoodsPrice(goods.getPrice());
            orderDetail.setGoodsImg(goods.getImg());
            orderDetailMapper.insert(orderDetail);

            totalPrice = totalPrice.add(goods.getPrice().multiply(BigDecimal.valueOf(cart.getNum())));

            /* 删除已完成的购物车订单，如果是通过购物车购买 */
            if (cart.getId() != null) {
                cartMapper.deleteById(cart.getId());
            }
        }
        if (user.getAccount().compareTo(totalPrice) < 0) {  /* 用户余额不足以支付 */
            throw new CustomException("抱歉，您的用户余额不足，请充值。");
        }
        user.setAccount(user.getAccount().subtract(totalPrice));
        userMapper.updateById(user);  /* 更新余额 */
        orders.setTotal(totalPrice);
        ordersMapper.updateById(orders);  /* 补加订单总金额 */
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        ordersMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(Orders orders) {
        ordersMapper.updateById(orders);
    }

    /**
     * 根据ID查询
     */
    public Orders selectById(Integer id) {
        return ordersMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Orders> selectAll(Orders orders) {
        return ordersMapper.selectAll(orders);
    }

    /**
     * 分页查询
     */
    public PageInfo<Orders> selectPage(Orders orders, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Orders> list = ordersMapper.selectAll(orders);
        for (Orders o : list) {
            OrderDetail orderDetail = new OrderDetail();
            orderDetail.setOrderId(o.getId());
            List<OrderDetail> orderDetails = orderDetailMapper.selectAll(orderDetail);
            o.setOrderDetailList(orderDetails);
        }
        return PageInfo.of(list);
    }


}