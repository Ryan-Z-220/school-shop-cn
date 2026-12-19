<template>
  <div>
    <div style="height: 60px; background-color: #2e3143; display: flex; align-items: center;">
      <div style="width: 20%;">
        <div style="padding-left: 20px; display: flex; align-items: center">
          <img src="@/assets/imgs/logo.png" alt="" style="width: 40px">
          <div style="font-weight: bold; font-size: 24px; margin-left: 5px; color: #fff">校园小卖部</div>
        </div>
      </div>
      <div style="width: 60%; height: 60px; display: flex; align-items: center;">
        <div style="flex: 1;">
          <el-menu router :default-active="router.currentRoute.value.path" style="background-color: #2e3143;" ellipsis mode="horizontal">
            <el-menu-item index="/front/home">首页</el-menu-item>
            <el-menu-item index="/front/goods">精选商品</el-menu-item>
            <el-menu-item index="/front/cart">购物车</el-menu-item>
            <el-menu-item index="/front/userOrders">商品订单</el-menu-item>
          </el-menu>
        </div>
        <div style="width: fit-content;" v-if="router.currentRoute.value.path !== '/front/goods'">
          <el-input @keyup.enter="search" v-model="data.goodsName" prefix-icon="Search" style="width: 300px; height: 40px;" placeholder="请输入商品名称查询"></el-input>
        </div>
      </div>
      <div style="width: 20%; text-align: right; padding-right: 20px;">
        <el-dropdown>
          <div style="display: flex; align-items: center;">
            <img style="width: 40px; height: 40px; border-radius: 50%" :src="data.user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" alt="">
            <span style="color: #fff; margin-left: 5px">{{ data.user.name || '代码小白' }}</span>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click.native = "person">个人页面</el-dropdown-item>
              <el-dropdown-item @click.native = "userCollect">个人收藏</el-dropdown-item>
              <el-dropdown-item @click.native = "userRecharge">个人充值</el-dropdown-item>
              <el-dropdown-item @click.native = "password">修改密码</el-dropdown-item>
              <el-dropdown-item @click.native = "logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <div style = "background-color: #f0f0f0">
      <router-view @updateUser="updateUser" />
    </div>
    <Footer />
  </div>
</template>

<script setup>
  import { reactive } from "vue";
  import router from "@/router";
  import {ElMessage} from "element-plus";
  import Footer from "@/components/Footer.vue";

  const data = reactive({
    user: JSON.parse(localStorage.getItem('system-user') || '{}'),
    goodsName: null,
  })

  if (!data.user?.id) {
    ElMessage.error('请登录！')
    router.push('/login')
  }

  const logout = () => {
    localStorage.removeItem('system-user')
    router.push('/login')
    ElMessage.success('退出成功')
  }

  const person = () => {
    router.push('/front/person')
  }

  const updateUser = () => {
    data.user = JSON.parse(localStorage.getItem('system-user') || '{}')
  }

  const password = () => {
    router.push('/front/password')
  }

  const userCollect = () => {
    router.push('/front/userCollect')
  }

  const userRecharge = () => {
    router.push('/front/userRecharge')
  }

  const search = () => {
    if(data.goodsName){
      router.push('/front/goods?name=' + data.goodsName),
      data.goodsName = null
    }
  }

</script>

<style>
  .el-tooltip__trigger{
    cursor: pointer;
    outline: none;
  }

  .el-menu--horizontal{
    border: none !important;
  }
  .el-menu--horizontal .el-menu-item{
    color: white;
    border: none;
  }
  .el-menu--horizontal .el-menu-item.is-active {
    border: none;
    color: white !important;
    background-color: #0c9c7a !important;
  }
  .el-menu--horizontal .el-menu-item:not(.is-active):hover {
    color: white;
    background-color: #8db6ab !important;
  }
</style>