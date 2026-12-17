import { createApp } from 'vue'
import './style.css'
import App from './App.vue'
// 全局注册 Element Plus（跟老师视频一致）
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import router from './router'
// 全量引入图标并全局注册
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import { createPinia } from 'pinia'

const app = createApp(App)
const pinia = createPinia()

// 全局注册 Element Plus 组件（让 <component :is="'elInput'"> 能找到）
app.use(ElementPlus)

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(router).use(pinia).mount('#app')
