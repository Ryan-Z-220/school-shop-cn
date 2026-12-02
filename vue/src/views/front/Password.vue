<template>
  <div class = "front-container" style = "width: 30%; min-width: 300px;">
    <div style="font-size: 30px; margin-bottom: 20px; text-align: center">修改密码</div>
    <div class = "card">
      <el-form ref="formRef" :model="data.user" :rules="data.rules" style="margin-left: 20px; margin-right: 20px; padding-top: 20px" label-width="auto">
        <el-form-item prop="password" label="原密码">
          <el-input v-model="data.user.password" autocomplete="off" show-password/>
        </el-form-item>
        <el-form-item prop="newPassword" label="新密码">
          <el-input v-model="data.user.newPassword" autocomplete="off" show-password/>
        </el-form-item>
        <el-form-item prop="confirmPassword" label="确认新密码">
          <el-input v-model="data.user.confirmPassword" autocomplete="off" show-password/>
        </el-form-item>
      </el-form>
      <div style="text-align: center">
        <el-button @click="updatePassword" type = "primary" size="large">save</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
  import { reactive, ref } from "vue";
  import request from "@/utils/request";
  import {ElMessage} from "element-plus";
  import router from "@/router";

  const formRef = ref()
  const data = reactive({
    user: JSON.parse(localStorage.getItem('system-user') || '{}'),
    rules: {
      password: [
        {required: true, message: '请输入原密码', trigger: 'blur' },
      ],
      newPassword: [
        {required: true, message: '请输入新密码', trigger: 'blur' },
      ],
      confirmPassword: [
        {required: true, message: '请确认新密码', trigger: 'blur' },
      ]
    },
  })

  const updatePassword = () =>{
    if (data.user.newPassword !== data.user.confirmPassword){
      ElMessage.warning('两次输入的新密码不一致， 请确认')
      return
    }
    request.put('/updatePassword', data.user).then(res =>{
      if (res.code === '200') {
        ElMessage.success('密码修改成功，请重新登录')
        logout()
      }else{
        ElMessage.error(res.msg)
      }
    })
  }

  const logout = () => {
    localStorage.removeItem('system-user')
    router.push('/login')
  }
 </script>