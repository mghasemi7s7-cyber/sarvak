<?php
/**
 * پنل وب فارسی سروک نسخه ۲.۰ — طراحی منطبق با Apple Notes (iOS 17/18) + تایم‌لاین خصوصی، ویس، عکس و ایمپورت از سایت اپل
 */
declare(strict_types=1);
?><!DOCTYPE html>
<html lang="fa" dir="rtl">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>سروک — نوت و تایم‌لاین خصوصی مخاطبان</title>
<style>
@font-face{font-family:'Vazirmatn';src:url('assets/fonts/Vazirmatn-Regular.woff2') format('woff2');font-weight:400;font-display:swap;}
@font-face{font-family:'Vazirmatn';src:url('assets/fonts/Vazirmatn-Medium.woff2') format('woff2');font-weight:500;font-display:swap;}
@font-face{font-family:'Vazirmatn';src:url('assets/fonts/Vazirmatn-Bold.woff2') format('woff2');font-weight:700;font-display:swap;}

:root {
  --bg: #F2F2F7;
  --surface: #FFFFFF;
  --surface-2: #E5E5EA;
  --sep: rgba(60, 60, 67, 0.16);
  --text: #000000;
  --muted: #8E8E93;
  --accent: #D49B00;
  --accent-soft: rgba(212, 155, 0, 0.14);
  --blue: #007AFF;
  --green: #34C759;
  --purple: #AF52DE;
  --red: #FF3B30;
  --shadow: 0 2px 12px rgba(0,0,0,0.05);
}
[data-theme="dark"] {
  --bg: #000000;
  --surface: #1C1C1E;
  --surface-2: #2C2C2E;
  --sep: rgba(84, 84, 88, 0.48);
  --text: #FFFFFF;
  --muted: #8E8E93;
  --accent: #FFD60A;
  --accent-soft: rgba(255, 214, 10, 0.16);
  --blue: #0A84FF;
  --green: #30D158;
  --purple: #BF5AF2;
  --red: #FF453A;
  --shadow: 0 6px 24px rgba(0,0,0,0.45);
}

*{box-sizing:border-box;font-family:'Vazirmatn',-apple-system,BlinkMacSystemFont,Tahoma,sans-serif;}
html,body{margin:0;height:100%;background:var(--bg);color:var(--text);}
button,input,textarea{font-family:inherit;color:inherit;}
button{cursor:pointer;transition:transform .12s cubic-bezier(.25,.8,.25,1),opacity .12s;}
button:active{transform:scale(0.96);}

/* Auth */
.auth-wrap{min-height:100vh;display:flex;align-items:center;justify-content:center;padding:20px;}
.auth-card{background:var(--surface);border-radius:16px;padding:28px;width:100%;max-width:400px;box-shadow:var(--shadow);}
.ios-brand{display:flex;align-items:center;gap:12px;margin-bottom:8px;}
.ios-icon{width:46px;height:46px;border-radius:12px;background:linear-gradient(180deg,#FFE066 0%,#E5A800 100%);display:flex;align-items:center;justify-content:center;color:#fff;font-size:22px;font-weight:700;box-shadow:0 4px 12px rgba(212,155,0,.3);}
.auth-sub{color:var(--muted);font-size:13px;line-height:1.7;margin:0 0 18px;}
.seg{display:flex;background:var(--surface-2);padding:3px;border-radius:10px;margin-bottom:14px;}
.seg button{flex:1;border:none;background:transparent;padding:7px;border-radius:8px;font-size:13px;font-weight:500;}
.seg button.active{background:var(--surface);font-weight:700;box-shadow:0 1px 4px rgba(0,0,0,0.08);}
.field{margin-bottom:10px;}
.field label{display:block;font-size:12px;color:var(--muted);margin-bottom:4px;}
.field input,.field textarea{width:100%;padding:10px 12px;border:0.5px solid var(--sep);border-radius:10px;background:var(--bg);font-size:14px;outline:none;}
.btn-accent{width:100%;border:none;border-radius:12px;background:var(--accent);color:#000;padding:12px;font-size:14px;font-weight:700;}
[data-theme="light"] .btn-accent, :root:not([data-theme="dark"]) .btn-accent{color:#fff;}
.alert{padding:10px 12px;border-radius:10px;font-size:13px;margin-bottom:12px;background:rgba(255,59,48,.1);color:var(--red);}

/* Main Apple Notes Layout */
.app{display:grid;grid-template-columns:340px 1fr;height:100vh;overflow:hidden;}
.sidebar{background:var(--bg);border-left:0.5px solid var(--sep);display:flex;flex-direction:column;height:100vh;}
.sb-top{padding:14px 16px 8px;display:flex;align-items:center;justify-content:space-between;}
.sb-top h1{margin:0;font-size:28px;font-weight:700;letter-spacing:-0.5px;}
.ios-link{border:none;background:transparent;color:var(--accent);font-size:14px;font-weight:500;padding:4px 6px;}
.search-wrap{padding:0 16px 10px;}
.search{width:100%;border:none;background:var(--surface-2);border-radius:10px;padding:8px 12px;font-size:14px;outline:none;}
.smart-grid{display:grid;grid-template-columns:1fr 1fr;gap:8px;padding:0 16px 12px;}
.smart-card{background:var(--surface);border-radius:12px;padding:10px 12px;cursor:pointer;display:flex;flex-direction:column;gap:4px;border:1.5px solid transparent;transition:border-color .15s,transform .12s;}
.smart-card.active{border-color:var(--accent);}
.smart-card .row{display:flex;align-items:center;justify-content:space-between;}
.smart-dot{width:26px;height:26px;border-radius:50%;display:flex;align-items:center;justify-content:center;color:#fff;font-size:13px;font-weight:700;}
.smart-num{font-size:20px;font-weight:700;}
.smart-lbl{font-size:12px;color:var(--muted);font-weight:500;}
.sb-scroll{flex:1;overflow-y:auto;padding:0 16px 14px;}
.group-title{font-size:12px;font-weight:700;color:var(--muted);padding:6px 4px;}
.group-box{background:var(--surface);border-radius:12px;overflow:hidden;margin-bottom:14px;}
.contact-row{display:flex;align-items:center;gap:10px;padding:11px 12px;cursor:pointer;position:relative;transition:background .12s;}
.contact-row:not(:last-child)::after{content:'';position:absolute;bottom:0;right:60px;left:0;height:0.5px;background:var(--sep);}
.contact-row:hover{background:var(--accent-soft);}
.contact-row.active{background:var(--accent-soft);}
.avatar{width:38px;height:38px;border-radius:50%;display:flex;align-items:center;justify-content:center;color:#fff;font-weight:700;font-size:15px;flex-shrink:0;}
.c-meta{flex:1;min-width:0;}
.c-top{display:flex;justify-content:space-between;align-items:center;gap:6px;}
.c-name{font-size:15px;font-weight:700;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;}
.c-date{font-size:12px;color:var(--muted);}
.c-prev{font-size:13px;color:var(--muted);white-space:nowrap;overflow:hidden;text-overflow:ellipsis;margin-top:2px;}
.sb-foot{padding:10px 16px;border-top:0.5px solid var(--sep);background:var(--surface);display:flex;justify-content:space-between;align-items:center;font-size:12px;}

/* Right Note / Timeline Pane */
.main{display:flex;flex-direction:column;height:100vh;background:var(--surface);}
.note-bar{padding:10px 18px;border-bottom:0.5px solid var(--sep);display:flex;align-items:center;justify-content:space-between;gap:10px;background:var(--surface);}
.note-person{display:flex;align-items:center;gap:10px;min-width:0;}
.note-person h2{margin:0;font-size:17px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;}
.note-person .sub{font-size:12px;color:var(--muted);}
.privacy-strip{background:var(--accent-soft);padding:6px 14px;font-size:12px;text-align:center;color:var(--text);}
.timeline{flex:1;overflow-y:auto;padding:14px 22px 24px;display:flex;flex-direction:column;gap:10px;background:var(--surface);}
.date-hdr{align-self:center;font-size:12px;font-weight:700;color:var(--muted);margin:10px 0 4px;}
.note-entry{border-radius:14px;background:var(--bg);padding:12px 14px;max-width:760px;animation:fadeSlide .2s ease;}
@keyframes fadeSlide{from{opacity:0;transform:translateY(6px);}to{opacity:1;transform:none;}}
.e-head{display:flex;align-items:center;gap:8px;margin-bottom:6px;flex-wrap:wrap;}
.pill{font-size:11px;padding:2px 8px;border-radius:99px;font-weight:700;}
.pill.note{background:var(--accent-soft);color:var(--accent);}
.pill.action{background:rgba(0,122,255,.14);color:var(--blue);}
.pill.feedback{background:rgba(52,199,89,.15);color:var(--green);}
.pill.deal{background:rgba(175,82,222,.15);color:var(--purple);}
.pill.sms{background:rgba(52,199,89,.16);color:var(--green);}
.e-body{font-size:15px;line-height:1.85;white-space:pre-wrap;word-break:break-word;}
.e-img{margin-top:8px;max-width:340px;width:100%;border-radius:12px;cursor:zoom-in;display:block;border:0.5px solid var(--sep);}
.e-audio{margin-top:8px;width:100%;max-width:340px;height:38px;}
.e-foot{margin-top:8px;display:flex;justify-content:space-between;align-items:center;gap:10px;font-size:11px;color:var(--muted);}
.mini-act{border:none;background:var(--surface);border-radius:8px;padding:4px 9px;font-size:11px;color:var(--text);text-decoration:none;}
.mini-act.sms{color:var(--green);}
.mini-act.del{color:var(--red);}

/* Apple Notes Bottom Toolbar Composer */
.composer{border-top:0.5px solid var(--sep);background:var(--bg);padding:10px 16px 12px;}
.comp-row-top{display:flex;gap:6px;margin-bottom:8px;flex-wrap:wrap;align-items:center;}
.tag-btn{border:none;background:var(--surface);border-radius:99px;padding:5px 11px;font-size:12px;color:var(--muted);}
.tag-btn.active{background:var(--accent);color:#fff;font-weight:700;}
[data-theme="dark"] .tag-btn.active{color:#000;}
.comp-input-row{display:flex;gap:8px;align-items:flex-end;}
.comp-input-row textarea{flex:1;min-height:42px;max-height:140px;border:none;border-radius:14px;background:var(--surface);padding:10px 13px;font-size:14px;outline:none;resize:vertical;}
.tool-btn{border:none;background:var(--surface);border-radius:12px;width:40px;height:40px;font-size:17px;display:flex;align-items:center;justify-content:center;color:var(--accent);}
.tool-btn.rec{background:var(--red);color:#fff;animation:pulse 1s infinite;}
@keyframes pulse{0%,100%{opacity:1;}50%{opacity:.6;}}
.send-btn{border:none;border-radius:12px;height:40px;padding:0 14px;font-weight:700;font-size:13px;}
.send-priv{background:var(--accent);color:#fff;}
[data-theme="dark"] .send-priv{color:#000;}
.send-sms{background:var(--green);color:#fff;}

/* Modal & Lightbox */
.modal-bg{position:fixed;inset:0;background:rgba(0,0,0,.45);display:flex;align-items:center;justify-content:center;z-index:60;padding:16px;}
.modal{background:var(--surface);border-radius:18px;padding:22px;width:100%;max-width:480px;max-height:90vh;overflow-y:auto;box-shadow:var(--shadow);}
.lightbox{position:fixed;inset:0;background:rgba(0,0,0,.92);display:flex;align-items:center;justify-content:center;z-index:90;padding:18px;cursor:zoom-out;}
.lightbox img{max-width:100%;max-height:100%;border-radius:12px;}
.empty{margin:auto;text-align:center;color:var(--muted);max-width:360px;padding:24px;}
.ov-wrap{flex:1;overflow-y:auto;padding:20px;background:var(--bg);}
.ov-card{background:var(--surface);border-radius:12px;padding:13px 15px;margin-bottom:8px;cursor:pointer;}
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
    <div class="ios-brand">
      <div class="ios-icon">س</div>
      <h1 style="margin:0;font-size:26px;">سروک</h1>
    </div>
    <p class="auth-sub">هم‌سبک Apple Notes با تایم‌لاین خصوصی مخاطبان، ویس، عکس، پیامک و ایمپورت یادداشت‌های اپل.</p>
    <div class="seg">
      <button id="tabLogin" class="active" onclick="setAuthTab('login')">ورود</button>
      <button id="tabReg" onclick="setAuthTab('register')">ساخت حساب</button>
    </div>
    <div id="authError" class="alert hidden"></div>
    <form onsubmit="submitAuth(event)">
      <div id="nameField" class="field hidden"><label>نام</label><input id="authName" type="text"></div>
      <div class="field"><label>ایمیل</label><input id="authEmail" type="email" dir="ltr" required></div>
      <div class="field"><label>رمز عبور</label><input id="authPass" type="password" dir="ltr" minlength="6" required></div>
      <button class="btn-accent" id="authSubmit" type="submit">ورود</button>
    </form>
  </div>
</div>

<div id="appScreen" class="app hidden">
  <aside class="sidebar">
    <div class="sb-top">
      <h1>سروک</h1>
      <div>
        <button class="ios-link" onclick="openImportModal()" title="ایمپورت از سایت اپل">ایمپورت اپل</button>
        <button class="ios-link" onclick="toggleTheme()" title="تم">◐</button>
        <button class="ios-link" onclick="openContactModal()" title="مخاطب جدید">+</button>
      </div>
    </div>
    <div class="search-wrap">
      <input id="searchInput" class="search" placeholder="جستجو..." oninput="renderContacts()">
    </div>
    <div class="smart-grid" id="smartGrid"></div>
    <div class="sb-scroll" id="contactList"></div>
    <div class="sb-foot">
      <span id="userLabel" style="color:var(--muted);">کاربر</span>
      <div>
        <button class="ios-link" onclick="exportBackup()">بکاپ</button>
        <button class="ios-link" style="color:var(--red);" onclick="logout()">خروج</button>
      </div>
    </div>
  </aside>

  <main class="main">
    <div id="emptyState" class="empty">
      <h3>یک مخاطب یا یادداشت انتخاب کنید</h3>
      <p>می‌توانید یادداشت متنی، چک‌لیست، معامله، بازخورد، ویس یا عکس ثبت کنید و در صورت نیاز با یک کلیک در پیامک ارسال نمایید.</p>
      <button class="btn-accent" style="width:auto;padding:10px 22px;" onclick="openImportModal()">ایمپورت یادداشت‌های اپل</button>
    </div>

    <div id="chatView" class="hidden" style="display:flex;flex-direction:column;height:100vh;">
      <div class="note-bar">
        <div class="note-person">
          <button class="ios-link back-mobile" onclick="backToList()">‹ مخاطبان</button>
          <div class="avatar" id="chatAvatar">م</div>
          <div style="min-width:0;">
            <h2 id="chatName">نام</h2>
            <div class="sub" id="chatSub"></div>
          </div>
        </div>
        <div>
          <button class="ios-link" id="pinBtn" onclick="togglePin()">☆</button>
          <button class="ios-link" onclick="openContactModal(activeContact)">ویرایش</button>
        </div>
      </div>
      <div class="privacy-strip">🔒 خصوصی — مخاطب هیچ‌کدام از این یادداشت‌ها را نمی‌بیند مگر خودتان با دکمه «پیامک» بفرستید.</div>
      <div class="timeline" id="timeline"></div>
      <div class="composer">
        <div class="comp-row-top" id="compTypes"></div>
        <div id="compExtras" style="margin-bottom:6px;"></div>
        <div class="comp-input-row">
          <button class="tool-btn" onclick="document.getElementById('photoInput').click()" title="افزودن عکس">📷</button>
          <input type="file" id="photoInput" accept="image/*" class="hidden" onchange="uploadSelectedMedia(this, 'image')">
          <button class="tool-btn" id="recBtn" onclick="toggleVoiceRec()" title="ضبط ویس">🎙</button>
          <textarea id="compText" placeholder="یادداشت جدید..."></textarea>
          <button class="send-btn send-sms" onclick="saveEntry(true)" title="ثبت و باز کردن پیامک">پیامک</button>
          <button class="send-btn send-priv" onclick="saveEntry(false)">ثبت</button>
        </div>
      </div>
    </div>

    <div id="overviewView" class="ov-wrap hidden"></div>
  </main>
</div>

<div id="contactModal" class="modal-bg hidden" onclick="if(event.target===this)closeContactModal()">
  <div class="modal">
    <h3 id="modalTitle" style="margin:0 0 12px;">مخاطب جدید</h3>
    <input type="hidden" id="cUuid">
    <div class="field"><label>نام</label><input id="cName"></div>
    <div class="field"><label>شماره موبایل</label><input id="cPhone" dir="ltr" placeholder="09123456789"></div>
    <div class="field"><label>شرکت / سمت</label><input id="cCompany"></div>
    <div class="field"><label>برچسب‌ها</label><input id="cTags"></div>
    <div class="field"><label>خلاصه خصوصی</label><textarea id="cSummary" rows="2"></textarea></div>
    <div style="display:flex;gap:8px;justify-content:flex-end;margin-top:12px;">
      <button id="cDeleteBtn" class="ios-link hidden" style="color:var(--red);margin-left:auto;" onclick="deleteActiveContact()">حذف</button>
      <button class="ios-link" onclick="closeContactModal()">انصراف</button>
      <button class="btn-accent" style="width:auto;padding:9px 20px;" onclick="saveContact()">ذخیره</button>
    </div>
  </div>
</div>

<div id="importModal" class="modal-bg hidden" onclick="if(event.target===this)closeImportModal()">
  <div class="modal">
    <h3 style="margin:0 0 8px;">ایمپورت یادداشت‌ها (Apple Notes / Google Keep)</h3>
    <div class="field">
      <label>منبع یادداشت‌ها</label>
      <select id="importSource" style="width:100%;padding:10px;border:0.5px solid var(--sep);border-radius:10px;background:var(--bg);font-size:14px;">
        <option value="apple">Apple Notes (privacy.apple.com / icloud.com)</option>
        <option value="google">Google Keep — گوگل نوت (takeout.google.com / keep.google.com)</option>
      </select>
    </div>
    <p style="font-size:13px;line-height:1.8;color:var(--muted);margin:0 0 12px;">
      <b>اپل:</b> از <a href="https://privacy.apple.com" target="_blank" style="color:var(--accent);">privacy.apple.com</a> فایل ZIP بگیرید یا از <a href="https://www.icloud.com/notes" target="_blank" style="color:var(--accent);">icloud.com/notes</a> کپی کنید.
      <br><b>گوگل کیپ:</b> از <a href="https://takeout.google.com" target="_blank" style="color:var(--accent);">takeout.google.com</a> فقط گزینه <b>Keep</b> را خروجی ZIP بگیرید (پشتیبانی از JSON، چک‌لیست، برچسب، تاریخ، عکس و ویس).
    </p>
    <div class="field">
      <label>آپلود فایل ZIP / JSON / HTML / TXT / MD</label>
      <input type="file" id="appleFile" accept=".zip,.json,.html,.htm,.txt,.md">
    </div>
    <div class="field">
      <label>یا Paste سریع متن (با --- یادداشت‌ها را جدا کنید)</label>
      <textarea id="applePaste" rows="4" placeholder="متن یادداشت‌ها را این‌جا Paste کنید..."></textarea>
    </div>
    <div id="importStatus" style="font-size:13px;margin-bottom:8px;"></div>
    <div style="display:flex;gap:8px;justify-content:flex-end;">
      <button class="ios-link" onclick="closeImportModal()">بستن</button>
      <button class="btn-accent" style="width:auto;padding:9px 20px;" onclick="runAppleImport()">شروع ایمپورت</button>
    </div>
  </div>
</div>

<div id="lightbox" class="lightbox hidden" onclick="this.classList.add('hidden')">
  <img id="lightboxImg" src="">
</div>

<script>
const API = 'api.php?action=';
const COLORS = ['#D49B00','#007AFF','#34C759','#AF52DE','#FF9500','#5AC8FA','#FF2D55'];
const TYPE_LABELS = { note:'یادداشت', action:'اقدام', feedback:'بازخورد', deal:'معامله', okr:'OKR' };

let state = {
  token: localStorage.getItem('sarvak_token') || '',
  contacts: [],
  stats: { contacts:0, open_actions:0, deals_count:0, deals_total:0, sms_count:0, media_count:0 },
  entries: [],
  activeUuid: null,
  mode: 'contacts',
  compType: 'note',
  authTab: 'login',
  recorder: null,
  recChunks: [],
  recStart: 0,
};
let activeContact = null;

function esc(s){ return String(s??'').replace(/[&<>"']/g,m=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[m])); }
function fmtDate(ms, withTime=true){
  if(!ms) return '';
  try {
    const o = { year:'numeric', month:'short', day:'numeric', calendar:'persian' };
    if(withTime){ o.hour='2-digit'; o.minute='2-digit'; }
    return new Intl.DateTimeFormat('fa-IR-u-ca-persian', o).format(new Date(Number(ms)));
  } catch(e){ return new Date(Number(ms)).toLocaleDateString('fa-IR'); }
}
function fmtMoney(n){ return n!=null && n!=='' ? Number(n).toLocaleString('fa-IR')+' تومان' : ''; }
function mediaUrl(uuid){ return `${API}media&uuid=${encodeURIComponent(uuid)}&token=${encodeURIComponent(state.token)}`; }
function toggleTheme(){
  const next = document.documentElement.getAttribute('data-theme')==='dark' ? 'light' : 'dark';
  document.documentElement.setAttribute('data-theme', next);
  localStorage.setItem('sarvak_theme', next);
}
if(localStorage.getItem('sarvak_theme')==='dark') document.documentElement.setAttribute('data-theme','dark');

async function api(action, opts={}){
  const headers = opts.isForm ? {} : { 'Content-Type':'application/json' };
  if(state.token){ headers['Authorization']='Bearer '+state.token; headers['X-Sarvak-Token']=state.token; }
  const res = await fetch(API+action, {
    method: opts.method||'GET',
    headers,
    body: opts.isForm ? opts.body : (opts.body ? JSON.stringify(opts.body) : undefined)
  });
  const data = await res.json().catch(()=>({ok:false,error:'پاسخ نامعتبر'}));
  if(res.status===401 && state.token){ state.token=''; localStorage.removeItem('sarvak_token'); showAuth(); }
  if(!res.ok || data.ok===false) throw new Error(data.error||'خطا');
  return data;
}

function setAuthTab(t){
  state.authTab=t;
  document.getElementById('tabLogin').classList.toggle('active', t==='login');
  document.getElementById('tabReg').classList.toggle('active', t==='register');
  document.getElementById('nameField').classList.toggle('hidden', t!=='register');
  document.getElementById('authSubmit').textContent = t==='register'?'ساخت حساب':'ورود';
}
async function submitAuth(ev){
  ev.preventDefault();
  const err=document.getElementById('authError'); err.classList.add('hidden');
  try {
    const body={ email:authEmail.value.trim(), password:authPass.value, device_name:'web' };
    if(state.authTab==='register') body.name=authName.value.trim();
    const data=await api(state.authTab,{method:'POST',body});
    state.token=data.token; localStorage.setItem('sarvak_token',data.token);
    bootApp();
  } catch(e){ err.textContent=e.message; err.classList.remove('hidden'); }
}
async function logout(){ try{await api('logout',{method:'POST'});}catch(e){} state.token=''; localStorage.removeItem('sarvak_token'); showAuth(); }
function showAuth(){ authScreen.classList.remove('hidden'); appScreen.classList.add('hidden'); }

async function bootApp(){
  if(!state.token) return showAuth();
  try {
    const me=await api('me');
    userLabel.textContent=me.user.name;
    authScreen.classList.add('hidden');
    appScreen.classList.remove('hidden');
    renderComposerTypes();
    await loadContacts();
  } catch(e){ showAuth(); }
}

async function loadContacts(){
  const data=await api('contacts');
  state.contacts=data.contacts||[];
  state.stats=data.stats||state.stats;
  renderSmartGrid();
  renderContacts();
  if(state.activeUuid){
    const f=state.contacts.find(c=>c.uuid===state.activeUuid);
    if(f) renderChatHeader(f);
  }
}

function renderSmartGrid(){
  const st=state.stats;
  const items=[
    ['contacts','همه مخاطبان',st.contacts,'#D49B00','●'],
    ['actions','اقدامات باز',st.open_actions,'#007AFF','✓'],
    ['deals','معاملات',st.deals_count,'#AF52DE','◈'],
    ['media','عکس و ویس',st.media_count||0,'#FF9500','♫'],
  ];
  smartGrid.innerHTML=items.map(([k,l,n,c,ic])=>`
    <div class="smart-card ${state.mode===k?'active':''}" onclick="setMode('${k}')">
      <div class="row">
        <div class="smart-dot" style="background:${c}">${ic}</div>
        <div class="smart-num">${Number(n||0).toLocaleString('fa-IR')}</div>
      </div>
      <div class="smart-lbl">${l}</div>
    </div>`).join('');
}

function renderContacts(){
  const q=searchInput.value.trim().toLowerCase();
  const filtered=state.contacts.filter(c=>{
    if(!q) return true;
    return [c.name,c.phone,c.company,c.tags,c.last_entry?.content].join(' ').toLowerCase().includes(q);
  });
  const pinned=filtered.filter(c=>c.is_pinned);
  const regular=filtered.filter(c=>!c.is_pinned);
  const renderGroup=(title,arr)=>!arr.length?'':`<div class="group-title">${title}</div><div class="group-box">`+
    arr.map(c=>{
      const col=COLORS[Math.abs(c.avatar_color||0)%COLORS.length];
      const last=c.last_entry;
      let prev=c.company||c.phone||'بدون یادداشت';
      if(last){
        if(last.media_type==='audio') prev='🎙 یادداشت صوتی';
        else if(last.media_type==='image') prev='📷 تصویر: '+(last.content||'');
        else prev=(TYPE_LABELS[last.type]||'یادداشت')+': '+last.content;
      }
      return `<div class="contact-row ${c.uuid===state.activeUuid?'active':''}" onclick="openContact('${esc(c.uuid)}')">
        <div class="avatar" style="background:${col}">${esc((c.name||'م').trim()[0]||'م')}</div>
        <div class="c-meta">
          <div class="c-top"><div class="c-name">${esc(c.name)}</div><div class="c-date">${last?esc(fmtDate(last.created_at,false)):''}</div></div>
          <div class="c-prev">${esc(prev)}</div>
        </div>
      </div>`;
    }).join('')+`</div>`;
  contactList.innerHTML=(pinned.length||regular.length)
    ? renderGroup('سنجاق‌شده‌ها',pinned)+renderGroup('همه مخاطبان',regular)
    : `<div class="empty"><p>مخاطبی پیدا نشد.</p></div>`;
}

function setMode(m){
  state.mode=m; renderSmartGrid();
  if(m==='contacts'){
    overviewView.classList.add('hidden');
    if(state.activeUuid){ chatView.classList.remove('hidden'); emptyState.classList.add('hidden'); }
    else { chatView.classList.add('hidden'); emptyState.classList.remove('hidden'); }
  } else {
    chatView.classList.add('hidden'); emptyState.classList.add('hidden');
    overviewView.classList.remove('hidden');
    appScreen.classList.add('show-main');
    loadOverview(m);
  }
}

async function loadOverview(tab){
  const data=await api('overview&tab='+encodeURIComponent(tab));
  const titles={actions:'اقدامات باز و پیگیری‌ها',deals:'معاملات و قراردادها',sms:'پیامک‌های ثبت‌شده',media:'عکس‌ها و ویس‌ها'};
  overviewView.innerHTML=`<div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px;">
    <h2 style="margin:0;">${titles[tab]||''}</h2>
    <button class="ios-link back-mobile" onclick="backToList()">‹ بازگشت</button>
  </div>` + ((data.items||[]).length ? data.items.map(it=>`
    <div class="ov-card" onclick="setMode('contacts');openContact('${esc(it.contact_uuid)}')">
      <div style="display:flex;gap:6px;align-items:center;margin-bottom:4px;">
        <strong>${esc(it.contact_name)}</strong>
        <span class="pill ${esc(it.type)}">${TYPE_LABELS[it.type]}</span>
        ${it.media_type==='audio'?'<span class="pill action">🎙 ویس</span>':''}
        ${it.media_type==='image'?'<span class="pill feedback">📷 عکس</span>':''}
      </div>
      <div style="font-size:14px;">${esc(it.content)}</div>
      ${it.amount?`<div style="font-size:12px;color:var(--purple);margin-top:4px;font-weight:700;">${fmtMoney(it.amount)}</div>`:''}
    </div>`).join('') : '<div class="empty"><p>موردی ثبت نشده است.</p></div>');
}

async function openContact(uuid){
  state.activeUuid=uuid;
  activeContact=state.contacts.find(c=>c.uuid===uuid)||null;
  if(!activeContact) return;
  emptyState.classList.add('hidden'); overviewView.classList.add('hidden');
  chatView.classList.remove('hidden'); appScreen.classList.add('show-main');
  renderContacts(); renderChatHeader(activeContact);
  const data=await api('entries&contact_uuid='+encodeURIComponent(uuid));
  state.entries=data.entries||[];
  renderTimeline();
}
function backToList(){ appScreen.classList.remove('show-main'); }
function renderChatHeader(c){
  activeContact=c;
  chatAvatar.textContent=(c.name||'م').trim()[0]||'م';
  chatAvatar.style.background=COLORS[Math.abs(c.avatar_color||0)%COLORS.length];
  chatName.textContent=c.name;
  chatSub.textContent=[c.phone,c.company,c.tags].filter(Boolean).join(' · ')||'مخاطب سروک';
  pinBtn.textContent=c.is_pinned?'★':'☆';
}

function renderTimeline(){
  let html='', lastDay='';
  for(const e of state.entries){
    const day=fmtDate(e.created_at,false);
    if(day!==lastDay){ html+=`<div class="date-hdr">${esc(day)}</div>`; lastDay=day; }
    let mediaHtml='';
    if(e.media_uuid && e.media_type==='image'){
      const url=mediaUrl(e.media_uuid);
      mediaHtml=`<img class="e-img" src="${url}" onclick="lightboxImg.src='${url}';lightbox.classList.remove('hidden')">`;
    } else if(e.media_uuid && e.media_type==='audio'){
      const url=mediaUrl(e.media_uuid);
      mediaHtml=`<audio class="e-audio" controls src="${url}"></audio>`;
    }
    const smsHref=activeContact?.phone ? `sms:${encodeURIComponent(activeContact.phone)}?body=${encodeURIComponent(e.content)}` : '';
    html+=`<div class="note-entry">
      <div class="e-head">
        <span class="pill ${esc(e.type)}">${TYPE_LABELS[e.type]}</span>
        ${e.sent_via_sms&&e.sms_status!=='cancelled'?`<span class="pill sms">✓ پیامک</span>`:''}
        ${e.type==='action'?`<button class="mini-act" onclick="toggleDone('${esc(e.uuid)}',${e.is_done?0:1})">${e.is_done?'✓ انجام‌شده':'○ انجام شود'}</button>`:''}
      </div>
      <div class="e-body">${esc(e.content)}</div>
      ${mediaHtml}
      ${e.amount?`<div style="font-size:13px;color:var(--purple);font-weight:700;margin-top:6px;">${fmtMoney(e.amount)}</div>`:''}
      <div class="e-foot">
        <span>${esc(fmtDate(e.created_at))}</span>
        <div style="display:flex;gap:5px;">
          ${smsHref?`<a class="mini-act sms" href="${smsHref}" onclick="markSms('${esc(e.uuid)}')">پیامک</a>`:''}
          <button class="mini-act del" onclick="deleteEntry('${esc(e.uuid)}')">حذف</button>
        </div>
      </div>
    </div>`;
  }
  timeline.innerHTML=html || `<div class="empty"><p>اولین یادداشت، ویس یا عکس برای ${esc(activeContact?.name||'')} را ثبت کنید.</p></div>`;
  timeline.scrollTop=timeline.scrollHeight;
}

function renderComposerTypes(){
  compTypes.innerHTML=Object.entries(TYPE_LABELS).filter(([k])=>k!=='okr').map(([k,v])=>
    `<button class="tag-btn ${state.compType===k?'active':''}" onclick="state.compType='${k}';renderComposerTypes();">${v}</button>`
  ).join('');
  compExtras.innerHTML=state.compType==='deal'
    ? `<div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap;">
         <select id="compDealKind" style="border:none;border-radius:10px;background:var(--surface);padding:7px 10px;font-size:13px;">
           <option value="فروش / دریافت">فروش / دریافت</option>
           <option value="خرید / پرداخت">خرید / پرداخت</option>
           <option value="پیش‌فاکتور / مذاکره">پیش‌فاکتور / مذاکره</option>
         </select>
         <input id="compAmount" type="number" dir="ltr" placeholder="مبلغ معامله (تومان)" oninput="const p=document.getElementById('amtPreview');if(p)p.textContent=this.value?Number(this.value).toLocaleString('fa-IR')+' تومان':'';" style="border:none;border-radius:10px;background:var(--surface);padding:7px 11px;font-size:13px;width:200px;">
         <span id="amtPreview" style="font-size:12px;color:var(--purple);font-weight:700;"></span>
       </div>` : '';
  compText.placeholder = state.compType==='deal' ? 'شرح معامله (اختیاری)...' : 'یادداشت جدید...';
}

async function saveEntry(alsoSms, mediaInfo=null){
  if(!activeContact) return;
  const amtEl=document.getElementById('compAmount');
  const kindEl=document.getElementById('compDealKind');
  const rawAmt = amtEl && amtEl.value ? Number(amtEl.value) : null;
  let text=compText.value.trim();
  if(!text && state.compType==='deal' && rawAmt && rawAmt>0){
    text=`${kindEl?.value||'فروش / دریافت'} — ${rawAmt.toLocaleString('fa-IR')} تومان`;
  } else if(text && state.compType==='deal' && kindEl?.value){
    text=`${kindEl.value}\n${text}`;
  } else if(!text && mediaInfo){
    text = mediaInfo.media_type==='audio'?'یادداشت صوتی':'تصویر پیوست‌شده';
  }
  if(!text) return;
  const payload={
    contact_uuid:activeContact.uuid, type:state.compType, content:text,
    amount: rawAmt,
    sent_via_sms: alsoSms, sms_status: alsoSms?'sent':'none', sms_sent_at: alsoSms?Date.now():null,
    sms_phone: alsoSms?(activeContact.phone||null):null,
    media_type: mediaInfo?.media_type||null,
    media_uuid: mediaInfo?.media_uuid||null,
    media_name: mediaInfo?.media_name||null,
    media_duration_ms: mediaInfo?.duration_ms||null,
  };
  const data=await api('entry_save',{method:'POST',body:payload});
  compText.value=''; if(amtEl) amtEl.value='';
  const prev=document.getElementById('amtPreview'); if(prev) prev.textContent='';
  state.entries.push(data.entry);
  renderTimeline(); loadContacts();
  if(alsoSms && activeContact.phone) window.location.href=`sms:${encodeURIComponent(activeContact.phone)}?body=${encodeURIComponent(text)}`;
}

async function uploadSelectedMedia(input, kind){
  const f=input.files?.[0]; if(!f||!activeContact) return;
  const fd=new FormData(); fd.append('file',f);
  const data=await api('upload_media',{method:'POST',body:fd,isForm:true});
  await saveEntry(false, { media_type:kind, media_uuid:data.media_uuid, media_name:data.media_name });
  input.value='';
}

async function toggleVoiceRec(){
  if(!activeContact) return;
  if(state.recorder && state.recorder.state==='recording'){
    state.recorder.stop();
    recBtn.classList.remove('rec');
    return;
  }
  try {
    const stream=await navigator.mediaDevices.getUserMedia({audio:true});
    const rec=new MediaRecorder(stream);
    state.recChunks=[]; state.recStart=Date.now();
    rec.ondataavailable=e=>{ if(e.data.size>0) state.recChunks.push(e.data); };
    rec.onstop=async ()=>{
      stream.getTracks().forEach(t=>t.stop());
      const duration=Date.now()-state.recStart;
      const blob=new Blob(state.recChunks,{type:rec.mimeType||'audio/webm'});
      const ext=(rec.mimeType||'').includes('mp4')?'m4a':'webm';
      const fd=new FormData(); fd.append('file',blob,'voice.'+ext);
      const data=await api('upload_media',{method:'POST',body:fd,isForm:true});
      await saveEntry(false,{media_type:'audio',media_uuid:data.media_uuid,media_name:'یادداشت صوتی',duration_ms:duration});
    };
    state.recorder=rec; rec.start(); recBtn.classList.add('rec');
  } catch(e){ alert('دسترسی میکروفون داده نشد.'); }
}

async function toggleDone(uuid,done){ const e=state.entries.find(x=>x.uuid===uuid); if(!e) return; e.is_done=!!done; await api('entry_save',{method:'POST',body:e}); renderTimeline(); loadContacts(); }
async function markSms(uuid){ const d=await api('entry_sms',{method:'POST',body:{uuid,sms_status:'sent',sms_phone:activeContact?.phone||''}}); const i=state.entries.findIndex(x=>x.uuid===uuid); if(i>=0&&d.entry) state.entries[i]=d.entry; renderTimeline(); loadContacts(); }
async function deleteEntry(uuid){ if(!confirm('حذف شود؟')) return; await api('entry_delete',{method:'POST',body:{uuid}}); state.entries=state.entries.filter(x=>x.uuid!==uuid); renderTimeline(); loadContacts(); }
async function togglePin(){ if(!activeContact) return; activeContact.is_pinned=!activeContact.is_pinned; await api('contact_save',{method:'POST',body:activeContact}); renderChatHeader(activeContact); loadContacts(); }

function openContactModal(c=null){ contactModal.classList.remove('hidden'); modalTitle.textContent=c?'ویرایش مخاطب':'مخاطب جدید'; cUuid.value=c?.uuid||''; cName.value=c?.name||''; cPhone.value=c?.phone||''; cCompany.value=c?.company||''; cTags.value=c?.tags||''; cSummary.value=c?.summary_note||''; cDeleteBtn.classList.toggle('hidden',!c); }
function closeContactModal(){ contactModal.classList.add('hidden'); }
async function saveContact(){ const name=cName.value.trim(); if(!name) return; const d=await api('contact_save',{method:'POST',body:{uuid:cUuid.value||undefined,name,phone:cPhone.value.trim(),company:cCompany.value.trim(),tags:cTags.value.trim(),summary_note:cSummary.value.trim(),is_pinned:activeContact?.uuid===cUuid.value?activeContact.is_pinned:false,avatar_color:Math.floor(Math.random()*COLORS.length)}}); closeContactModal(); await loadContacts(); if(d.contact) openContact(d.contact.uuid); }
async function deleteActiveContact(){ const u=cUuid.value; if(!u||!confirm('مخاطب حذف شود؟')) return; await api('contact_delete',{method:'POST',body:{uuid:u}}); closeContactModal(); state.activeUuid=null; activeContact=null; chatView.classList.add('hidden'); emptyState.classList.remove('hidden'); loadContacts(); }

function openImportModal(){ importStatus.textContent=''; importModal.classList.remove('hidden'); }
function closeImportModal(){ importModal.classList.add('hidden'); }
async function runAppleImport(){
  const src=document.getElementById('importSource')?.value || 'apple';
  const fd=new FormData();
  fd.append('source', src);
  const f=appleFile.files?.[0];
  if(f) fd.append('file',f);
  if(applePaste.value.trim()) fd.append('pasted_text',applePaste.value.trim());
  if(!f && !applePaste.value.trim()){ importStatus.textContent='لطفاً فایل ZIP/JSON/HTML/TXT انتخاب کنید یا متن Paste نمایید.'; return; }
  importStatus.textContent='در حال ایمپورت...';
  try {
    const res=await api(src==='google'?'import_google':'import_apple',{method:'POST',body:fd,isForm:true});
    importStatus.textContent=`انجام شد! ${res.imported_notes} یادداشت و ${res.imported_media} فایل رسانه ایمپورت شد.`;
    appleFile.value=''; applePaste.value='';
    await loadContacts();
    openContact(res.contact_uuid);
  } catch(e){ importStatus.textContent='خطا: '+e.message; }
}

async function exportBackup(){ const d=await api('export'); const b=new Blob([JSON.stringify(d,null,2)],{type:'application/json'}); const a=document.createElement('a'); a.href=URL.createObjectURL(b); a.download='sarvak-backup.json'; a.click(); }
bootApp();
</script>
</body>
</html>
