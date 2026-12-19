<template>
  <div class="front-container" style="width: 60%;">
    <div class="card" style="padding: 20px; display: flex; grid-gap: 20px; margin-bottom: 10px;">
      <img :src="data.goods.img" alt="" style="width: 300px; height: 300px;">
      <div style="flex: 1;">

        <div style="display: flex; align-items: center; margin-bottom: 10px;">
          <div style="flex: 1; font-size: 20px; font-weight: bold;">
            <el-tag v-if="data.goods.recommend === '是'" type="danger">推荐</el-tag> {{ data.goods.name }}</div>
          <div style="width: 80px; cursor: pointer; color: orange" @click="removeCollect" v-if="data.userCollect?.id">
            <el-icon style="position: relative; top: 2px;" size="18"><StarFilled /></el-icon> 已收藏
          </div>
          <div style="width: 80px; cursor: pointer; color: #666" @click="addCollect" v-if="!(data.userCollect?.id)">
            <el-icon style="position: relative; top: 2px;" size="18"><Star /></el-icon> 收藏
          </div>
        </div>

        <div style="margin-bottom: 20px">
          <span style="color: red; font-size: 18px;">￥</span><b style="color: red; font-size: 30px;">{{ data.goods.price }}</b>
          <span style="margin-left: 10px; color: #666; font-size: 20px;">累计销量 {{ data.goods.saleCount }}</span>
          <span style="margin-left: 10px; color: #666; font-size: 20px;">库存数量 {{ data.goods.store }}</span>
        </div>

        <div style="padding: 10px; border-radius: 5px; background-color: #e8e4e4; margin-bottom: 10px;">{{ data.goods.description }}</div>
        <div>
          <el-input-number style="width: 150px; height: 40px;" :min="1" v-model="data.num"></el-input-number>
          <el-button @click="addCart" style="height: 40px; margin-left: 10px;" type="danger">加入购物车</el-button>
          <el-button @click="addOrder" style="height: 40px; margin-left: 10px;" type="danger">立即购买</el-button>
        </div>
        <div style="font-size: 10px; margin-top: 10px;">某某某声明...</div>
      </div>
    </div>

    <div class="card" style="padding: 20px; margin-bottom: 50px;">
      <div style="font-size: 20px; padding-bottom: 10px; border-bottom: 1px solid #ddd">
        <span @click="changeTab('商品详情')" :class="{'current-active': data.current === '商品详情'}" style="cursor: pointer;">商品详情</span>
        <span @click="changeTab('商品评论')" :class="{'current-active': data.current === '商品评论'}" style="margin-left: 20px; cursor: pointer;">商品评论</span>
      </div>
      <div v-if="data.current === '商品详情'" style="padding: 10px;" v-html="data.goods.content"></div>
      <div v-if="data.current === '商品评论'" style="min-height: 700px">
        <div v-if="data.commentList.length === 0" style="padding: 50px; text-align: center; color: #666">暂无评论...</div>
        <div v-if="data.commentList.length > 0" style="padding: 20px; text-align: center">
          <!-- 显示评论列表-->
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
  import request from "@/utils/request";
  import { reactive } from "vue";
  import router from "@/router";
  import {ElMessage} from "element-plus";

  const data = reactive({
    user: JSON.parse(localStorage.getItem('system-user') || '{}'),
    id: router.currentRoute.value.query.id,
    goods: {},
    num: 1,
    current: "商品详情",
    commentList: [],
    userCollect: {},
  })

  const load = () =>{
    request.get('/goods/selectById/' + data.id).then(res => {
      data.goods = res.data
    })
  }
  load()

  const loadCollect = () => {
    request.get('/collect/selectAll', {
      params:{
        goodsId: data.id,
        userId: data.user.id
      }
    }).then(res => {
      if (res.data?.length > 0) {
        data.userCollect = res.data[0]
      } else {
        data.userCollect = {}
      }
    })
  }
  loadCollect()

  const changeTab = (tabName) => {
    data.current = tabName
  }

  const addCollect = () => {
    request.post('/collect/add', {
      goodsId: data.id,
      userId: data.user.id
    }).then(res => {
      if (res.code === '200') {
        loadCollect(),
        ElMessage.success('收藏成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }

  const removeCollect = () => {
    request.delete('/collect/delete/' + data.userCollect.id).then(res => {
      if (res.code === '200') {
        loadCollect(),
        ElMessage.success('取消收藏成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }

  const addCart = () =>{
    request.post('/cart/add', {
      goodsId: data.id,
      userId: data.user.id,
      num: data.num,
    }).then(res => {
      if (res.code === '200') {
        loadCollect(),
        ElMessage.success('加入购物车成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }

  const addOrder = () => {
    request.post('/orders/add', {
      userId: data.user.id,
      cartList: [{goodsId: data.id, num: data.num}],
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('下单成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }
</script>

<style>
  .current-active{
    color: red;
    font-weight: bold;
  }
</style>