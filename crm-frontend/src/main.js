import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'
import './styles/index.css'

const app = createApp(App)

// Pinia 必须先于路由安装，确保全局守卫能够读取登录状态。
app.use(createPinia())
app.use(ElementPlus)
app.use(router)
app.mount('#app')
