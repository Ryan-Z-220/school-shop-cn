<template>
  <div class = "person-container">
    <div class = "card">
      <div style="font-size: 30px; margin-bottom: 20px; text-align: center">个人页面</div>
      <el-form ref="formRef" :model="data.user" :rules="data.rules" label-width="20%" style="padding-right: 30px">
        <el-form-item prop="avatar" label="头像">
          <el-upload
            class="avatar-uploader"
            :action="baseUrl + '/files/upload'"
            :show-file-list="false"
            :on-success="handleFileUpload"
          >
            <img v-if="data.user.avatar" :src="data.user.avatar" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item prop="username" label="账户名称">
          <el-input :disabled="data.user.id !== undefined" v-model="data.user.username" autocomplete="off" />
        </el-form-item>
        <el-form-item prop="name" label="用户名称">
          <el-input v-model="data.user.name" autocomplete="off" />
        </el-form-item>
        <el-form-item prop="account" label="用户余额">
          <div style = "color: red; font-weight: bold">￥ {{data.user.account}}</div>
        </el-form-item>
      </el-form>
      <div style="text-align: center">
        <el-button @click="update" type = "primary" size="large">save</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
  import { reactive, ref } from "vue";
  import request from "@/utils/request";
  import {ElMessage} from "element-plus";

  const emit = defineEmits(['updateUser'])

  const baseUrl = import.meta.env.VITE_BASE_URL
  const formRef = ref()
  const data = reactive({
    user: JSON.parse(localStorage.getItem('system-user') || '{}'),
    rules: {
      username: [
        {required: true, message: 'Please enter your account name', trigger: 'blur' },
      ]
    },
  })

  const loadUser = () => {
    request.get('/user/selectById/' + data.user.id).then(res => {
      data.user = res.data
      localStorage.setItem('system-user', JSON.stringify(res.data))
      emit('updateUser')
    })
  }
  loadUser()

  const handleFileUpload = (res) => {
    data.user.avatar = res.data
  }

  const update = () =>{
    request.put('/user/update', data.user).then(res =>{
      if (res.code === '200') {
        ElMessage.success('更新成功')
        loadUser()
      }else{
        ElMessage.error(res.msg)
      }
    })
  }
</script>

<style scoped>
  .avatar-uploader .avatar {
    width: 178px;
    height: 178px;
    display: block;
  }
</style>

<style>
  .avatar-uploader .el-upload {
    border: 1px dashed var(--el-border-color);
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: var(--el-transition-duration-fast);
  }

  .avatar-uploader .el-upload:hover {
    border-color: var(--el-color-primary);
  }

  .el-icon.avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 190px;
    height: 190px;
    text-align: center;
  }
</style>