<template>
    <div class="container">
        <div class="title">
            <div class="back-home" @click="router.push('/')">
                <el-icon><Back /></el-icon>
                <span>返回首页</span>
            </div>
            <div class="title-text">
                <h2>登录您的账号</h2>
                <p>请输入您的登录信息</p>
            </div>
        </div>
        <div class="form-container">
            <el-form
                ref="ruleFormRef"
                :model="formData"
                :rules="rules"
                label-position="top"
            >
                <el-form-item label="用户名或邮箱" prop="username">
                    <el-input v-model="formData.username" size="large" placeholder="请输入用户名或邮箱" @keyup.enter="submitForm(ruleFormRef)" />
                </el-form-item>
                <el-form-item label="密码" prop="password">
                    <el-input v-model="formData.password" size="large" type="password" placeholder="请输入密码" show-password @keyup.enter="submitForm(ruleFormRef)" />
                </el-form-item>
                <el-button class="btn" type="primary" size="large" :loading="loading" @click="submitForm(ruleFormRef)">登录</el-button>
            </el-form>
            <div class="footer">
                <p>还没有账号？<router-link to="/auth/register">去注册</router-link></p>
            </div>
        </div>
    </div>
</template>
<script setup>
import { ref } from 'vue'
import { login } from '@/api/admin'
import { useRouter, useRoute } from 'vue-router'
const router = useRouter()
const route = useRoute()

const formData = ref({
    username: '',
    password: ''
})

const rules = {
    username: [
        { required: true, message: '请输入用户名或邮箱', trigger: 'blur' }
    ],
    password: [
        { required: true, message: '请输入密码', trigger: 'blur' }
    ]
}

const ruleFormRef = ref(null)
const loading = ref(false)

const submitForm = async (formEl) => {
    if (!formEl || loading.value) return
    await formEl.validate((valid) => {
        if (!valid) return
        loading.value = true
        login(formData.value).then(data => {
            if (!data || !data.token) return
            localStorage.setItem('token', data.token)
            localStorage.setItem('userInfo', JSON.stringify(data.userInfo))
            //根据用户角色跳转不同页面（后端返回的 userType 是数字，统一转字符串比较）
            if (String(data.userInfo.userType) === '2') {
                router.push('/back/dashboard')
            } else {
                // 登录前想访问的前台页面，登录后跳回；不合法则回首页
                const redirect = route.query.redirect
                const valid = typeof redirect === 'string'
                    && redirect.startsWith('/')
                    && !redirect.startsWith('/back')
                    && !redirect.startsWith('/auth')
                router.push(valid ? redirect : '/')
            }
        }).catch(() => {}).finally(() => {
            loading.value = false
        })
    })
}
</script>
<style lang="scss" scoped>
.container {
    width: 384px;
    .title {
        .back-home {
            margin-bottom: 60px;
        }
        .title-text {
            text-align: center;
            h2 {
                font-size: 36px;
                margin-bottom: 10px;
            }
            p {
                font-size: 18px;
                color: #606266;
            }
        }
    }
    .form-container {
        margin-top: 30px;
        .btn {
            margin-top: 40px;
            width: 100%;
        }
        .footer {
            text-align: center;
            margin-top: 30px;
        }
    }
}
</style>
