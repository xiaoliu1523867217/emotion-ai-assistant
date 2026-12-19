<template>
    <div class="privacy-page">
        <article class="privacy-card">
            <h1>隐私说明与数据使用规则</h1>
            <p class="meta">版本：2026-12-19　·　适用产品：心理健康 AI 助手</p>

            <el-alert
                type="warning"
                :closable="false"
                show-icon
                title="重要提示：本服务是 AI 情绪支持工具，不提供医疗诊断，也不能替代急救。"
                description="AI 生成的内容可能出错。如果你或他人正处于危险中，请优先联系身边可信任的人，并拨打 110 或 120；也可拨打全国统一心理援助热线 12356。"
            />

            <section>
                <h2>一、我们收集哪些数据</h2>
                <ul>
                    <li><strong>账号资料：</strong>用户名、邮箱、加密后的密码、昵称、手机号（选填）、性别和生日（选填），以及你同意本说明的版本和时间。</li>
                    <li><strong>情绪日记：</strong>情绪评分、主要情绪、触发因素、日记内容、睡眠质量、压力水平，以及 AI 生成的情绪分析结果和时间。</li>
                    <li><strong>AI 对话：</strong>会话标题、你发送的消息、AI 回复、发送者类型、时间、情绪标签（如有）和使用的 AI 模型名称。</li>
                    <li><strong>运维与审计：</strong>管理员进行敏感操作时，系统会记录操作人用户名、操作类型、对象 ID、操作摘要和时间。登录 Token 黑名单只保存 Token 的 SHA-256 摘要和过期时间。</li>
                    <li><strong>浏览器本地存储：</strong>登录 Token 和基本用户信息保存在你的浏览器 localStorage 中，用于保持登录态；应用代码不包含广告或第三方统计 SDK。</li>
                </ul>
            </section>

            <section>
                <h2>二、我们如何使用这些数据</h2>
                <ul>
                    <li>提供注册登录、情绪日记记录、AI 情绪分析、AI 心理疏导、会话历史和反馈展示。</li>
                    <li>帮助管理员维护知识文章、排查服务问题，以及对敏感操作进行审计。</li>
                    <li>保护账号与服务安全，例如校验登录状态、撤销已退出的 Token。我们不会将你的日记或对话内容用于广告推送或出售。</li>
                </ul>
            </section>

            <section>
                <h2>三、AI 处理与第三方共享</h2>
                <p>为了生成情绪分析或流式心理疏导回复，本服务会把完成该功能所需的内容发送给 <strong>DeepSeek 开放平台（OpenAI 兼容接口）</strong>：</p>
                <ul>
                    <li>提交情绪日记时：发送主要情绪、情绪评分、睡眠质量、压力水平、触发因素和日记内容，不发送用户名、邮箱或密码。</li>
                    <li>AI 对话时：发送系统提示词、当前会话最近 30 条消息和当前这条消息，不发送账号资料。</li>
                </ul>
                <p>DeepSeek 对数据的处理受其自己的服务条款和隐私政策约束。请不要在日记或对话中填写他人的隐私、密码、证件号等不必要的信息。除提供 AI 能力外，只有经授权的管理员可以因运营维护查看日记和咨询记录；相关访问会写入审计日志。若部署方使用了其他云服务或运维工具，以实际部署环境的说明为准。</p>
            </section>

            <section>
                <h2>四、保存期限与安全</h2>
                <ul>
                    <li>账号资料、日记和对话会保存到你的账号被注销或运营方停止服务为止。</li>
                    <li>注销账号后，你的日记、会话和消息会从业务数据库中删除；管理员所写知识文章的作者关联会被置空，文章本身保留。已退出的 Token 摘要会保留到 Token 过期并被清理。</li>
                    <li>数据库备份中的副本在备份保留周期内自然过期，备份默认保留 14 天，不作为其他用途。服务器访问日志和错误日志按运维配置的期限轮转。</li>
                    <li>我们使用 BCrypt 对密码做不可逆哈希，使用 JWT 与角色权限控制接口访问，并对管理员敏感操作留存审计记录。请同时妥善保管自己的密码和登录设备。</li>
                </ul>
            </section>

            <section>
                <h2>五、你的权利</h2>
                <ul>
                    <li><strong>查阅与导出：</strong>登录后可在本页导出你的账号资料、全部情绪日记、全部会话与消息（JSON 格式），导出内容不包含密码哈希。</li>
                    <li><strong>注销账号：</strong>登录后可在本页注销账号。注销不可恢复，需要再次输入登录密码并确认。</li>
                    <li><strong>其他请求：</strong>更正、删除特定内容或限制处理，请联系实际部署单位的运营者。管理员可在后台情感日志中协助删除日记记录。</li>
                </ul>
            </section>

            <section>
                <h2>六、未成年人</h2>
                <p>如你未满 18 周岁，请在监护人知情和同意的情况下使用本服务；遇到危机时应优先向监护人、老师或专业机构求助。</p>
            </section>

            <section>
                <h2>七、说明与更新</h2>
                <p>本说明为项目内置的隐私说明模板。正式面向公众上线前，实际运营单位应补充主体名称、联系方式和适用的合规审查。说明发生实质变化时会更新版本号；我们会在新用户注册时记录其同意的版本与时间。</p>
            </section>

            <section class="data-rights">
                <h2>我的数据权利</h2>
                <template v-if="isLoggedIn">
                    <p>你可以随时导出自己的数据副本，或永久注销当前账号。</p>
                    <div class="data-actions">
                        <el-button type="primary" :loading="exporting" @click="handleExport">导出我的全部数据（JSON）</el-button>
                        <el-button type="danger" plain :loading="deleting" @click="handleDelete">注销账号</el-button>
                    </div>
                    <p class="hint">注销前建议先导出一份数据。若尚有未完成的 AI 回复，请等待回复结束后再操作。</p>
                </template>
                <p v-else class="hint">登录后可以在此导出自己的数据或注销账号。当前未登录。</p>
            </section>

            <p class="back-link"><router-link to="/">返回首页</router-link></p>
        </article>
    </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { exportMyData, deleteMyAccount } from '@/api/frontend'

const router = useRouter()
const isLoggedIn = computed(() => !!localStorage.getItem('token'))
const exporting = ref(false)
const deleting = ref(false)

const dateStamp = () => {
    const d = new Date()
    const p = (n) => String(n).padStart(2, '0')
    return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}`
}

const handleExport = async () => {
    if (exporting.value) return
    exporting.value = true
    try {
        const data = await exportMyData()
        const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json;charset=utf-8' })
        const url = URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = `情绪AI助手-我的数据-${dateStamp()}.json`
        document.body.appendChild(link)
        link.click()
        link.remove()
        setTimeout(() => URL.revokeObjectURL(url), 1000)
        ElMessage.success('数据导出成功')
    } catch (e) {
        // 请求失败时拦截器已提示
    } finally {
        exporting.value = false
    }
}

const handleDelete = async () => {
    if (deleting.value) return
    try {
        await ElMessageBox.confirm(
            '注销后会永久删除你的账号、全部情绪日记、会话和消息，无法恢复。确定要继续吗？',
            '注销账号',
            { confirmButtonText: '继续注销', cancelButtonText: '取消', type: 'warning' }
        )
        const { value } = await ElMessageBox.prompt(
            '请输入当前登录密码以确认注销。',
            '安全确认',
            {
                confirmButtonText: '确认注销',
                cancelButtonText: '取消',
                inputType: 'password',
                inputPlaceholder: '请输入当前密码',
                inputValidator: (v) => (v ? true : '请输入当前密码')
            }
        )
        deleting.value = true
        await deleteMyAccount({ password: value, confirmText: '注销账号' })
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        ElMessage.success('账号已注销，数据已删除')
        router.replace('/')
    } catch (e) {
        // 取消弹窗或请求失败（请求失败已由拦截器提示）
    } finally {
        deleting.value = false
    }
}
</script>

<style lang="scss" scoped>
.privacy-page {
    min-height: calc(100vh - 64px - 96px);
    padding: 28px 20px 48px;
    background: #f5f7fa;
    box-sizing: border-box;
}
.privacy-card {
    max-width: 900px;
    margin: 0 auto;
    padding: 32px 36px;
    background: #fff;
    border-radius: 10px;
    color: #303133;
    line-height: 1.85;
    font-size: 14px;
    box-shadow: 0 1px 6px rgba(0, 0, 0, 0.04);
    h1 {
        margin: 0 0 8px;
        font-size: 26px;
    }
    .meta {
        margin: 0 0 20px;
        color: #909399;
        font-size: 13px;
    }
    section {
        margin-top: 24px;
        h2 {
            margin: 0 0 8px;
            font-size: 18px;
            color: #2c3e50;
        }
        p {
            margin: 6px 0;
        }
        ul {
            margin: 6px 0;
            padding-left: 22px;
        }
        li {
            margin: 4px 0;
        }
    }
    .data-rights {
        margin-top: 28px;
        padding: 20px;
        border-radius: 8px;
        background: #f4f8ff;
        border: 1px solid #d9ecff;
        .data-actions {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
            margin: 14px 0 8px;
        }
        .hint {
            color: #606266;
            font-size: 13px;
        }
    }
    .back-link {
        margin-top: 24px;
        font-size: 13px;
    }
}
</style>
