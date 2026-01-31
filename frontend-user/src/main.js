import { createApp } from 'vue'
import { createPinia } from 'pinia'
import { Lazyload, Toast, Tabbar, TabbarItem } from 'vant'
import 'vant/lib/index.css'
import App from './App.vue'
import router from './router'
import './styles/index.css'

const app = createApp(App)

app.use(createPinia())
app.use(router)
app.use(Lazyload)
app.use(Toast)
app.use(Tabbar)
app.use(TabbarItem)

app.mount('#app')
