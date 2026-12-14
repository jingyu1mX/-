<template>
  <div class="merchant-apply container">
    <div class="page-head">
      <h1>🏕 商户入驻申请</h1>
      <p>提交营地经营资料，审核通过后即可在本平台发布营地</p>
    </div>

    <div class="body">
      <!-- 申请表单 -->
      <el-card shadow="never" class="form-card">
        <template #header><span class="card-title">填写入驻资料</span></template>
        <el-form :model="form" :rules="rules" ref="formRef" label-width="96px">
          <el-form-item label="营地名称" prop="campName">
            <el-input v-model="form.campName" placeholder="如：武功山云海露营营地" />
          </el-form-item>
          <el-form-item label="联系人" prop="contactName">
            <el-input v-model="form.contactName" placeholder="负责人姓名" />
          </el-form-item>
          <el-form-item label="联系电话" prop="contactPhone">
            <el-input v-model="form.contactPhone" placeholder="11 位手机号" maxlength="11" />
          </el-form-item>
          <el-form-item label="所在地区" prop="addressPath">
            <el-cascader
              v-model="form.addressPath"
              :options="regionOptions"
              :props="regionProps"
              placeholder="请选择 省 / 市 / 区"
              clearable
              filterable
              style="width: 100%"
              @change="onAddressChange"
            />
          </el-form-item>
          <el-form-item label="详细地址" prop="address">
            <el-input
              v-model="form.address"
              type="textarea"
              :rows="2"
              maxlength="200"
              show-word-limit
              placeholder="乡镇、街道、门牌号等"
            />
          </el-form-item>
          <el-form-item label="营业执照号">
            <el-input v-model="form.licenseNo" placeholder="统一社会信用代码（选填）" />
          </el-form-item>
          <el-form-item label="执照图片">
            <el-input v-model="form.licenseImg" placeholder="图片地址（选填）" />
          </el-form-item>
          <el-form-item label="入驻说明">
            <el-input
              v-model="form.reason"
              type="textarea"
              :rows="3"
              maxlength="200"
              show-word-limit
              placeholder="简单介绍你的营地特色（选填）"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" :loading="submitting" @click="submit">提交申请</el-button>
            <el-button size="large" @click="resetForm">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 我的申请记录 -->
      <el-card shadow="never" class="list-card">
        <template #header><span class="card-title">我的申请记录</span></template>
        <div v-if="applies.length === 0" class="empty">暂无申请记录</div>
        <div v-for="a in applies" :key="a.id" class="apply-item">
          <div class="apply-top">
            <span class="apply-name">{{ a.campName }}</span>
            <el-tag :type="statusType(a.status)" effect="light" round>{{ statusText(a.status) }}</el-tag>
          </div>
          <p class="apply-meta">
            {{ a.contactName }} · {{ a.contactPhone }} · {{ formatRegion(a) }} · {{ formatTime(a.createTime) }}
          </p>
          <p v-if="a.status === 2 && a.rejectReason" class="reject">驳回原因：{{ a.rejectReason }}</p>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { submitApply, myApplies } from '../../api/merchant'
// 全国省市区数据（省→{市: [区县]} 映射）
import pca from 'china-division/dist/pca.json'

const formRef = ref(null)
const applies = ref([])
const submitting = ref(false)

const form = reactive({
  campName: '',
  contactName: '',
  contactPhone: '',
  // cascader 绑定值：[省, 市, 区]
  addressPath: [],
  address: '',
  province: '',
  city: '',
  district: '',
  regionName: '',
  licenseNo: '',
  licenseImg: '',
  reason: ''
})

/** 把 pca.json 的 {省: {市: [区县]}} 转为 el-cascader 需要的 [{value, label, children}] 结构 */
const regionOptions = computed(() =>
  Object.keys(pca).map((prov) => ({
    value: prov,
    label: prov,
    children: Object.keys(pca[prov]).map((city) => ({
      value: city,
      label: city,
      children: (pca[prov][city] || []).map((dist) => ({ value: dist, label: dist }))
    }))
  }))
)
const regionProps = { checkStrictly: true }

const rules = {
  campName: [{ required: true, message: '请填写营地名称', trigger: 'blur' }],
  contactName: [{ required: true, message: '请填写联系人', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请填写联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  addressPath: [
    { required: true, type: 'array', message: '请选择所在地区（至少选到省）', trigger: 'change' },
    {
      validator: (_rule, val, cb) => {
        if (Array.isArray(val) && val.length >= 1) cb()
        else cb(new Error('请选择所在地区'))
      },
      trigger: 'change'
    }
  ],
  address: [{ required: true, message: '请填写详细地址', trigger: 'blur' }]
}

function statusText(s) {
  return s === 0 ? '待审核' : s === 1 ? '已通过' : '已驳回'
}
function statusType(s) {
  return s === 0 ? 'warning' : s === 1 ? 'success' : 'danger'
}
function formatTime(v) {
  if (!v) return ''
  const d = new Date(v)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}
function formatRegion(a) {
  if (a.province) return [a.province, a.city, a.district].filter(Boolean).join(' · ')
  if (a.regionName) return a.regionName
  return ''
}

function onAddressChange(val) {
  if (!Array.isArray(val) || val.length === 0) {
    form.province = form.city = form.district = form.regionName = ''
    return
  }
  form.province = val[0] || ''
  form.city = val[1] || ''
  form.district = val[2] || ''
  form.regionName = form.province
}

async function loadApplies() {
  try {
    const res = await myApplies()
    applies.value = res.data || []
  } catch (e) {
    applies.value = []
  }
}

function resetForm() {
  formRef.value?.resetFields()
  form.addressPath = []
  form.province = form.city = form.district = form.regionName = ''
}

async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      campName: form.campName,
      contactName: form.contactName,
      contactPhone: form.contactPhone,
      province: form.province,
      city: form.city,
      district: form.district,
      regionName: form.regionName,
      address: form.address,
      licenseNo: form.licenseNo,
      licenseImg: form.licenseImg,
      reason: form.reason
    }
    await submitApply(payload)
    ElMessage.success('申请已提交，请等待管理员审核')
    resetForm()
    await loadApplies()
  } finally {
    submitting.value = false
  }
}

onMounted(loadApplies)
</script>

<style scoped>
.merchant-apply { padding: 32px 20px 60px; }
.page-head { text-align: center; margin-bottom: 28px; }
.page-head h1 { margin: 0 0 8px; color: #2F3E2E; font-size: 26px; font-weight: 800; }
.page-head p { margin: 0; color: #6B7A66; font-size: 14px; }

.body { display: flex; gap: 24px; align-items: flex-start; }
.form-card { flex: 1.4; border-radius: 14px; border: 1px solid #EFF4ED; }
.list-card { flex: 1; border-radius: 14px; border: 1px solid #EFF4ED; }
.card-title { color: #2F3E2E; font-weight: 700; }

.empty { color: #9AA899; text-align: center; padding: 40px 0; }
.apply-item { padding: 14px 0; border-bottom: 1px solid #F2F0EA; }
.apply-item:last-child { border-bottom: none; }
.apply-top { display: flex; align-items: center; justify-content: space-between; margin-bottom: 6px; }
.apply-name { color: #2F3E2E; font-weight: 600; font-size: 15px; }
.apply-meta { color: #9AA899; font-size: 12px; margin: 0; }
.reject { color: #C0563F; font-size: 13px; margin: 6px 0 0; }

@media (max-width: 900px) {
  .body { flex-direction: column; }
  .form-card, .list-card { width: 100%; }
}
</style>
