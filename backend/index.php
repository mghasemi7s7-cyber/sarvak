<?php
/**
 * پنل وب فارسی سروک (Sarvak) — هماهنگ با اپلیکیشن اندروید روی هاست اشتراکی ایران
 */
declare(strict_types=1);
?><!DOCTYPE html>
<html lang="fa" dir="rtl">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>سروک — دفترچه و تایم‌لاین خصوصی مخاطبان</title>
<style>
@font-face{font-family:'Vazirmatn';src:url('assets/fonts/Vazirmatn-Regular.woff2') format('woff2');font-weight:400;font-display:swap;}
@font-face{font-family:'Vazirmatn';src:url('assets/fonts/Vazirmatn-Medium.woff2') format('woff2');font-weight:500;font-display:swap;}
@font-face{font-family:'Vazirmatn';src:url('assets/fonts/Vazirmatn-Bold.woff2') format('woff2');font-weight:700;font-display:swap;}

:root {
  --bg: #F6F3EC;
  --surface: #FFFDF8;
  --surface-2: #F0ECE2;
  --border: #E5DED0;
  --text: #1F1B16;
  --muted: #70675B;
  --accent: #D99B00;
  --accent-soft: #FFF3CC;
  --note: #8B6D2C;
  --action: #2163B8;
  --action-soft: #E8F1FC;
  --feedback: #1E7E5F;
  --feedback-soft: #E5F5EE;
  --deal: #7A3EB1;
  --deal-soft: #F2E8FB;
  --sms: #1C7C54;
  --sms-soft: #E3F6EC;
  --danger: #B9382C;
  --shadow: 0 10px 28px rgba(31,27,22,0.06);
}
[data-theme="dark"] {
  --bg: #12110F;
  --surface: #1C1A17;
  --surface-2: #25221E;
  --border: #332F29;
  --text: #F2ECE1;
  --muted: #A1988B;
  --accent: #F0B429;
  --accent-soft: #3A2F12;
  --note: #E2BE68;
  --action: #6DA9F5;
  --action-soft: #182940;
  --feedback: #5FD1A8;
  --feedback-soft: #143227;
  --deal: #C291F2;
  --deal-soft: #2D1E3D;
  --sms: #63D9A3;
  --sms-soft: #143025;
  --danger: #EE7A70;
  --shadow: 0 10px 28px rgba(0,0,0,0.35);
}

*{box-sizing:border-box;font-family:'Vazirmatn',Tahoma,sans-serif;}
html,body{margin:0;height:100%;background:var(--bg);color:var(--text);}
button,input,textarea,select{font-family:inherit;color:inherit;}
button{cursor:pointer;}

/* Auth Screen */
.auth-wrap{min-height:100vh;display:flex;align-items:center;justify-content:center;padding:24px;}
.auth-card{background:var(--surface);border:1px solid var(--border);border-radius:26px;padding:30px;width:100%;max-width:410px;box-shadow:var(--shadow);}
.brand{display:flex;align-items:center;gap:12px;margin-bottom:8px;}
.brand-dot{width:44px;height:44px;border-radius:14px;background:linear-gradient(135deg,#F3BE34,#D99B00);display:flex;align-items:center;justify-content:center;color:#fff;font-size:21px;font-weight:700;}
.brand h1{margin:0;font-size:24px;}
.auth-sub{color:var(--muted);font-size:13px;line-height:1.7;margin:0 0 20px;}
.tabs{display:flex;background:var(--surface-2);padding:4px;border-radius:12px;margin-bottom:16px;}
.tabs button{flex:1;border:none;background:transparent;padding:8px;border-radius:9px;font-size:13px;color:var(--muted);font-weight:500;}
.tabs button.active{background:var(--surface);color:var(--text);font-weight:700;box-shadow:0 2px 6px rgba(0,0,0,0.06);}
.field{margin-bottom:12px;}
.field label{display:block;font-size:12px;color:var(--muted);margin-bottom:5px;}
.field input,.field textarea{width:100%;padding:11px 13px;border:1px solid var(--border);border-radius:12px;background:var(--bg);font-size:14px;outline:none;}
.field input:focus,.field textarea:focus{border-color:var(--accent);}
.btn-primary{width:100%;border:none;border-radius:13px;background:var(--accent);color:#fff;padding:12px;font-size:14px;font-weight:700;}
.btn-primary:hover{filter:brightness(0.95);}
.alert{padding:10px 12px;border-radius:11px;font-size:13px;margin-bottom:12px;background:#FDECEC;color:#8B2323;border:1px solid #F5C2C2;}

/* Main App Layout */
.app{display:grid;grid-template-columns:340px 1fr;height:100vh;overflow:hidden;}
.sidebar{background:var(--surface);border-left:1px solid var(--border);display:flex;flex-direction:column;height:100vh;}
.sb-head{padding:16px 16px 12px;border-bottom:1px solid var(--border);}
.sb-top{display:flex;align-items:center;justify-content:space-between;margin-bottom:12px;}
.sb-title{display:flex;align-items:center;gap:9px;font-weight:700;font-size:19px;}
.sb-title .mini{width:30px;height:30px;border-radius:10px;background:linear-gradient(135deg,#F3BE34,#D99B00);color:#fff;display:flex;align-items:center;justify-content:center;font-size:15px;}
.icon-btn{border:1px solid var(--border);background:var(--surface-2);color:var(--text);border-radius:10px;padding:6px 10px;font-size:13px;}
.icon-btn:hover{border-color:var(--accent);}
.search{width:100%;border:1px solid var(--border);background:var(--bg);border-radius:12px;padding:9px 12px;font-size:13px;outline:none;}
.search:focus{border-color:var(--accent);}
.sb-nav{display:flex;gap:6px;margin-top:10px;}
.sb-nav button{flex:1;border:1px solid var(--border);background:transparent;border-radius:10px;padding:7px 4px;font-size:12px;color:var(--muted);}
.sb-nav button.active{background:var(--accent-soft);border-color:var(--accent);color:var(--text);font-weight:700;}
.contact-list{flex:1;overflow-y:auto;padding:8px;}
.contact-item{display:flex;gap:11px;align-items:center;padding:11px;border-radius:15px;cursor:pointer;margin-bottom:4px;border:1px solid transparent;transition:background .12s;}
.contact-item:hover{background:var(--surface-2);}
.contact-item.active{background:var(--accent-soft);border-color:rgba(217,155,0,.35);}
.avatar{width:44px;height:44px;border-radius:14px;display:flex;align-items:center;justify-content:center;color:#fff;font-weight:700;font-size:16px;flex-shrink:0;}
.c-meta{flex:1;min-width:0;}
.c-row{display:flex;align-items:center;justify-content:space-between;gap:6px;}
.c-name{font-weight:700;font-size:14px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;}
.c-time{font-size:11px;color:var(--muted);flex-shrink:0;}
.c-prev{font-size:12px;color:var(--muted);white-space:nowrap;overflow:hidden;text-overflow:ellipsis;margin-top:3px;}
.badge-dot{background:var(--action);color:#fff;border-radius:99px;font-size:10px;padding:1px 6px;font-weight:700;}
.sb-foot{padding:10px 14px;border-top:1px solid var(--border);display:flex;align-items:center;justify-content:space-between;font-size:12px;color:var(--muted);}

/* Main Area */
.main{display:flex;flex-direction:column;height:100vh;background:var(--bg);position:relative;}
.chat-head{background:var(--surface);border-bottom:1px solid var(--border);padding:12px 20px;display:flex;align-items:center;justify-content:space-between;gap:12px;}
.chat-person{display:flex;align-items:center;gap:12px;min-width:0;}
.chat-person h2{margin:0;font-size:16px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;}
.chat-person .sub{font-size:12px;color:var(--muted);}
.privacy-bar{background:var(--accent-soft);color:var(--text);font-size:12px;text-align:center;padding:6px 12px;border-bottom:1px solid var(--border);}
.filter-bar{display:flex;gap:6px;padding:10px 20px 0;flex-wrap:wrap;}
.chip{border:1px solid var(--border);background:var(--surface);color:var(--muted);border-radius:99px;padding:5px 12px;font-size:12px;}
.chip.active{background:var(--text);color:var(--surface);border-color:var(--text);font-weight:700;}

.timeline{flex:1;overflow-y:auto;padding:16px 24px 20px;display:flex;flex-direction:column;gap:10px;}
.date-sep{align-self:center;background:var(--surface-2);color:var(--muted);font-size:11px;padding:4px 12px;border-radius:99px;margin:8px 0 4px;border:1px solid var(--border);}
.bubble{background:var(--surface);border:1px solid var(--border);border-radius:18px;padding:12px 15px;max-width:740px;width:fit-content;min-width:220px;box-shadow:0 2px 8px rgba(0,0,0,0.03);position:relative;}
.bubble.type-action{border-right:4px solid var(--action);}
.bubble.type-feedback{border-right:4px solid var(--feedback);}
.bubble.type-deal{border-right:4px solid var(--deal);}
.bubble.type-note{border-right:4px solid var(--accent);}
.b-head{display:flex;align-items:center;gap:8px;margin-bottom:6px;flex-wrap:wrap;}
.pill{font-size:11px;padding:2px 8px;border-radius:99px;font-weight:700;}
.pill.note{background:var(--accent-soft);color:var(--note);}
.pill.action{background:var(--action-soft);color:var(--action);}
.pill.feedback{background:var(--feedback-soft);color:var(--feedback);}
.pill.deal{background:var(--deal-soft);color:var(--deal);}
.pill.sms{background:var(--sms-soft);color:var(--sms);}
.b-body{font-size:14px;line-height:1.85;white-space:pre-wrap;word-break:break-word;}
.b-amount{margin-top:8px;font-size:13px;font-weight:700;color:var(--deal);}
.b-foot{display:flex;align-items:center;justify-content:space-between;gap:14px;margin-top:9px;padding-top:7px;border-top:1px dashed var(--border);font-size:11px;color:var(--muted);}
.b-actions{display:flex;gap:6px;flex-wrap:wrap;}
.mini-btn{border:1px solid var(--border);background:var(--surface-2);color:var(--text);border-radius:8px;padding:3px 8px;font-size:11px;text-decoration:none;}
.mini-btn.sms{color:var(--sms);border-color:rgba(28,124,84,.35);background:var(--sms-soft);}
.mini-btn.del{color:var(--danger);}

/* Composer */
.composer{background:var(--surface);border-top:1px solid var(--border);padding:12px 20px 14px;}
.comp-types{display:flex;gap:6px;margin-bottom:8px;flex-wrap:wrap;align-items:center;}
.comp-types button{border:1px solid var(--border);background:transparent;border-radius:99px;padding:4px 12px;font-size:12px;color:var(--muted);}
.comp-types button.active{background:var(--accent-soft);border-color:var(--accent);color:var(--text);font-weight:700;}
.comp-extras{display:flex;gap:8px;margin-bottom:8px;flex-wrap:wrap;}
.comp-extras input{border:1px solid var(--border);background:var(--bg);border-radius:10px;padding:7px 10px;font-size:13px;outline:none;max-width:220px;}
.comp-row{display:flex;gap:8px;align-items:flex-end;}
.comp-row textarea{flex:1;min-height:46px;max-height:150px;resize:vertical;border:1px solid var(--border);background:var(--bg);border-radius:14px;padding:10px 13px;font-size:14px;line-height:1.6;outline:none;}
.comp-row textarea:focus{border-color:var(--accent);}
.send-btn{border:none;border-radius:13px;padding:12px 16px;font-weight:700;font-size:13px;white-space:nowrap;}
.send-private{background:var(--accent);color:#fff;}
.send-sms{background:var(--sms);color:#fff;}

/* Overview & Empty */
.empty{margin:auto;text-align:center;color:var(--muted);max-width:380px;padding:24px;}
.empty h3{margin:0 0 8px;color:var(--text);}
.overview-wrap{flex:1;overflow-y:auto;padding:22px;}
.stats-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(170px,1fr));gap:12px;margin-bottom:20px;}
.stat-card{background:var(--surface);border:1px solid var(--border);border-radius:18px;padding:16px;}
.stat-label{font-size:12px;color:var(--muted);}
.stat-val{font-size:22px;font-weight:700;margin-top:6px;}
.ov-item{background:var(--surface);border:1px solid var(--border);border-radius:16px;padding:13px 16px;margin-bottom:10px;display:flex;justify-content:space-between;gap:12px;align-items:flex-start;cursor:pointer;}
.ov-item:hover{border-color:var(--accent);}

/* Modal */
.modal-bg{position:fixed;inset:0;background:rgba(0,0,0,.45);display:flex;align-items:center;justify-content:center;z-index:50;padding:16px;}
.modal{background:var(--surface);border:1px solid var(--border);border-radius:22px;padding:22px;width:100%;max-width:440px;box-shadow:var(--shadow);}
.modal h3{margin:0 0 14px;font-size:18px;}
.modal-actions{display:flex;gap:8px;margin-top:16px;justify-content:flex-end;}

.hidden{display:none!important;}
.back-mobile{display:none;}
@media (max-width:860px){
  .app{grid-template-columns:1fr;}
  .app.show-main .sidebar{display:none;}
  .app:not(.show-main) .main{display:none;}
  .back-mobile{display:inline-flex;}
}
</style>
</head>
<body>

<div id="authScreen" class="auth-wrap hidden">
  <div class="auth-card">
    <div class="brand">
      <div class="brand-dot">س</div>
      <div>
        <h1>سروک</h1>
      </div>
    </div>
    <p class="sub">تایم‌لاین خصوصی و دفترچه ارتباط با مخاطبان — متصل به هاست اختصاصی شما و هماهنگ با اپلیکیشن اندروید سروک.</p>
    <div class="tabs">
      <button id="tabLogin" class="active" onclick="setAuthTab('login')">ورود</button>
      <button id="tabReg" onclick="setAuthTab('register')">ساخت حساب</button>
    </div>
    <div id="authError" class="alert hidden"></div>
    <form id="authForm" onsubmit="submitAuth(event)">
      <div id="nameField" class="field hidden">
        <label>نام نمایشی</label>
        <input type="text" id="authName" placeholder="مثلاً علی رضایی">
      </div>
      <div class="field">
        <label>ایمیل</label>
        <input type="email" id="authEmail" required dir="ltr" placeholder="you@example.com">
      </div>
      <div class="field">
        <label>رمز عبور</label>
        <input type="password" id="authPass" required dir="ltr" minlength="6" placeholder="حداقل ۶ کاراکتر">
      </div>
      <button class="btn-primary" id="authSubmit" type="submit">ورود به سروک</button>
    </form>
  </div>
</div>

<div id="appScreen" class="app hidden">
  <aside class="sidebar">
    <div class="sb-head">
      <div class="sb-top">
        <div class="sb-title"><div class="mini">س</div> سروک</div>
        <div style="display:flex;gap:6px;">
          <button class="icon-btn" onclick="openContactModal()" title="مخاطب جدید">+ مخاطب</button>
          <button class="icon-btn" onclick="toggleTheme()" title="تغییر تم">◐</button>
        </div>
      </div>
      <input class="search" id="searchInput" placeholder="جستجو در نام، شماره، شرکت..." oninput="renderContacts()">
      <div class="sb-nav">
        <button id="navContacts" class="active" onclick="setMode('contacts')">مخاطبان</button>
        <button id="navActions" onclick="setMode('actions')">اقدامات</button>
        <button id="navDeals" onclick="setMode('deals')">معاملات</button>
        <button id="navSms" onclick="setMode('sms')">پیامک‌ها</button>
      </div>
    </div>
    <div id="contactList" class="contact-list"></div>
    <div class="sb-foot">
      <span id="userLabel">کاربر</span>
      <div style="display:flex;gap:6px;">
        <button class="icon-btn" onclick="exportBackup()" title="دانلود بکاپ JSON">بکاپ</button>
        <button class="icon-btn" onclick="logout()">خروج</button>
      </div>
    </div>
  </aside>

  <main class="main" id="mainPane">
    <div class="empty" id="emptyState">
      <h3>فضای خصوصی سروک</h3>
      <p>یکی از مخاطبان را از ستون سمت راست انتخاب کنید تا تایم‌لاین کامل یادداشت‌ها، اقدامات، بازخوردها، معاملات و تاریخچه پیامک‌های او را ببینید.</p>
      <button class="btn-primary" style="width:auto;padding:10px 22px;" onclick="openContactModal()">+ افزودن اولین مخاطب</button>
    </div>

    <div id="chatView" class="hidden" style="display:flex;flex-direction:column;height:100vh;">
      <div class="chat-head">
        <div class="chat-person">
          <button class="icon-btn back-mobile" onclick="backToList()">بازگشت</button>
          <div class="avatar" id="chatAvatar">م</div>
          <div style="min-width:0;">
            <h2 id="chatName">نام مخاطب</h2>
            <div class="sub" id="chatSub"></div>
          </div>
        </div>
        <div style="display:flex;gap:6px;">
          <button class="icon-btn" id="pinBtn" onclick="togglePin()" title="سنجاق">☆</button>
          <button class="icon-btn" onclick="openContactModal(activeContact)">ویرایش</button>
        </div>
      </div>
      <div class="privacy-bar">این تایم‌لاین کاملاً خصوصی است و مخاطب آن را نمی‌بیند؛ فقط پیام‌هایی که خودتان روی «پیامک» بزنید به اپ پیامک منتقل و سابقه آن ثبت می‌شود.</div>
      <div class="filter-bar" id="filterBar"></div>
      <div class="timeline" id="timeline"></div>
      <div class="composer">
        <div class="comp-types" id="compTypes"></div>
        <div class="comp-extras" id="compExtras"></div>
        <div class="comp-row">
          <textarea id="compText" placeholder="یادداشت خصوصی درباره این مخاطب..." onkeydown="if((event.ctrlKey||event.metaKey)&&event.key==='Enter'){saveEntry(false);}"></textarea>
          <button class="send-btn send-sms" onclick="saveEntry(true)" title="ثبت سابقه و باز کردن پیامک">ثبت و پیامک</button>
          <button class="send-btn send-private" onclick="saveEntry(false)">ثبت</button>
        </div>
      </div>
    </div>

    <div id="overviewView" class="overview-wrap hidden"></div>
  </main>
</div>

<div id="contactModal" class="modal-bg hidden" onclick="if(event.target===this)closeContactModal()">
  <div class="modal">
    <h3 id="modalTitle">مخاطب جدید</h3>
    <input type="hidden" id="cUuid">
    <div class="field"><label>نام و نام خانوادگی</label><input id="cName" required></div>
    <div class="field"><label>شماره موبایل / تلفن</label><input id="cPhone" dir="ltr" placeholder="09123456789"></div>
    <div class="field"><label>شرکت / سمت</label><input id="cCompany"></div>
    <div class="field"><label>برچسب‌ها (با ویرگول)</label><input id="cTags" placeholder="مشتری، VIP"></div>
    <div class="field"><label>یادداشت خلاصه</label><textarea id="cSummary" rows="2"></textarea></div>
    <div class="modal-actions">
      <button id="cDeleteBtn" class="icon-btn hidden" style="color:var(--danger);margin-left:auto;" onclick="deleteActiveContact()">حذف</button>
      <button class="icon-btn" onclick="closeContactModal()">انصراف</button>
      <button class="btn-primary" style="width:auto;padding:10px 20px;" onclick="saveContact()">ذخیره</button>
    </div>
  </div>
</div>

<script>
const API = 'api.php?action=';
const COLORS = ['#D99B00','#2163B8','#1E7E5F','#7A3EB1','#C85A32','#2B7A78','#B04269'];
const TYPE_LABELS = { note:'یادداشت', action:'اقدام', feedback:'بازخورد', deal:'معامله' };

let state = {
  token: localStorage.getItem('sarvak_token') || '',
  user: null,
  contacts: [],
  entries: [],
  activeUuid: null,
  mode: 'contacts',
  filter: 'all',
  compType: 'note',
  authTab: 'login',
  editingEntryUuid: null,
};

function esc(s) {
  return String(s ?? '').replace(/[&<>"']/g, m => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[m]));
}

function fmtDate(ms, withTime=true) {
  if (!ms) return '';
  try {
    const opts = { year:'numeric', month:'long', day:'numeric', calendar:'persian' };
    if (withTime) { opts.hour='2-digit'; opts.minute='2-digit'; }
    return new Intl.DateTimeFormat('fa-IR-u-ca-persian', opts).format(new Date(Number(ms)));
  } catch(e) {
    return new Date(Number(ms)).toLocaleString('fa-IR');
  }
}

function fmtMoney(n) {
  if (n === null || n === undefined || n === '') return '';
  return Number(n).toLocaleString('fa-IR') + ' تومان';
}

function initials(name) {
  const parts = String(name||'م').trim().split(/\s+/);
  return parts[0] ? parts[0][0] : 'م';
}

function toggleTheme() {
  const cur = document.documentElement.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
  document.documentElement.setAttribute('data-theme', cur);
  localStorage.setItem('sarvak_theme', cur);
}
if (localStorage.getItem('sarvak_theme') === 'dark') {
  document.documentElement.setAttribute('data-theme', 'dark');
}

async function api(action, opts = {}) {
  const headers = { 'Content-Type': 'application/json' };
  if (state.token) {
    headers['Authorization'] = 'Bearer ' + state.token;
    headers['X-Sarvak-Token'] = state.token;
  }
  const res = await fetch(API + action, {
    method: opts.method || 'GET',
    headers,
    body: opts.body ? JSON.stringify(opts.body) : undefined,
  });
  const data = await res.json().catch(() => ({ ok:false, error:'پاسخ نامعتبر از سرور' }));
  if (res.status === 401 && state.token) {
    state.token = '';
    localStorage.removeItem('sarvak_token');
    showAuth();
  }
  if (!res.ok || data.ok === false) {
    throw new Error(data.error || 'خطا در ارتباط با سرور');
  }
  return data;
}

function setAuthTab(tab) {
  state.authTab = tab;
  document.getElementById('tabLogin').classList.toggle('active', tab==='login');
  document.getElementById('tabReg').classList.toggle('active', tab==='register');
  document.getElementById('nameField').classList.toggle('hidden', tab!=='register');
  document.getElementById('authSubmit').textContent = tab==='register' ? 'ساخت حساب و ورود' : 'ورود به سروک';
  document.getElementById('authError').classList.add('hidden');
}

async function submitAuth(ev) {
  ev.preventDefault();
  const errEl = document.getElementById('authError');
  errEl.classList.add('hidden');
  try {
    const body = {
      email: document.getElementById('authEmail').value.trim(),
      password: document.getElementById('authPass').value,
      device_name: 'web',
    };
    if (state.authTab === 'register') {
      body.name = document.getElementById('authName').value.trim();
    }
    const data = await api(state.authTab, { method:'POST', body });
    state.token = data.token;
    state.user = data.user;
    localStorage.setItem('sarvak_token', data.token);
    bootApp();
  } catch (e) {
    errEl.textContent = e.message;
    errEl.classList.remove('hidden');
  }
}

async function logout() {
  try { await api('logout', { method:'POST' }); } catch(e) {}
  state.token = '';
  localStorage.removeItem('sarvak_token');
  showAuth();
}

function showAuth() {
  document.getElementById('authScreen').classList.remove('hidden');
  document.getElementById('appScreen').classList.add('hidden');
}

async function bootApp() {
  if (!state.token) return showAuth();
  try {
    const me = await api('me');
    state.user = me.user;
    document.getElementById('userLabel').textContent = me.user.name;
    document.getElementById('authScreen').classList.add('hidden');
    document.getElementById('appScreen').classList.remove('hidden');
    renderComposerTypes();
    await loadContacts();
  } catch (e) {
    showAuth();
  }
}

async function loadContacts() {
  const data = await api('contacts');
  state.contacts = data.contacts || [];
  renderContacts();
  if (state.activeUuid) {
    const found = state.contacts.find(c => c.uuid === state.activeUuid);
    if (found) renderChatHeader(found);
  }
}

function renderContacts() {
  const q = document.getElementById('searchInput').value.trim().toLowerCase();
  const list = document.getElementById('contactList');
  const filtered = state.contacts.filter(c => {
    if (!q) return true;
    return [c.name, c.phone, c.company, c.tags, c.summary_note, c.last_entry?.content].join(' ').toLowerCase().includes(q);
  });
  if (!filtered.length) {
    list.innerHTML = `<div class="empty" style="padding:28px 10px;"><p>مخاطبی پیدا نشد.</p></div>`;
    return;
  }
  list.innerHTML = filtered.map(c => {
    const color = COLORS[Math.abs(c.avatar_color||0) % COLORS.length];
    const last = c.last_entry;
    const prev = last ? `${TYPE_LABELS[last.type]||'یادداشت'}: ${last.content}` : (c.company || c.phone || 'بدون یادداشت');
    const time = last ? fmtDate(last.created_at, false) : '';
    return `<div class="contact-item ${c.uuid===state.activeUuid?'active':''}" onclick="openContact('${esc(c.uuid)}')">
      <div class="avatar" style="background:${color}">${esc(initials(c.name))}</div>
      <div class="c-meta">
        <div class="c-row">
          <div class="c-name">${c.is_pinned?'★ ':''}${esc(c.name)}</div>
          <div class="c-time">${esc(time)}</div>
        </div>
        <div class="c-row">
          <div class="c-prev">${esc(prev)}</div>
          ${c.open_actions>0?`<span class="badge-dot">${c.open_actions.toLocaleString('fa-IR')}</span>`:''}
        </div>
      </div>
    </div>`;
  }).join('');
}

function setMode(mode) {
  state.mode = mode;
  ['contacts','actions','deals','sms'].forEach(m => {
    document.getElementById('nav'+m[0].toUpperCase()+m.slice(1)).classList.toggle('active', m===mode);
  });
  if (mode === 'contacts') {
    document.getElementById('overviewView').classList.add('hidden');
    if (state.activeUuid) {
      document.getElementById('chatView').classList.remove('hidden');
      document.getElementById('emptyState').classList.add('hidden');
    } else {
      document.getElementById('chatView').classList.add('hidden');
      document.getElementById('emptyState').classList.remove('hidden');
    }
  } else {
    document.getElementById('chatView').classList.add('hidden');
    document.getElementById('emptyState').classList.add('hidden');
    document.getElementById('overviewView').classList.remove('hidden');
    document.getElementById('appScreen').classList.add('show-main');
    loadOverview(mode);
  }
}

async function loadOverview(tab) {
  const wrap = document.getElementById('overviewView');
  wrap.innerHTML = '<div class="empty"><p>در حال بارگذاری...</p></div>';
  const data = await api('overview&tab=' + encodeURIComponent(tab));
  const st = data.stats;
  const titles = { actions:'اقدامات و پیگیری‌ها', deals:'تاریخچه معاملات', sms:'سابقه پیامک‌های ارسال‌شده' };
  const itemsHtml = (data.items||[]).length ? data.items.map(it => `
    <div class="ov-item" onclick="setMode('contacts');openContact('${esc(it.contact_uuid)}')">
      <div style="min-width:0;flex:1;">
        <div style="display:flex;gap:6px;align-items:center;margin-bottom:5px;flex-wrap:wrap;">
          <strong>${esc(it.contact_name)}</strong>
          <span class="pill ${esc(it.type)}">${TYPE_LABELS[it.type]||'یادداشت'}</span>
          ${it.is_done?'<span class="pill feedback">انجام شد</span>':''}
          ${it.sent_via_sms?'<span class="pill sms">پیامک</span>':''}
        </div>
        <div style="font-size:13px;line-height:1.7;">${esc(it.content)}</div>
        ${it.amount?`<div class="b-amount">${fmtMoney(it.amount)}</div>`:''}
      </div>
      <div style="font-size:11px;color:var(--muted);white-space:nowrap;">${esc(fmtDate(it.created_at, false))}</div>
    </div>`).join('') : '<div class="empty"><p>موردی ثبت نشده است.</p></div>';

  wrap.innerHTML = `
    <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:14px;">
      <h2 style="margin:0;">${titles[tab]}</h2>
      <button class="icon-btn back-mobile" onclick="backToList()">بازگشت</button>
    </div>
    <div class="stats-grid">
      <div class="stat-card"><div class="stat-label">مخاطبان</div><div class="stat-val">${st.contacts.toLocaleString('fa-IR')}</div></div>
      <div class="stat-card"><div class="stat-label">اقدامات باز</div><div class="stat-val" style="color:var(--action)">${st.open_actions.toLocaleString('fa-IR')}</div></div>
      <div class="stat-card"><div class="stat-label">جمع معاملات</div><div class="stat-val" style="color:var(--deal);font-size:17px;">${fmtMoney(st.deals_total)}</div></div>
      <div class="stat-card"><div class="stat-label">پیامک‌های ثبت‌شده</div><div class="stat-val" style="color:var(--sms)">${st.sms_count.toLocaleString('fa-IR')}</div></div>
    </div>
    ${itemsHtml}
  `;
}

let activeContact = null;
async function openContact(uuid) {
  state.activeUuid = uuid;
  activeContact = state.contacts.find(c => c.uuid === uuid) || null;
  if (!activeContact) return;
  document.getElementById('emptyState').classList.add('hidden');
  document.getElementById('overviewView').classList.add('hidden');
  document.getElementById('chatView').classList.remove('hidden');
  document.getElementById('appScreen').classList.add('show-main');
  renderContacts();
  renderChatHeader(activeContact);
  renderFilterBar();
  const data = await api('entries&contact_uuid=' + encodeURIComponent(uuid));
  state.entries = data.entries || [];
  renderTimeline();
}

function backToList() {
  document.getElementById('appScreen').classList.remove('show-main');
}

function renderChatHeader(c) {
  activeContact = c;
  const av = document.getElementById('chatAvatar');
  av.textContent = initials(c.name);
  av.style.background = COLORS[Math.abs(c.avatar_color||0) % COLORS.length];
  document.getElementById('chatName').textContent = c.name;
  document.getElementById('chatSub').textContent = [c.phone, c.company, c.tags].filter(Boolean).join(' · ') || 'مخاطب سروک';
  document.getElementById('pinBtn').textContent = c.is_pinned ? '★' : '☆';
}

function renderFilterBar() {
  const filters = [['all','همه'],['note','یادداشت'],['action','اقدام'],['feedback','بازخورد'],['deal','معامله'],['sms','ارسال‌شده با پیامک']];
  document.getElementById('filterBar').innerHTML = filters.map(([k,v]) =>
    `<button class="chip ${state.filter===k?'active':''}" onclick="state.filter='${k}';renderFilterBar();renderTimeline();">${v}</button>`
  ).join('');
}

function renderTimeline() {
  const box = document.getElementById('timeline');
  const list = state.entries.filter(e => {
    if (state.filter === 'all') return true;
    if (state.filter === 'sms') return e.sent_via_sms && e.sms_status !== 'cancelled';
    return e.type === state.filter;
  });
  if (!list.length) {
    box.innerHTML = `<div class="empty"><h3>هنوز موردی ثبت نشده</h3><p>اولین یادداشت، اقدام، بازخورد یا معامله خود درباره ${esc(activeContact?.name||'این مخاطب')} را پایین بنویسید.</p></div>`;
    return;
  }
  let html = '';
  let lastDay = '';
  for (const e of list) {
    const day = fmtDate(e.created_at, false);
    if (day !== lastDay) {
      html += `<div class="date-sep">${esc(day)}</div>`;
      lastDay = day;
    }
    const smsHref = activeContact?.phone ? `sms:${encodeURIComponent(activeContact.phone)}?body=${encodeURIComponent(e.content)}` : '';
    const smsBadge = e.sent_via_sms && e.sms_status !== 'cancelled'
      ? `<span class="pill sms">✓ پیامک (${e.sms_status==='opened'?'بازشده':'ارسال‌شده'}) ${e.sms_sent_at ? '· '+esc(fmtDate(e.sms_sent_at)) : ''}</span>`
      : '';
    html += `<div class="bubble type-${esc(e.type)}">
      <div class="b-head">
        <span class="pill ${esc(e.type)}">${TYPE_LABELS[e.type]||'یادداشت'}</span>
        ${e.type==='action' ? `<button class="mini-btn" onclick="toggleDone('${esc(e.uuid)}', ${e.is_done?0:1})">${e.is_done?'✓ انجام‌شده':'○ انجام شود'}</button>` : ''}
        ${smsBadge}
      </div>
      <div class="b-body">${esc(e.content)}</div>
      ${e.amount ? `<div class="b-amount">مبلغ: ${fmtMoney(e.amount)}</div>` : ''}
      ${e.due_at ? `<div style="font-size:12px;color:var(--action);margin-top:6px;">موعد پیگیری: ${esc(fmtDate(e.due_at, false))}</div>` : ''}
      <div class="b-foot">
        <span>${esc(fmtDate(e.created_at))}</span>
        <div class="b-actions">
          ${smsHref ? `<a class="mini-btn sms" href="${smsHref}" onclick="markSms('${esc(e.uuid)}')">پیامک و ثبت</a>` : `<button class="mini-btn sms" onclick="markSms('${esc(e.uuid)}')">ثبت پیامک</button>`}
          <button class="mini-btn" onclick="copyEntry('${esc(e.uuid)}')">کپی</button>
          <button class="mini-btn del" onclick="deleteEntry('${esc(e.uuid)}')">حذف</button>
        </div>
      </div>
    </div>`;
  }
  box.innerHTML = html;
  box.scrollTop = box.scrollHeight;
}

function copyEntry(uuid) {
  const e = state.entries.find(x => x.uuid === uuid);
  if (!e || !navigator.clipboard) return;
  navigator.clipboard.writeText(e.content).catch(() => {});
}

function renderComposerTypes() {
  document.getElementById('compTypes').innerHTML = Object.entries(TYPE_LABELS).map(([k,v]) =>
    `<button class="${state.compType===k?'active':''}" onclick="state.compType='${k}';renderComposerTypes();">${v}</button>`
  ).join('');
  const ex = document.getElementById('compExtras');
  if (state.compType === 'deal') {
    ex.innerHTML = `<input id="compAmount" type="number" placeholder="مبلغ معامله (تومان)" dir="ltr">`;
  } else if (state.compType === 'action') {
    ex.innerHTML = `<input id="compDue" type="date" title="تاریخ پیگیری">`;
  } else {
    ex.innerHTML = '';
  }
}

async function saveEntry(alsoSms) {
  if (!activeContact) return;
  const text = document.getElementById('compText').value.trim();
  if (!text) return;
  const amountEl = document.getElementById('compAmount');
  const dueEl = document.getElementById('compDue');
  const payload = {
    contact_uuid: activeContact.uuid,
    type: state.compType,
    content: text,
    amount: amountEl && amountEl.value ? Number(amountEl.value) : null,
    due_at: dueEl && dueEl.value ? new Date(dueEl.value).getTime() : null,
    sent_via_sms: alsoSms,
    sms_status: alsoSms ? 'sent' : 'none',
    sms_sent_at: alsoSms ? Date.now() : null,
    sms_phone: alsoSms ? (activeContact.phone || null) : null,
  };
  const data = await api('entry_save', { method:'POST', body: payload });
  document.getElementById('compText').value = '';
  if (amountEl) amountEl.value = '';
  if (dueEl) dueEl.value = '';
  state.entries.push(data.entry);
  renderTimeline();
  loadContacts();
  if (alsoSms && activeContact.phone) {
    window.location.href = `sms:${encodeURIComponent(activeContact.phone)}?body=${encodeURIComponent(text)}`;
  }
}

async function toggleDone(uuid, done) {
  const e = state.entries.find(x => x.uuid === uuid);
  if (!e) return;
  e.is_done = !!done;
  await api('entry_save', { method:'POST', body: e });
  renderTimeline();
  loadContacts();
}

async function markSms(uuid) {
  const data = await api('entry_sms', {
    method:'POST',
    body: { uuid, sms_status:'sent', sms_phone: activeContact?.phone || '' }
  });
  const idx = state.entries.findIndex(x => x.uuid === uuid);
  if (idx >= 0 && data.entry) state.entries[idx] = data.entry;
  renderTimeline();
}

async function deleteEntry(uuid) {
  if (!confirm('این مورد حذف شود؟')) return;
  await api('entry_delete', { method:'POST', body:{ uuid } });
  state.entries = state.entries.filter(x => x.uuid !== uuid);
  renderTimeline();
  loadContacts();
}

async function togglePin() {
  if (!activeContact) return;
  activeContact.is_pinned = !activeContact.is_pinned;
  await api('contact_save', { method:'POST', body: activeContact });
  renderChatHeader(activeContact);
  loadContacts();
}

function openContactModal(c = null) {
  document.getElementById('contactModal').classList.remove('hidden');
  document.getElementById('modalTitle').textContent = c ? 'ویرایش مخاطب' : 'مخاطب جدید';
  document.getElementById('cUuid').value = c?.uuid || '';
  document.getElementById('cName').value = c?.name || '';
  document.getElementById('cPhone').value = c?.phone || '';
  document.getElementById('cCompany').value = c?.company || '';
  document.getElementById('cTags').value = c?.tags || '';
  document.getElementById('cSummary').value = c?.summary_note || '';
  document.getElementById('cDeleteBtn').classList.toggle('hidden', !c);
}

function closeContactModal() {
  document.getElementById('contactModal').classList.add('hidden');
}

async function saveContact() {
  const name = document.getElementById('cName').value.trim();
  if (!name) return alert('نام مخاطب الزامی است.');
  const payload = {
    uuid: document.getElementById('cUuid').value || undefined,
    name,
    phone: document.getElementById('cPhone').value.trim(),
    company: document.getElementById('cCompany').value.trim(),
    tags: document.getElementById('cTags').value.trim(),
    summary_note: document.getElementById('cSummary').value.trim(),
    is_pinned: activeContact && activeContact.uuid === document.getElementById('cUuid').value ? activeContact.is_pinned : false,
    avatar_color: Math.floor(Math.random() * COLORS.length),
  };
  const data = await api('contact_save', { method:'POST', body: payload });
  closeContactModal();
  await loadContacts();
  if (data.contact) openContact(data.contact.uuid);
}

async function deleteActiveContact() {
  const uuid = document.getElementById('cUuid').value;
  if (!uuid || !confirm('مخاطب و تمام یادداشت‌هایش حذف شوند؟')) return;
  await api('contact_delete', { method:'POST', body:{ uuid } });
  closeContactModal();
  state.activeUuid = null;
  activeContact = null;
  document.getElementById('chatView').classList.add('hidden');
  document.getElementById('emptyState').classList.remove('hidden');
  loadContacts();
}

async function exportBackup() {
  const data = await api('export');
  const blob = new Blob([JSON.stringify(data, null, 2)], { type:'application/json;charset=utf-8' });
  const a = document.createElement('a');
  a.href = URL.createObjectURL(blob);
  a.download = 'sarvak-backup.json';
  a.click();
}

bootApp();
</script>
</body>
</html>
