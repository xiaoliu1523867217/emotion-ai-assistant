<template>
    <div class="container">
        <div class="title">
            <div class="title-text">
                <h2>创建您的账号</h2>
                <p>请填写注册信息</p>
            </div>
        </div>
        <div class="form-container">
            <el-form  label-position="top" :model="formData" :rules="rules" ref="submitFormRef">
                <el-form-item label="用户名" prop="username">
                    <el-input v-model="formData.username" placeholder="请输入用户名" size="large"/>
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                    <el-input v-model="formData.email" placeholder="请输入邮箱" size="large"/>
                </el-form-item>
                <el-form-item label="昵称" prop="nickname">
                    <el-input v-model="formData.nickname" placeholder="请输入昵称（可选）" size="large"/>
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                    <el-input v-model="formData.phone" placeholder="请输入手机号（可选）" size="large"/>
                </el-form-item>
                <el-form-item label="密码" prop="password">
                    <el-input v-model="formData.password" placeholder="请输入密码" type="password" show-password size="large"/>
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                    <el-input v-model="formData.confirmPassword" placeholder="请确认密码" type="password" show-password size="large"/>
                </el-form-item>
                <el-form-item prop="privacyAgreed">
                    <div class="privacy-agree">
                        <el-checkbox v-model="formData.privacyAgreed">我已阅读并同意</el-checkbox>
                        <router-link to="/privacy" target="_blank" class="privacy-link">《隐私说明与数据使用规则》</router-link>
                    </div>
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" class="btn" :loading="loading" @click="submitForm(submitFormRef)" size="large">注册</el-button>
                </el-form-item>
            </el-form>
        </div>
    </div>
</template>

<script setup>
import { reactive ,ref} from 'vue'
import { register } from '@/api/frontend'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()

const formData = reactive({
    "username": "", 
    "email": "",    
    "nickname": "",
    "phone": "",
    "password": "",
    "confirmPassword": "",
    "gender": 0,
    "privacyAgreed": false
})

const validateConfirmPassword = (rule, value, callback) => {
    if (value !== formData.password) {
        callback(new Error('两次输入的密码不一致'))
    } else {
        callback()
    }
}

const validatePrivacyAgreed = (rule, value, callback) => {
    if (value === true) {
        callback()
    } else {
        callback(new Error('请先阅读并同意隐私说明'))
    }
}

const rules = reactive({
    "username": [
        { required: true, message: "请输入用户名", trigger: "blur" },
        { pattern: /^[a-zA-Z0-9_]{3,50}$/, message: "用户名为3-50位字母、数字或下划线", trigger: "blur" }
    ],
    "email": [
        { required: true, message: "请输入邮箱", trigger: "blur" },
        { type: "email", message: "邮箱格式不正确", trigger: "blur" }
    ],
    "nickname": [
        { max: 50, message: "昵称长度不能超过50个字符", trigger: "blur" }
    ],
    "phone": [
        { pattern: /^$|^1[3456789]\d{9}$/, message: "手机号格式不正确", trigger: "blur" }
    ],
    "password": [
        { required: true, message: "请输入密码", trigger: "blur" },
        { min: 6, max: 20, message: "密码长度需在6-20位之间", trigger: "blur" }
    ],
    "confirmPassword": [
        { required: true, message: "请确认密码", trigger: "blur" },
        { validator: validateConfirmPassword, trigger: "blur" }
    ],
    "privacyAgreed": [
        { validator: validatePrivacyAgreed, trigger: "change" }
    ],
})

const submitFormRef = ref(null)
const loading = ref(false)

const submitForm = async(formEl) => {
    if (!formEl || loading.value) return
    await formEl.validate((valid) => {
        if (!valid) return
        loading.value = true
        // 拦截器成功时已经返回 data.data，失败时会统一提示错误并 reject
        register(formData).then(() => {
            ElMessage.success('注册成功')
            router.push('/auth/login')
        }).catch(() => {}).finally(() => {
            loading.value = false
        })
    })
}
</script>

<style lang="scss" scoped>
.container {
    width: 100%;
    .flex-box {
        display: flex;
        align-items: center;
    }
    .title {
        .title-text {
            text-align: center;
            h2 {
                font-size: 36px;
                margin-bottom: 10px;
            }
            p {
                font-size: 18px;
                color: #6b7280;
            }
        }       
    }
    .form-container {
        max-width: 430px;
        margin: 30px auto 0;
        .privacy-agree {
            display: flex;
            align-items: center;
            flex-wrap: wrap;
            line-height: 1.6;
        }
        .privacy-link {
            color: #409eff;
            text-decoration: none;
        }
        .btn {
            margin-top: 20px;
            width: 100%;
        }
    }
    .footer {
        text-align: center;
        padding: 30px 0;
    }
}
</style>
