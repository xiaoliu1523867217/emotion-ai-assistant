<template>
    <div v-if="visible" class="crisis-notice" :class="{ danger: isDanger }" role="alert">
        <p class="crisis-title">{{ isDanger ? '请优先确保你现在的安全' : '你可能需要更多支持' }}</p>
        <template v-if="isDanger">
            <p>如果你有伤害自己或他人的想法，或正处于危险中：请先远离可能伤害自己的物品和环境，立即联系身边可信任的人陪伴你，不要独处。</p>
            <p class="crisis-actions">
                如有立即危险，请拨打
                <a :href="'tel:' + EMERGENCY_POLICE">{{ EMERGENCY_POLICE }}</a> 或
                <a :href="'tel:' + EMERGENCY_MEDICAL">{{ EMERGENCY_MEDICAL }}</a>；也可拨打全国统一心理援助热线
                <a :href="'tel:' + CRISIS_HOTLINE"><strong>{{ CRISIS_HOTLINE }}</strong></a>。
            </p>
        </template>
        <template v-else>
            <p>你的情绪状态可能需要更多关心。建议尽快和可信任的人聊聊，或联系学校心理咨询中心、专业心理服务机构。</p>
            <p class="crisis-actions">
                如有立即危险，请拨打 <a :href="'tel:' + EMERGENCY_POLICE">{{ EMERGENCY_POLICE }}</a> 或
                <a :href="'tel:' + EMERGENCY_MEDICAL">{{ EMERGENCY_MEDICAL }}</a>；也可拨打全国统一心理援助热线
                <a :href="'tel:' + CRISIS_HOTLINE">{{ CRISIS_HOTLINE }}</a>。
            </p>
        </template>
        <p class="crisis-footnote">AI 分析可能出错，不能替代专业评估或紧急救助。请不要只依赖 AI。</p>
    </div>
</template>

<script setup>
import { computed } from 'vue'
import { CRISIS_HOTLINE, EMERGENCY_POLICE, EMERGENCY_MEDICAL } from '@/config/safety'

const props = defineProps({
    level: {
        type: [String, Number],
        default: '0'
    }
})

const isDanger = computed(() => String(props.level) === '3')
const visible = computed(() => ['2', '3'].includes(String(props.level)))
</script>

<style lang="scss" scoped>
.crisis-notice {
    margin: 14px 0 18px;
    padding: 16px 18px;
    border-radius: 8px;
    border: 1px solid #e6a23c;
    background: #fdf6ec;
    color: #7a4b0b;
    line-height: 1.8;
    font-size: 14px;
    p {
        margin: 0 0 8px;
    }
    p:last-child {
        margin-bottom: 0;
    }
    &.danger {
        border-color: #f56c6c;
        background: #fef0f0;
        color: #8a1f1f;
    }
    .crisis-title {
        font-size: 17px;
        font-weight: 700;
        color: #b23b0c;
    }
    &.danger .crisis-title {
        color: #c0392b;
    }
    .crisis-actions a {
        color: inherit;
        font-weight: 600;
        text-decoration: underline;
    }
    .crisis-footnote {
        margin-top: 10px;
        font-size: 12px;
        opacity: 0.85;
    }
}
</style>
