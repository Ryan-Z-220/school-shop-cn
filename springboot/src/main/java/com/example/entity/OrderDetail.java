package com.example.entity;

import java.math.BigDecimal;

/** 订单商品快照 */
public class OrderDetail {

    /** 主键ID */
    private Integer id;

    /** 订单ID */
    private Integer orderId;

    /** 商品ID */
    private Integer goodsId;

    /** 商品单价 */
    private BigDecimal goodsPrice;

    /** 商品数量 */
    private Integer num;

    /** 商品名称 */
    private String goodsName;

    /** 商品图标 */
    private String goodsImg;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public Integer getGoodsId() {
        return goodsId;
    }

    public void setGoodsId(Integer goodsId) {
        this.goodsId = goodsId;
    }

    public BigDecimal getGoodsPrice() {
        return goodsPrice;
    }

    public void setGoodsPrice(BigDecimal goodsPrice) {
        this.goodsPrice = goodsPrice;
    }

    public Integer getNum() {
        return num;
    }

    public void setNum(Integer num) {
        this.num = num;
    }

    public String getGoodsName() {
        return goodsName;
    }

    public void setGoodsName(String goodsName) {
        this.goodsName = goodsName;
    }

    public String getGoodsImg() {
        return goodsImg;
    }

    public void setGoodsImg(String goodsImg) {
        this.goodsImg = goodsImg;
    }
}
