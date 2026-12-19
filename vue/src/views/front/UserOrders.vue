<template>
  <div class="front-container">
    <div style="margin-bottom: 20px; margin-top: 5px;">
      <el-input clearable @clear="load" v-model="data.orderNo" style="width: 400px; height: 40px; margin-right: 10px" placeholder="请输入订单编号查询"></el-input>
      <el-button type="primary" style="height: 38px;" @click="load">查询</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <el-table :data="data.tableData" stripe :cell-style="{'backgroundColor': '#f3f6ff'}" default-expand-all>
        <el-table-column type="expand">
          <template #default="props">
            <div style="padding: 10px;">
              <el-table :data="props.row.orderDetailList" border>
                <el-table-column prop="goodsImg" label="商品图片" width="100px">
                  <template #default="scope">
                    <el-image :src="scope.row.goodsImg" alt="" style="width: 50px; height: 50px; display: block;"></el-image>
                  </template>
                </el-table-column>
                <el-table-column prop="goodsName" label="商品名称" show-overflow-tooltip></el-table-column>
                <el-table-column prop="goodsPrice" label="商品单价" width="100px"></el-table-column>
                <el-table-column prop="num" label="商品数量" width="100px">
                  <template #default="scope">
                    x {{ scope.row.num }}
                  </template>
                </el-table-column>
                <el-table-column label="小计" width="150px">
                  <template #default="scope">
                    <b style="color:red;">{{ (scope.row.goodsPrice * scope.row.num).toFixed(2) }} 元</b>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="orderNo" label="订单编号" width="240px">
          <template #default="scope">
            <b style="color: #333">{{ scope.row.orderNo}}</b>
          </template>
        </el-table-column>
        <el-table-column prop="total" label="总价格">
          <template #default="scope">
            <b style="color: red">{{ scope.row.total}}元</b>
          </template>
        </el-table-column>
        <el-table-column prop="deliverType" label="配送类型"></el-table-column>
        <el-table-column prop="status" label="订单状态">
          <template #default="scope">
            <el-tag type="danger" v-if="scope.row.status === '已取消'">已取消</el-tag>
            <el-tag type="warning" v-if="scope.row.status === '待接单'">待接单</el-tag>
            <el-tag type="primary" v-if="scope.row.status === '已出货'">已出货</el-tag>
            <el-tag type="primary" v-if="scope.row.status === '已配送'">已配送</el-tag>
            <el-tag type="success" v-if="scope.row.status === '已完成'">已完成</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="time" label="下单时间"></el-table-column>
        <el-table-column label="订单操作" align="center" width="120px">
          <template #default="scope">
            <el-button type="primary" @click="handleReceive(scope.row.id)" v-if="scope.row.status === '待收货'">确认收货</el-button>
            <el-button type="danger" @click="handleCancel(scope.row.id)" v-if="scope.row.status === '待接单'">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="data.total > 0" style="margin-top: 20px;">
        <el-pagination style="background-color: white; width: fit-content; padding: 5px 10px;" v-model:current-page="data.pageNum"
        v-model:page-size="data.pageSize" @current-change="load" layout="total, prev, pager, next" :page-size="data.pageSize" :total="data.total" />
      </div>
    </div>


    <el-dialog title="商品分类名称" width="30%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" style="padding-right: 30px; padding-top: 20px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="data.form.name" autocomplete="off" />
        </el-form-item>
      </el-form>
      <template #footer>
      <span class="dialog-footer">
        <el-button @click="data.formVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">保 存</el-button>
      </span>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import request from "@/utils/request";
import {ElMessageBox, ElMessage} from "element-plus";
import { reactive, ref } from "vue";

const formRef = ref()
const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  pageNum: 1,
  pageSize: 3,
  total: 0,
  formVisible: false,
  form: {},
  tableData: [],
  name: null,
  rules: {
    name: [
      {required: true, message: '请输入名称', trigger: 'blur' },
    ]
  },
})

// 分页查询
const load = () => {
  request.get('/orders/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      orderNo: data.orderNo,
      userId: data.user.id,
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}
load()

// 新增
const handleAdd = () => {
  data.form = {}
  data.formVisible = true
}

// 编辑
const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}

// 新增保存
const add = () => {
  request.post('/orders/add', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 编辑保存
const update = () => {
  request.put('/orders/update', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 弹窗保存
const save = () => {
  formRef.value.validate(valid => {
    if(valid) {
      data.form.id ? update() : add()
    }
  })
}

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/orders/delete/' + id).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('操作成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {})
}

// 重置
const reset = () => {
  data.orderNo = null
  load()
}

</script>

<style scoped>
  .el-tag{
    font-weight: bold;
  }
  .el-tag--warning{
    color: orange;
    background-color: #fff2de;
  }
</style>