<template>
  <div class="front-container">
    <div style="font-size: 20px; font-weight: bold; margin-bottom: 20px">我收藏的商品（{{ data.total }}）</div>
    <el-row :gutter="20">
      <el-col :span="6" v-for="item in data.tableData" :key="item.id">
        <div @click="router.push('/front/goodsDetail?id=' + item.goodsId)" class="card" style="width: 100%; padding:0; border-radius: 10px; margin-bottom: 10px;">
          <img :src="item.goodsImg" alt="" style="width: 100%; height: 230px; border-radius: 10px 10px 0 0;">
          <div style="padding: 10px;">
            <div class="line1" style="font-size:18px; margin-bottom: 10px;">{{ item.goodsName }}</div>
            <div style="display: flex; align-items: center;">
              <div style="flex: 1">
                <span style="color: red; font-size: 12px;">￥</span><b style="color: red; font-size: 20px;">{{ item.goodsPrice }}</b>
              </div>
              <el-button @click.stop="cancel(item.id)" type="danger" style="">取消收藏</el-button>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
    <div v-if="data.total > 0">
      <el-pagination style="background-color: white; width: fit-content; padding: 5px 10px;" v-model:current-page="data.pageNum"
      v-model:page-size="data.pageSize" @current-change="load" layout="total, prev, pager, next" :page-size="data.pageSize" :total="data.total" />
    </div>
  </div>
</template>

<script setup>
  import router from "@/router";
  import request from "@/utils/request";
  import {ElMessageBox, ElMessage} from "element-plus";
  import { reactive, ref } from "vue";

  const data = reactive({
    user: JSON.parse(localStorage.getItem('system-user') || '{}'),
    pageNum: 1,
    pageSize: 10,
    total: 0,
    formVisible: false,
    form: {},
    tableData: [],
    goodsName: null,
  })

  const load = () => {
    request.get('/collect/selectPage', {
      params: {
        pageNum: data.pageNum,
        pageSize: data.pageSize,
        userId: data.user.id,
      }
    }).then(res => {
      data.tableData = res.data?.list
      data.total = res.data?.total
    })
  }
  load()

  const cancel = (collectId) => {
    request.delete('/collect/delete/' + collectId).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('操作成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }
</script>