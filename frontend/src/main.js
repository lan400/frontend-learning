import { createApp } from 'vue';
import { createPinia } from 'pinia';
import App from './App.vue';
import router from './router';
import { initTelemetry } from './utils/telemetry';
import './styles.css';

const app = createApp(App);

app.use(createPinia());
app.use(router);
initTelemetry(router);
app.mount('#app');
