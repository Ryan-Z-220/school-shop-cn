<template>
  <div class="front-container">
    <div style="display: flex; grid-gap: 20px; margin-bottom: 10px;">
      <div style="flex: 1; display: flex; align-items: center; grid-gap: 10px;">
        <div :class="{'active': null === data.categoryId}" @click="loadByCategory(null)" style="font-size:16px; cursor: pointer; padding-bottom: 5px;">全部</div>
        <div :class="{'active': item.id === data.categoryId}" @click="loadByCategory(item.id)"
            style="font-size:15px; cursor: pointer; padding-bottom: 5px;"
            v-for="item in data.categoryList" :key="item.id">{{ item.name }}</div>
      </div>
      <div>
        <el-input clearable @clear="load" style="width: 300px; height: 40px;" v-model="data.name" placeholder="请输入商品名称查询"/>
        <el-button @click="load" type="primary" style="height: 40px; margin-left: 10px;">搜索</el-button>
      </div>
    </div>

    <el-row :gutter="20">
      <el-col :span="6" v-for="item in data.tableData" :key="item.id">
        <div @click="router.push('/front/goodsDetail?id=' + item.id)" class="card goods-item" style="width: 100%; padding:0; border-radius: 10px; margin-bottom: 10px;">
          <img :src="item.img" alt="" style="width: 100%; height: 230px; border-radius: 10px 10px 0 0;">
          <div style="padding: 10px;">
            <div class="line1" style="font-size:18px; margin-bottom: 5px;">{{ item.name }}</div>
            <div>
              <span style="color: red; font-size: 12px;">￥</span><b style="color: red; font-size: 20px;">{{ item.price }}</b>
              <span style="color: #666; font-size: 12px;">  销量: {{ item.saleCount }}</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
    <div v-if="data.total > 0">
      <el-pagination style="background-color: white; width: fit-content; padding: 5px 10px;" v-model:current-page="data.pageNum"
      v-model:page-size="data.pageSize" @current-change="load" layout="total, prev, pager, next" :page-size="data.pageSize" :total="data.total" />
    </div>
    <div v-if="data.total == 0" style="padding: 50px; text-align: center; color: #666; font-size: 16px; font-weight: bold;"> 暂无数据... </div>
  </div>
</template>

<script setup>
  import request from "@/utils/request";
  import { reactive } from "vue";
  import router from "@/router";
  import {ElMessage} from "element-plus";

  const data = reactive({
    name: router.currentRoute.value.query.name,
    pageNum: 1,
    pageSize: 8,
    total: 0,
    tableData: [],
    categoryId: null,

  })

  const load = () =>{
    request.get('/goods/selectPage', {
      params: {
        pageNum: data.pageNum,
        pageSize: data.pageSize,
        name: data.name,
        categoryId: data.categoryId,
        status: '上架'
      }
    }).then(res => {
      data.tableData = res.data?.list
      data.total = res.data?.total
    })
  }
  load()

  const loadCategory = () =>{
    request.get('/category/selectAll').then(res => {
      data.categoryList = res.data
    })
  }
  loadCategory()

  const loadByCategory = (categoryId) =>{
    data.categoryId = categoryId
    load()
  }

  const clearPathParam = () => {
    let url = location.href
    url = url.replace(/(\?|#)[^'"]*/, '');           //去除参数
    window.history.pushState({},0, url);
  }
  clearPathParam()
</script>

<style>
  .active{
    color: #0c9c7a;
    font-weight: bold;
    border-bottom: 2px solid #0c9c7a;
  }
  .goods-item{
    transition: all 0.5s;
  }
  .goods-item:hover{
    transform: scale(1.05);
    cursor: pointer;
  }
</style>