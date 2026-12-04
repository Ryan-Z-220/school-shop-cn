<template>
  <div>
    <div class = "front-container">
      <!-- 第一行开始-->
      <div style="display: flex; grid-gap: 20px; margin-bottom: 20px;">
        <div style="flex: 1">
          <el-carousel height="450px">
            <el-carousel-item  v-for="item in data.carouselList" :key="item.id">
              <img @click="router.push('/front/goodsDetail?id=' + item.goodsId)" :src="item.img" alt="" style="width: 100%; height: 450px;">
            </el-carousel-item>
          </el-carousel>
        </div>
        <div class = "card" style="width: 250px; height: 450px;">
          <div style="display: flex; align-items: center; padding-bottom: 5px; border-bottom: 2px solid red;">
            <img src="@/assets/imgs/love.png" alt="" style="width: 25px">
            <div style="font-size: 20px; color: red; font-weight: bold; margin-left: 2px;">为您推荐</div>
          </div>
          <div style="padding: 20px 0;">
            <div @click="router.push('/front/goodsDetail?id=' + item.id)" class="item top-item" style="display: flex; grid-gap: 10px; margin-bottom: 10px; border-radius: 5px;" v-for="item in data.recommendGoods" :key="item.id">
              <img :src="item.img" alt="" style="width: 80px; height: 80px; border-radius: 5px">
              <div>
                <div class="line2" style="font-size:16px; margin-bottom: 5px;"> {{ item.name }} </div>
                <div style="color: red;"><span>￥</span><b> {{ item.price }} </b> </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      <!-- 第一行结束-->

      <!-- 第二行开始-->
      <div class="card" style="padding:20px;">
        <div style="display: flex; align-items: flex-end; padding-bottom: 5px; border-bottom: 2px solid red; margin-bottom: 10px;">
          <div style="flex: 1; display: flex; align-items: center;">
            <img src="@/assets/imgs/hot.png" alt="" style="width: 25px">
            <div style="font-size: 20px; color: red; font-weight: bold; margin-left: 2px;">热销商品</div>
          </div>
          <div @click="router.push('/front/goods')" class="item" style="cursor: pointer; font-size: 13px;">查询更多</div>
        </div>
        <div style="margin-bottom: 30px;">
          <el-row :gutter="20">
            <el-col :span="6" v-for="item in data.hotGoods" :key="item.id">
              <div @click="router.push('/front/goodsDetail?id=' + item.id)" class="item" style="width: 100%; border-radius: 10px;">
                <img :src="item.img" alt="" style="width: 100%; height: 230px; border-radius: 10px 10px 0 0;">
                <div style="padding: 10px;">
                  <div class="line1" style="font-size:16px;">{{ item.name }}</div>
                  <div>
                    <span style="color: red; font-size: 12px;">￥</span><b style="color: red; font-size: 20px;">{{ item.price }}</b>
                    <span style="color: #666; font-size: 12px;">  销量: {{ item.saleCount }}</span>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>

      <!-- 第二行结束-->

      <!-- 第三行开始-->

        <div style="display: flex; align-items: flex-end; padding-bottom: 5px; border-bottom: 2px solid red; margin-bottom: 10px;">
          <div style="flex: 1; display: flex; align-items: center;">
            <img src="@/assets/imgs/new.png" alt="" style="width: 25px">
            <div style="font-size: 20px; color: red; font-weight: bold; margin-left: 2px;">最新上架</div>
          </div>
          <div @click="router.push('/front/goods')" class="item" style="cursor: pointer; font-size: 13px;">查询更多</div>
        </div>
        <div>
          <el-row :gutter="20">
            <el-col :span="6" v-for="item in data.newGoods" :key="item.id">
              <div @click="router.push('/front/goodsDetail?id=' + item.id)" class="item" style="width: 100%; border-radius: 10px;">
                <img :src="item.img" alt="" style="width: 100%; height: 230px; border-radius: 10px 10px 0 0;">
                <div style="padding: 10px;">
                  <div class="line1" style="font-size:16px;">{{ item.name }}</div>
                  <div>
                    <span style="color: red; font-size: 12px;">￥</span><b style="color: red; font-size: 20px;">{{ item.price }}</b>
                    <span style="color: #666; font-size: 12px;">  销量: {{ item.saleCount }}</span>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </div>
      <!-- 第三行结束-->
    </div>
    <Footer />
  </div>
</template>

<script setup>
  import { reactive } from "vue";
  import request from "@/utils/request";
  import router from "@/router";
  import {ElMessage} from "element-plus";
  import Footer from "@/components/Footer.vue";

  const data = reactive({
    carouselList: [],
    hotGoods: [],
    newGoods: [],
    recommendGoods: [],
  })

  request.get('/carousel/selectAll').then(res => {
    data.carouselList = res.data
  })

  request.get('/goods/selectAll', {
    params:{
      status: '上架'
    }
  }).then(res => {
    data.hotGoods = res.data.sort((v1, v2) => v2.saleCount - v1.saleCount).splice(0, 4)
  })

  request.get('/goods/selectAll', {
    params:{
      status: '上架'
    }
  }).then(res => {
    data.newGoods = res.data.splice(0, 4)
  })

  request.get('/goods/selectAll', {
    params:{
      status: '上架'
    }
  }).then(res => {
    data.recommendGoods = res.data.filter(v => v.recommend === '是').splice(0, 4)
  })

</script>

<style>
  .item {
    border: 1px solid transparent;
  }
  .item:hover {
    border: 1px solid red;
    cursor: pointer;
  }
  .top-item:hover {
    color: red;
  }
</style>