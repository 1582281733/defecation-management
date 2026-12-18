import { api, clearToken, getToken, setToken } from './api.js';

const app = document.querySelector('#app');
const state = {
    username: '',
    authMode: 'login',
    poll: null,
    clock: null,
    polling: false,
    seen: {},
    autoRefreshAt: 0,
    swReady: false
};
let renderSeq = 0;

boot();
window.addEventListener('hashchange', boot);
document.addEventListener('visibilitychange', () => {
    if (document.visibilityState === 'visible') {
        poll();
    }
});

async function boot() {
    const seq = ++renderSeq;
    if (!getToken()) {
        stopPoll();
        stopClock();
        renderAuth(state.authMode);
        return;
    }
    prepareNotifications();
    ensurePoll();
    try {
        const me = await api('/api/auth/me');
        if (seq !== renderSeq) {
            return;
        }
        state.username = me.username;
    } catch (error) {
        if (!getToken() || seq !== renderSeq) {
            return;
        }
    }
    if (seq !== renderSeq) {
        return;
    }
    if (location.hash === '#/me') {
        await renderMe(seq);
        return;
    }
    await renderHome(seq);
}

function renderAuth(mode) {
    state.authMode = (mode === 'register') ? 'register' : 'login';
    app.innerHTML = frame(authHtml(), null);
    document.getElementById('show-login').addEventListener('click', () => renderAuth('login'));
    document.getElementById('show-register').addEventListener('click', () => renderAuth('register'));
    document.getElementById('auth-form').addEventListener('submit', submitAuth);
}

function authHtml() {
    const register = state.authMode === 'register';
    return `<section class="view auth">
        <div class="mark" aria-hidden="true"><i></i><i></i><i></i></div>
        <h1 class="brand">粑粑搭子</h1>
        <p class="lede">规律排便，守护肛门健康。</p>
        <div class="segment">
            <button type="button" id="show-login" class="${register ? '' : 'active'}">登录</button>
            <button type="button" id="show-register" class="${register ? 'active' : ''}">注册</button>
        </div>
        <form id="auth-form">
            <label class="field"><span>用户名</span><input id="username" maxlength="20" autocomplete="username" placeholder="2 到 20 位"></label>
            <label class="field"><span>密码</span><input id="password" type="password" maxlength="32" autocomplete="${register ? 'new-password' : 'current-password'}" placeholder="至少 6 位"></label>
            ${confirmField(register)}
            <p class="form-error" id="auth-error"></p>
            <button class="primary" id="auth-submit" type="submit">${register ? '创建账号' : '进入粑粑搭子'}</button>
        </form>
        <p class="fine">记录只留在你的账号里</p>
    </section>`;
}

function confirmField(register) {
    if (!register) {
        return '';
    }
    return '<label class="field"><span>确认密码</span><input id="confirm" type="password" maxlength="32" autocomplete="new-password" placeholder="再输入一次"></label>';
}

async function submitAuth(event) {
    event.preventDefault();
    const username = document.getElementById('username').value.trim();
    const password = document.getElementById('password').value;
    const error = document.getElementById('auth-error');
    const invalid = authInvalid(username, password);
    if (invalid) {
        error.textContent = invalid;
        return;
    }
    const button = document.getElementById('auth-submit');
    button.disabled = true;
    try {
        const path = (state.authMode === 'register') ? '/api/auth/register' : '/api/auth/login';
        const data = await api(path, { method: 'POST', body: { username: username, password: password } });
        await enterApp(data);
    } catch (err) {
        error.textContent = err.message;
        button.disabled = false;
    }
}

function authInvalid(username, password) {
    if (state.authMode === 'register') {
        const confirmValue = document.getElementById('confirm').value;
        if (password !== confirmValue) {
            return '两次输入的密码不一致';
        }
    }
    if (username.length < 2) {
        return '用户名需要 2 到 20 位';
    }
    if (password.length < 6) {
        return '密码需要 6 到 32 位';
    }
    return '';
}

async function enterApp(data) {
    setToken(data.token);
    state.username = data.username;
    prepareNotifications();
    ensurePoll();
    if (location.hash !== '#/home') {
        location.hash = '#/home';
        return;
    }
    await renderHome();
}

async function renderHome(passedSeq) {
    const seq = passedSeq || ++renderSeq;
    stopClock();
    app.innerHTML = frame(loadingHtml('正在打开今天的记录…'), 'home');
    bindTabs();
    try {
        const current = await api('/api/records/current');
        const records = await api('/api/records');
        if (seq !== renderSeq) {
            return;
        }
        app.innerHTML = frame(homeHtml(current, records || []), 'home');
        bindTabs();
        bindHome(current);
    } catch (error) {
        if (seq !== renderSeq || !getToken()) {
            return;
        }
        app.innerHTML = frame(errorHtml(error.message), 'home');
        bindTabs();
        bindRetry(() => renderHome());
    }
}

function homeHtml(current, records) {
    return `<section class="view">
        <header class="top">
            <div>
                <p class="eyebrow">${esc(dateLabel())}</p>
                <h1>${esc(greeting())}，${esc(state.username || '朋友')}</h1>
            </div>
            <div class="seal" aria-hidden="true">律</div>
        </header>
        <p class="summary">${esc(todaySummary(records))}</p>
        ${heroHtml(current)}
        <div class="section-head"><h2>排便记录</h2></div>
        <div class="card records">${renderGroups(records)}</div>
    </section>`;
}

function heroHtml(current) {
    if (!current || !current.ongoing) {
        return `<section class="hero card">
            <button class="go-button" id="start-btn" type="button"><span>开始</span><small>排便</small></button>
            <p class="hint">点一下开始计时。结束之后，开始和结束时间会留在下面。</p>
        </section>`;
    }
    return `<section class="hero card">
        <p class="eyebrow">正在记录</p>
        <p class="timer" data-timer>00:00</p>
        <div class="progress" aria-hidden="true"><span data-progress></span></div>
        <button class="go-button end" id="end-btn" type="button"><span>结束</span><small>排便</small></button>
        <p class="hint">到 60:00 还没点结束，会按开始后 60 分钟自动记下。</p>
    </section>`;
}

function bindHome(current) {
    const start = document.getElementById('start-btn');
    if (start) {
        start.addEventListener('click', onStart);
    }
    const end = document.getElementById('end-btn');
    if (end) {
        end.addEventListener('click', onEnd);
    }
    if (current && current.ongoing && current.record) {
        bindClock(current.record);
    }
}

async function onStart() {
    const button = document.getElementById('start-btn');
    if (button) {
        button.disabled = true;
    }
    try {
        await api('/api/records/start', { method: 'POST' });
        await renderHome();
    } catch (error) {
        pushToast('没能开始', error.message || '请稍后再试');
        if (button) {
            button.disabled = false;
        }
    }
}

async function onEnd() {
    const button = document.getElementById('end-btn');
    if (button) {
        button.disabled = true;
    }
    try {
        await api('/api/records/end', { method: 'POST' });
        await renderHome();
        pushToast('已记下这次排便', '开始和结束时间都留在首页了');
    } catch (error) {
        pushToast('还没记下', error.message || '请稍后再试');
        if (button) {
            button.disabled = false;
        }
    }
}

function bindClock(record) {
    stopClock();
    const start = Date.parse(record.startTime);
    const limit = Date.parse(record.autoEndAt);
    const timer = document.querySelector('[data-timer]');
    const bar = document.querySelector('[data-progress]');
    const paint = () => {
        paintClock(start, limit, timer, bar);
    };
    paint();
    if (Date.now() < limit) {
        state.clock = setInterval(paint, 1000);
    }
}

function paintClock(start, limit, timer, bar) {
    const now = Date.now();
    const span = Math.max(1, limit - start);
    const elapsed = Math.min(Math.max(0, now - start), span);
    if (timer) {
        timer.textContent = formatClock(elapsed);
    }
    if (bar) {
        bar.style.width = Math.min(100, (elapsed / span) * 100) + '%';
    }
    if (now < limit) {
        return;
    }
    stopClock();
    if (Date.now() - state.autoRefreshAt < 2000) {
        return;
    }
    state.autoRefreshAt = Date.now();
    renderHome();
}

async function renderMe(passedSeq) {
    const seq = passedSeq || ++renderSeq;
    stopClock();
    app.innerHTML = frame(loadingHtml('正在读取你的习惯…'), 'me');
    bindTabs();
    try {
        const pref = await api('/api/preferences');
        if (seq !== renderSeq) {
            return;
        }
        app.innerHTML = frame(meHtml(pref), 'me');
        bindTabs();
        bindMe();
    } catch (error) {
        if (seq !== renderSeq || !getToken()) {
            return;
        }
        app.innerHTML = frame(errorHtml(error.message), 'me');
        bindTabs();
        bindRetry(() => renderMe());
    }
}

function meHtml(pref) {
    const first = splitMinutes(pref.firstOffsetMinutes);
    const second = splitMinutes(pref.secondOffsetMinutes);
    const on = !!pref.scheduleEnabled;
    return `<section class="view me">
        <header class="profile">
            <div class="avatar">${esc(initial(state.username))}</div>
            <div>
                <p class="eyebrow">我的节律</p>
                <h1>${esc(state.username || '朋友')}</h1>
            </div>
        </header>
        <section class="card">
            <h2>通知栏</h2>
            <p class="copy" id="notice-state"></p>
            <button class="ghost" id="enable-notify" type="button">允许通知</button>
        </section>
        <section class="card">
            <h2>便后提醒</h2>
            <p class="copy">默认在结束 24 小时和 36 小时后提醒。若在第一次前提前排便，两次都取消；若在两次之间排便，只取消第二次。</p>
            ${offsetFields('第一次', 'first', first)}
            ${offsetFields('第二次', 'second', second)}
            <p class="preview" id="offset-preview"></p>
        </section>
        <section class="card">
            <div class="row">
                <h2>定时排便</h2>
                <button type="button" class="switch ${on ? 'on' : ''}" id="schedule-switch" aria-pressed="${on ? 'true' : 'false'}" aria-label="开启定时排便"><span></span></button>
            </div>
            <p class="copy">到了固定时间就在通知栏提醒。每天只提醒一次。当时没打开应用的话，下次进来会补上。</p>
            <label class="field"><span>时间</span><input id="schedule-time" type="time" value="${esc(pref.scheduleTime || '07:30')}"></label>
        </section>
        <p class="form-error" id="pref-error"></p>
        <button class="primary" id="save-pref" type="button">保存设置</button>
        <button class="text-btn" id="logout" type="button">退出登录</button>
    </section>`;
}

function offsetFields(label, key, parts) {
    const hourMax = (key === 'first') ? 168 : 336;
    return `<div class="offset">
        <span>${label}</span>
        <div class="pair">
            ${stepper(key + '-hours', parts.hours, 0, hourMax, '小时')}
            ${stepper(key + '-mins', parts.mins, 0, 59, '分钟')}
        </div>
    </div>`;
}

function stepper(id, value, min, max, unit) {
    return `<div class="stepper">
        <button type="button" data-step="${id}" data-delta="-1" aria-label="减少${unit}">−</button>
        <input id="${id}" data-offset type="number" min="${min}" max="${max}" value="${value}">
        <button type="button" data-step="${id}" data-delta="1" aria-label="增加${unit}">+</button>
        <em>${unit}</em>
    </div>`;
}

function bindMe() {
    updatePermissionLabel();
    document.getElementById('enable-notify').addEventListener('click', requestPermission);
    document.getElementById('schedule-switch').addEventListener('click', toggleSchedule);
    document.getElementById('save-pref').addEventListener('click', savePreferences);
    document.getElementById('logout').addEventListener('click', logout);
    bindOffsetEditors();
}

function toggleSchedule() {
    const button = document.getElementById('schedule-switch');
    const on = button.getAttribute('aria-pressed') !== 'true';
    button.setAttribute('aria-pressed', on ? 'true' : 'false');
    button.classList.toggle('on', on);
}

function bindOffsetEditors() {
    const update = () => {
        const preview = document.getElementById('offset-preview');
        const first = readOffset('first-hours', 'first-mins');
        const second = readOffset('second-hours', 'second-mins');
        const invalid = validateOffsets(first, second);
        preview.textContent = invalid || ('结束后 ' + offsetLabel(first) + '、' + offsetLabel(second) + ' 各提醒一次');
    };
    document.querySelectorAll('[data-offset]').forEach((node) => node.addEventListener('input', update));
    document.querySelectorAll('[data-step]').forEach((button) => {
        button.addEventListener('click', () => {
            stepInput(button.getAttribute('data-step'), Number(button.getAttribute('data-delta')));
            update();
        });
    });
    update();
}

async function savePreferences() {
    const first = readOffset('first-hours', 'first-mins');
    const second = readOffset('second-hours', 'second-mins');
    const error = document.getElementById('pref-error');
    const invalid = validateOffsets(first, second);
    const time = document.getElementById('schedule-time').value;
    if (invalid) {
        error.textContent = invalid;
        return;
    }
    if (!time) {
        error.textContent = '请设置定时排便时间';
        return;
    }
    const button = document.getElementById('save-pref');
    button.disabled = true;
    try {
        await api('/api/preferences', {
            method: 'PUT',
            body: {
                firstOffsetMinutes: first,
                secondOffsetMinutes: second,
                scheduleEnabled: document.getElementById('schedule-switch').getAttribute('aria-pressed') === 'true',
                scheduleTime: time
            }
        });
        error.textContent = '';
        pushToast('已保存', '便后提醒和定时排便都按新习惯来');
        await poll();
    } catch (err) {
        error.textContent = err.message;
    } finally {
        if (button) {
            button.disabled = false;
        }
    }
}

function validateOffsets(first, second) {
    if (!Number.isInteger(first) || first < 1 || first > 10080) {
        return '第一次提醒需要在 1 分钟到 7 天之间';
    }
    if (!Number.isInteger(second) || second < 2 || second > 20160) {
        return '第二次提醒需要在 2 分钟到 14 天之间';
    }
    if (second <= first) {
        return '第二次提醒需要晚于第一次';
    }
    return '';
}

function readOffset(hoursId, minsId) {
    const hours = readInt(hoursId);
    const mins = readInt(minsId);
    if (!Number.isInteger(hours) || !Number.isInteger(mins)) {
        return NaN;
    }
    return hours * 60 + mins;
}

function readInt(id) {
    const raw = document.getElementById(id).value.trim();
    if (!/^\d+$/.test(raw)) {
        return NaN;
    }
    return Number(raw);
}

function stepInput(id, delta) {
    const input = document.getElementById(id);
    const min = Number(input.min);
    const max = Number(input.max);
    const current = Number(input.value);
    const base = Number.isFinite(current) ? current : min;
    input.value = String(Math.min(max, Math.max(min, base + delta)));
}

function logout() {
    clearToken();
    state.username = '';
    state.authMode = 'login';
    state.seen = {};
    stopPoll();
    stopClock();
    if (location.hash !== '#/login') {
        location.hash = '#/login';
    }
    renderAuth('login');
}

function frame(content, tab) {
    const bar = tab ? tabbar(tab) : '';
    return `<div class="device"><div class="toast-stack" id="toasts"></div>${content}${bar}</div>`;
}

function tabbar(active) {
    return `<nav class="tabbar">
        <button type="button" data-tab="#/home" class="${(active === 'home') ? 'active' : ''}">${tabIcon('home')}<span>首页</span></button>
        <button type="button" data-tab="#/me" class="${(active === 'me') ? 'active' : ''}">${tabIcon('me')}<span>我</span></button>
    </nav>`;
}

function tabIcon(name) {
    if (name === 'home') {
        return '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 10.5 12 4l8 6.5V20a1 1 0 0 1-1 1h-5v-6H10v6H5a1 1 0 0 1-1-1v-9.5Z" fill="currentColor"/></svg>';
    }
    return '<svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="8" r="3.2" fill="currentColor"/><path d="M5.5 19.2c1.2-3 3.5-4.5 6.5-4.5s5.3 1.5 6.5 4.5" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/></svg>';
}

function bindTabs() {
    document.querySelectorAll('[data-tab]').forEach((button) => {
        button.addEventListener('click', () => {
            const target = button.getAttribute('data-tab');
            if (location.hash !== target) {
                location.hash = target;
            }
        });
    });
}

function bindRetry(action) {
    const retry = document.getElementById('retry');
    if (retry) {
        retry.addEventListener('click', action);
    }
}

function loadingHtml(text) {
    return `<section class="view"><p class="loading">${esc(text)}</p></section>`;
}

function errorHtml(message) {
    return `<section class="view"><div class="empty"><h2>暂时没有连上</h2><p>${esc(message || '请稍后再试')}</p><button class="primary" id="retry" type="button">重试</button></div></section>`;
}

function renderGroups(records) {
    if (!records || !records.length) {
        return emptyHtml();
    }
    return groupRecords(records).map((group) => {
        const items = group.items.map(renderRecord).join('');
        return `<section class="day"><header><h3>${esc(dayTitle(group.day))}</h3><span>${group.items.length} 次</span></header>${items}</section>`;
    }).join('');
}

function emptyHtml() {
    return '<div class="empty"><div class="stones" aria-hidden="true"><i></i><i></i><i></i></div><h2>还没有记录</h2><p>下一次规律，从上面那颗按钮开始。</p></div>';
}

function groupRecords(records) {
    const groups = [];
    const index = {};
    records.forEach((record) => {
        const day = String(record.endTime || record.startTime || '').slice(0, 10);
        if (!index[day]) {
            index[day] = [];
            groups.push({ day: day, items: index[day] });
        }
        index[day].push(record);
    });
    return groups;
}

function renderRecord(record) {
    const badge = (record.status === 'AUTO_COMPLETED')
        ? '<em class="badge auto">自动结束</em>'
        : '<em class="badge">已完成</em>';
    return `<article class="record">
        <div>
            <p><b>${esc(clockText(record.startTime))}</b><span>开始</span></p>
            <p><b>${esc(clockText(record.endTime))}</b><span>结束</span></p>
        </div>
        <div class="record-side"><strong>${esc(durationText(record.durationSeconds))}</strong>${badge}</div>
    </article>`;
}

function ensurePoll() {
    if (state.poll) {
        return;
    }
    poll();
    state.poll = setInterval(poll, 8000);
}

function stopPoll() {
    if (!state.poll) {
        return;
    }
    clearInterval(state.poll);
    state.poll = null;
}

function stopClock() {
    if (!state.clock) {
        return;
    }
    clearInterval(state.clock);
    state.clock = null;
}

async function poll() {
    if (state.polling || !getToken()) {
        return;
    }
    state.polling = true;
    try {
        const items = await api('/api/notifications/due');
        const fresh = collectFresh(items || []);
        fresh.forEach(showNotice);
        if (fresh.length) {
            await api('/api/notifications/ack', { method: 'POST', body: { ids: fresh.map((item) => item.id) } });
        }
    } catch (error) {
        // 离线或已经退出时保持安静
    } finally {
        state.polling = false;
    }
}

function collectFresh(items) {
    const fresh = [];
    items.forEach((item) => {
        if (state.seen[item.id]) {
            return;
        }
        state.seen[item.id] = true;
        fresh.push(item);
    });
    return fresh;
}

function showNotice(item) {
    pushToast(item.title, item.body);
    showSystemNotice(item);
}

function pushToast(title, body) {
    const stack = document.getElementById('toasts');
    if (!stack) {
        return;
    }
    const toast = document.createElement('div');
    toast.className = 'toast';
    const strong = document.createElement('strong');
    strong.textContent = title;
    const span = document.createElement('span');
    span.textContent = body;
    toast.appendChild(strong);
    toast.appendChild(span);
    stack.appendChild(toast);
    setTimeout(() => toast.remove(), 6500);
}

async function showSystemNotice(item) {
    if (!('Notification' in window) || Notification.permission !== 'granted') {
        return;
    }
    const options = { body: item.body, icon: '/favicon.svg', tag: 'shulv-' + item.id };
    try {
        const registration = await navigator.serviceWorker.getRegistration();
        if (registration) {
            await registration.showNotification(item.title, options);
            return;
        }
    } catch (error) {
        // 继续用页面通知
    }
    try {
        new Notification(item.title, options);
    } catch (error) {
        // 系统通知不可用时，页面内提示仍然在
    }
}

function prepareNotifications() {
    if (!('serviceWorker' in navigator) || state.swReady) {
        return;
    }
    state.swReady = true;
    navigator.serviceWorker.register('/sw.js').catch(() => {});
}

async function requestPermission() {
    if (!('Notification' in window)) {
        pushToast('这个浏览器没有通知栏', '打开应用时，仍然会在页面里提醒你');
        updatePermissionLabel();
        return;
    }
    const result = await Notification.requestPermission();
    updatePermissionLabel();
    if (result === 'granted') {
        pushToast('通知栏已开启', '到点后会在系统通知里提醒你');
        return;
    }
    pushToast('还没有开启通知栏', '可以在浏览器的站点设置里允许通知');
}

function updatePermissionLabel() {
    const label = document.getElementById('notice-state');
    const button = document.getElementById('enable-notify');
    if (!label || !button) {
        return;
    }
    label.textContent = permissionText();
    if ('Notification' in window && Notification.permission === 'granted') {
        button.textContent = '通知栏已开启';
        button.disabled = true;
        return;
    }
    button.disabled = false;
    button.textContent = '允许通知';
}

function permissionText() {
    if (!('Notification' in window)) {
        return '这个浏览器没有系统通知。应用打开时，提醒仍会出现在页面顶部。';
    }
    if (Notification.permission === 'granted') {
        return '已允许。应用开着时，到点会进入系统通知栏；当时没开，下次进来会补上。';
    }
    if (Notification.permission === 'denied') {
        return '通知被浏览器拦住了。可以在地址栏的站点设置里改为允许。';
    }
    return '允许后，便后提醒和定时排便会出现在系统通知栏。';
}

function greeting() {
    const hour = new Date().getHours();
    if (hour < 5) return '夜深了';
    if (hour < 11) return '早上好';
    if (hour < 14) return '中午好';
    if (hour < 18) return '下午好';
    return '晚上好';
}

function dateLabel() {
    const now = new Date();
    const weeks = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
    return (now.getMonth() + 1) + '月' + now.getDate() + '日 · ' + weeks[now.getDay()];
}

function todaySummary(records) {
    const key = todayKey();
    const items = records.filter((record) => String(record.endTime || '').slice(0, 10) === key);
    if (!items.length) {
        return '今天还没有记录';
    }
    const seconds = items.reduce((sum, record) => sum + Number(record.durationSeconds || 0), 0);
    return '今天 ' + items.length + ' 次 · ' + durationText(seconds);
}

function todayKey() {
    const now = new Date();
    return now.getFullYear() + '-' + pad(now.getMonth() + 1) + '-' + pad(now.getDate());
}

function dayTitle(isoDay) {
    const target = new Date(isoDay + 'T00:00:00');
    const now = new Date();
    const startToday = new Date(now.getFullYear(), now.getMonth(), now.getDate());
    const diff = Math.round((startToday.getTime() - target.getTime()) / 86400000);
    if (diff === 0) return '今天';
    if (diff === 1) return '昨天';
    const weeks = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
    return (target.getMonth() + 1) + '月' + target.getDate() + '日 · ' + weeks[target.getDay()];
}

function durationText(seconds) {
    const total = Math.max(0, Math.floor(Number(seconds) || 0));
    const minutes = Math.floor(total / 60);
    const remain = total % 60;
    if (minutes >= 60) return '60 分钟';
    if (minutes <= 0) return remain + ' 秒';
    if (remain === 0) return minutes + ' 分钟';
    return minutes + ' 分 ' + remain + ' 秒';
}

function clockText(iso) {
    if (!iso || String(iso).length < 16) {
        return '--:--';
    }
    return String(iso).slice(11, 19);
}

function formatClock(ms) {
    const total = Math.max(0, Math.floor(ms / 1000));
    const minutes = Math.floor(total / 60);
    const seconds = total % 60;
    return pad(minutes) + ':' + pad(seconds);
}

function pad(number) {
    return (number < 10) ? '0' + number : String(number);
}

function splitMinutes(total) {
    const minutes = Math.max(0, Number(total) || 0);
    return { hours: Math.floor(minutes / 60), mins: minutes % 60 };
}

function offsetLabel(minutes) {
    if (minutes === 1440) return '一天';
    if (minutes === 2160) return '一天半';
    const hours = Math.floor(minutes / 60);
    const mins = minutes % 60;
    if (mins === 0) return hours + '小时';
    if (hours === 0) return mins + '分钟';
    return hours + '小时' + mins + '分钟';
}

function initial(name) {
    const text = (name || '舒').trim();
    return text.slice(0, 1) || '舒';
}

function esc(value) {
    return String((value == null) ? '' : value).replace(/[&<>"']/g, (char) => {
        if (char === '&') return '&amp;';
        if (char === '<') return '&lt;';
        if (char === '>') return '&gt;';
        if (char === '"') return '&quot;';
        return '&#39;';
    });
}
