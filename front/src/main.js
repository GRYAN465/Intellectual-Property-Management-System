import { createApp } from 'vue'
import { createPinia } from 'pinia' // 引入 Pinia（来自第一个main.js）
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import './assets/index.less'
import { Edit, Download, Search, Refresh } from '@element-plus/icons-vue'
import '@fortawesome/fontawesome-free/css/all.css'


const app = createApp(App)

app.use(createPinia())
app.use(router)
app.use(ElementPlus)

app.component('Edit', Edit)
app.component('Download', Download)
app.component('Search', Search)
app.component('Refresh', Refresh)


app.mount('#app')