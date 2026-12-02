<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input style="width: 300px" v-model="data.name" placeholder="Please enter the info you want to search" :prefix-icon="Search" />
      <el-button @click="search" type = "primary" style="margin-left: 10px">search</el-button>
      <el-button @click="reset" type = "info" style="margin-left: 10px">reset</el-button>
    </div>

    <div class="card">
      <div style="margin-bottom: 10px">
        <el-button @click="handleAdd()" type = "primary">add</el-button>
      </div>

      <div>
        <el-table :data="data.tableData" stripe style="width: 100%">
          <el-table-column prop="id" label="Id" />
          <el-table-column prop="username" label="Account" />
          <el-table-column prop="name" label="User name" />
          <el-table-column prop="avatar" label="Avatar">
            <template #default="scope">
              <el-image v-if = "scope.row.avatar" style="width: 45px; height: 45px; display: block; border-radius: 50%;"
              :src = "scope.row.avatar" :preview-src-list = "[scope.row.avatar]" :preview-teleported = true></el-image>
            </template>
          </el-table-column>
          <el-table-column prop="role" label="Role" />
          <el-table-column prop="account" label="Balance" />
          <el-table-column label="Control" width="180" fixed="right">
            <template #default="scope">
              <el-button @click="handleEdit(scope.row)" type = "primary">Edit</el-button>
              <el-button @click="del(scope.row.id)" type = "danger" style="margin-left: 10px">delete</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <div class="card">
      <el-pagination v-model:current-page="data.pageNum", v-model:page-size="data.pageSize"
      @current-change="search" background layout="total, prev, pager, next" :page-size="data.pageSize" :total="data.total" />
    </div>

    <el-dialog v-model="data.formVisible" title="Add user" width="30%" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" style="margin-left: 20px; margin-right: 20px; padding-top: 20px" label-width="auto">
        <el-form-item prop="username" label="Account name">
          <el-input :disabled="data.form.id !== undefined" v-model="data.form.username" autocomplete="off" />
        </el-form-item>
        <el-form-item prop="name" label="User name">
          <el-input v-model="data.form.name" autocomplete="off" />
        </el-form-item>
        <el-form-item prop="avatar" label="User avatar">
          <el-upload
            :action="baseUrl + '/files/upload'"
            list-type="picture"
            :on-success="handleFileUpload"
          >
            <el-button type="primary">Click to upload</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="data.formVisible = false">Cancel</el-button>
          <el-button type="primary" @click="save()">
            Confirm
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
  import { reactive, ref } from "vue";
  import {Search} from "@element-plus/icons-vue";
  import request from "@/utils/request";
  import { ElMessage, ElMessageBox } from "element-plus";

  const baseUrl = import.meta.env.VITE_BASE_URL
  const formRef = ref()
  const data = reactive({
    name: null,
    tableData: [],
    pageSize: 10,
    total: 0,
    pageNum: 1,
    formVisible: false,
    form: {},
    rules: {
      username: [
        {required: true, message: 'Please enter your account name', trigger: 'blur' },
      ]
    },
  })

  const search = () => {
    request.get('/user/selectPage',{
      params: {
        pageNum: data.pageNum,
        pageSize: data.pageSize,
        name: data.name,
      }
    }).then(res =>{
      if (res.code === '200') {
        data.tableData = res.data?.list
        data.total = res.data?.total
      }else{
        ElMessage.error(res.msg)
      }
    })
  }
search()

  const reset = () => {
    data.name = null
  }

  const del = (id) => {
    ElMessageBox.confirm('Sure to delete user with id: ' + id + '?', 'Please confirm', {type: 'warning'}).then(res =>{
      request.delete('/user/delete/' + id).then(res =>{
        if (res.code === '200') {
          ElMessage.success('delete successfully')
          search()
        }else{
          ElMessage.error(res.msg)
        }
      })
    }).catch(err => {})
  }

  const handleAdd = () =>{
    data.form = {}
    data.formVisible = true
  }

  const handleEdit = (row) =>{
    data.form = JSON.parse(JSON.stringify(row))
    data.formVisible = true
  }

  const update = () =>{
    request.put('/user/update', data.form).then(res =>{
      if (res.code === '200') {
        ElMessage.success('user updated successfully')
        data.formVisible = false
        search()
      }else{
        ElMessage.error(res.msg)
      }
    })
  }

  const add = () =>{
    request.post('/user/add', data.form).then(res =>{
      if (res.code === '200') {
        ElMessage.success('user added successfully')
        data.formVisible = false
        search()
      }else{
        ElMessage.error(res.msg)
      }
    })
  }

  const save = () =>{
    formRef.value.validate((valid) =>{
      if (valid){
        data.form.id ? update() : add()
//         if(data.form.id){
//           update()
//         }else{
//           add()
//         }
      }
    })
  }

  const handleFileUpload = (res) => {
    data.form.avatar = res.data
  }
</script>
