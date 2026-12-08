<template>
  <div class="front-container" style="width: 50%;">
    <div class="card" style="padding: 20px; display: flex; grid-gap: 20px;">
      <img :src="data.goods.img" alt="" style="width: 300px; height: 300px;">
      <div style="flex: 1;">
        <div style="display: flex; align-items: center">
          <div style="flex: 1; font-size: 20px; font-weight: bold;">{{ data.goods.name }}</div>
          <div style="width: fit-content; cursor: pointer; color: #666">
            <el-icon style="position: relative; top: 2px;" size="18"><Star /></el-icon> 收藏
          </div>
        </div>
        <div style="font-size: 20px; font-weight: bold;">{{ data.goods.price }}</div>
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
    id: router.currentRoute.value.query.id,
    goods: {},
  })

  const load = () =>{
    request.get('/goods/selectById/' + data.id).then(res => {
      data.goods = res.data
    })
  }
  load()
</script>