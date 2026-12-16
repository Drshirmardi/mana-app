package httpapi

import (
	"bytes"
	"compress/gzip"
	"context"
	"crypto/hmac"
	"crypto/sha256"
	"database/sql"
	_ "embed"
	"encoding/base64"
	"encoding/hex"
	"encoding/json"
	"errors"
	"fmt"
	"image"
	_ "image/jpeg"
	_ "image/png"
	"io"
	"net/http"
	"os"
	"path/filepath"
	"regexp"
	"strconv"
	"strings"
	"time"

	"golang.org/x/crypto/bcrypt"
	medialib "mana-app/backend/internal/media"
)

var mediaIDInURL = regexp.MustCompile(`(?i)https?://[^/]+/products/teb-soozani/media/serve/([a-f0-9]{32})`)
var anyMediaURL = regexp.MustCompile(`(?i)https?://[^/]+/(?:products/teb-soozani/media/serve|v1/media)/([a-f0-9]{32})`)

func (s *Server) admin(next http.HandlerFunc) http.HandlerFunc {
	return func(w http.ResponseWriter, r *http.Request) {
		username, password, ok := r.BasicAuth()
		valid := ok && username == s.cfg.AdminUsername && checkAdminPassword(password, s.cfg.AdminPasswordHash)
		if !valid {
			username, valid = s.validAdminSession(r)
		}
		if !valid || username != s.cfg.AdminUsername {
			// A Basic challenge on fetch opens the browser's native password
			// dialog and prevents the panel's session login from rendering.
			// Script clients may still send an Authorization header explicitly.
			writeError(w, http.StatusUnauthorized, "admin authentication required")
			return
		}
		next(w, r)
	}
}

func (s *Server) adminLogin(w http.ResponseWriter, r *http.Request) {
	var credentials struct {
		Username string `json:"username"`
		Password string `json:"password"`
	}
	if json.NewDecoder(http.MaxBytesReader(w, r.Body, 4096)).Decode(&credentials) != nil {
		writeError(w, 400, "invalid login")
		return
	}
	ctx := r.Context()
	limitTx, err := s.db.BeginTx(ctx, nil)
	if err != nil {
		writeError(w, 503, "service unavailable")
		return
	}
	allowed := s.takeRateLimit(ctx, limitTx, "admin-ip:"+clientIP(r), 10, 15*time.Minute, time.Now().UTC())
	if commitErr := limitTx.Commit(); commitErr != nil {
		writeError(w, 503, "service unavailable")
		return
	}
	if !allowed {
		writeError(w, 429, "too many login attempts")
		return
	}
	if credentials.Username != s.cfg.AdminUsername || !checkAdminPassword(credentials.Password, s.cfg.AdminPasswordHash) {
		writeError(w, 401, "invalid username or password")
		return
	}
	key, err := hex.DecodeString(s.cfg.AdminSessionKey)
	if err != nil || len(key) != 32 {
		writeError(w, 503, "admin session is not configured")
		return
	}
	_, _ = s.db.ExecContext(ctx, `DELETE FROM AuthRateLimits WHERE rateKey=?`, tokenHash("admin-ip:"+clientIP(r)))
	token := s.newAdminSession(credentials.Username, time.Now().Add(12*time.Hour), key)
	secureCookie := s.cfg.Environment == "production" || r.TLS != nil || strings.EqualFold(r.Header.Get("X-Forwarded-Proto"), "https")
	http.SetCookie(w, &http.Cookie{Name: "mana_admin", Value: token, Path: "/v1", MaxAge: 12 * 60 * 60, HttpOnly: true, Secure: secureCookie, SameSite: http.SameSiteStrictMode})
	w.Header().Set("Cache-Control", "no-store")
	writeJSON(w, 200, map[string]string{"status": "success", "username": credentials.Username})
}

func (s *Server) adminSession(w http.ResponseWriter, r *http.Request) {
	username, _ := s.validAdminSession(r)
	writeJSON(w, 200, map[string]string{"status": "success", "username": username})
}

func (s *Server) adminLogout(w http.ResponseWriter, r *http.Request) {
	secureCookie := s.cfg.Environment == "production" || r.TLS != nil || strings.EqualFold(r.Header.Get("X-Forwarded-Proto"), "https")
	http.SetCookie(w, &http.Cookie{Name: "mana_admin", Value: "", Path: "/v1", MaxAge: -1, HttpOnly: true, Secure: secureCookie, SameSite: http.SameSiteStrictMode})
	writeJSON(w, 200, map[string]string{"status": "success"})
}

func (s *Server) newAdminSession(username string, expires time.Time, key []byte) string {
	payload := username + "|" + strconv.FormatInt(expires.Unix(), 10) + "|" + randomHex(16)
	mac := hmac.New(sha256.New, key)
	_, _ = mac.Write([]byte(payload))
	return base64.RawURLEncoding.EncodeToString([]byte(payload)) + "." + base64.RawURLEncoding.EncodeToString(mac.Sum(nil))
}

func (s *Server) validAdminSession(r *http.Request) (string, bool) {
	cookie, err := r.Cookie("mana_admin")
	if err != nil {
		return "", false
	}
	parts := strings.Split(cookie.Value, ".")
	if len(parts) != 2 {
		return "", false
	}
	payload, err := base64.RawURLEncoding.DecodeString(parts[0])
	if err != nil {
		return "", false
	}
	signature, err := base64.RawURLEncoding.DecodeString(parts[1])
	if err != nil {
		return "", false
	}
	key, err := hex.DecodeString(s.cfg.AdminSessionKey)
	if err != nil || len(key) != 32 {
		return "", false
	}
	mac := hmac.New(sha256.New, key)
	_, _ = mac.Write(payload)
	if !hmac.Equal(signature, mac.Sum(nil)) {
		return "", false
	}
	fields := strings.Split(string(payload), "|")
	if len(fields) != 3 || fields[0] == "" {
		return "", false
	}
	expires, err := strconv.ParseInt(fields[1], 10, 64)
	if err != nil || time.Now().Unix() >= expires || fields[0] != s.cfg.AdminUsername {
		return "", false
	}
	return fields[0], true
}

func (s *Server) adminPage(w http.ResponseWriter, r *http.Request) {
	state := legacyAdminState(r.PathValue("page"), r.URL.Query())
	encoded, _ := json.Marshal(state)
	page := strings.Replace(adminPageHTML, `window.MANA_INITIAL_STATE=null`, `window.MANA_INITIAL_STATE=`+string(encoded), 1)
	w.Header().Set("Content-Type", "text/html; charset=utf-8")
	w.Header().Set("Cache-Control", "no-store")
	w.Header().Set("X-Content-Type-Options", "nosniff")
	_, _ = io.WriteString(w, page)
}

func legacyAdminDestination(page string) (workflow, table, anchor string) {
	type destination struct{ workflow, table, anchor string }
	known := map[string]destination{
		"methodForm":            {"methods", "Method", ""},
		"tangs":                 {"tang", "Category", ""},
		"tangDetails":           {"tang", "Category", ""},
		"tangPainDetails":       {"tang", "Pain", ""},
		"psychoTypes":           {"psychotypes", "Psychotype", ""},
		"psychotypes":           {"psychotypes", "Psychotype", ""},
		"psychotypePains":       {"psychotypes", "Psychotype", ""},
		"psychoTypePains":       {"psychotypes", "Psychotype", ""},
		"psychoPainDetails":     {"psychotypes", "PsychoPains", ""},
		"diverjentPains":        {"diverjents", "DiverjentPains", ""},
		"diverjentPainDetails":  {"diverjents", "DiverjentPains", ""},
		"shortcutPains":         {"shortcuts", "ShortcutPains", ""},
		"shortcutPainDetails":   {"shortcuts", "ShortcutPains", ""},
		"DisharmonyPains":       {"disharmonies", "Disharmony", ""},
		"disharmonyPains":       {"disharmonies", "Disharmony", ""},
		"DisharmonyPainDetails": {"disharmonies", "Disharmony", ""},
		"disharmonyPainDetails": {"disharmonies", "Disharmony", ""},
		"imagesManagerForm":     {"imageLibrary", "Treatment", "mediaManagement"},
		"settingsForm":          {"methods", "", "planSettings"},
		"loginForm":             {"methods", "", ""},
	}
	if item, ok := known[page]; ok {
		return item.workflow, item.table, item.anchor
	}
	return "methods", "", ""
}

type legacyAdminPageState struct {
	Workflow    string `json:"workflow"`
	Table       string `json:"table"`
	Anchor      string `json:"anchor"`
	RecordID    string `json:"record_id"`
	Create      bool   `json:"create"`
	ParentField string `json:"parent_field"`
	ParentID    string `json:"parent_id"`
}

func legacyAdminState(page string, query map[string][]string) legacyAdminPageState {
	workflow, table, anchor := legacyAdminDestination(page)
	state := legacyAdminPageState{Workflow: workflow, Table: table, Anchor: anchor}
	if firstQueryValue(query, "type") == "new" {
		state.Create = true
	}
	switch page {
	case "tangDetails":
		state.RecordID = firstQueryValue(query, "catId")
	case "tangPainDetails":
		state.RecordID = firstQueryValue(query, "painId")
		state.ParentField, state.ParentID = "catId", firstQueryValue(query, "catId")
	case "psychotypePains", "psychoTypePains":
		state.RecordID = firstQueryValue(query, "catId")
	case "psychoPainDetails":
		state.RecordID = firstQueryValue(query, "painId")
		state.ParentField, state.ParentID = "pId", firstQueryValue(query, "catId")
	case "diverjentPainDetails", "shortcutPainDetails", "DisharmonyPainDetails", "disharmonyPainDetails":
		state.RecordID = firstQueryValue(query, "painId")
	}
	if state.RecordID == "" {
		state.Create = state.Create && (page == "tangDetails" || page == "tangPainDetails" || page == "psychotypePains" || page == "psychoTypePains" || page == "psychoPainDetails" || page == "diverjentPainDetails" || page == "shortcutPainDetails" || page == "DisharmonyPainDetails" || page == "disharmonyPainDetails")
	}
	return state
}

func firstQueryValue(query map[string][]string, key string) string {
	if values := query[key]; len(values) > 0 {
		return values[0]
	}
	return ""
}

//go:embed admin_assets/IRANSansWeb.woff2
var adminFont []byte

func (s *Server) adminFontAsset(w http.ResponseWriter, _ *http.Request) {
	w.Header().Set("Content-Type", "font/woff2")
	w.Header().Set("Cache-Control", "public, max-age=31536000, immutable")
	_, _ = w.Write(adminFont)
}

const adminPageHTML = `<!doctype html>
<html lang="fa" dir="rtl"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>مدیریت مانا</title>
<style>
:root{font-family:IRANSans,Tahoma,Arial,sans-serif;color:#20283b;background:#f3f5fa}*{box-sizing:border-box}body{margin:0;direction:rtl}header{background:#3b46ea;color:white;padding:16px 5vw;display:flex;align-items:center;justify-content:space-between;position:sticky;top:0;z-index:2;min-height:72px}h1{font-size:20px;margin:0}main{max-width:1280px;margin:18px auto;padding:0 24px}.card{background:white;border:1px solid #e4e8f0;border-radius:8px;padding:20px;margin-bottom:18px;box-shadow:0 1px 6px #0000001f}h2{font-size:17px;margin:0 0 16px}.row{display:flex;gap:12px;flex-wrap:wrap;align-items:center}.grid{display:grid;grid-template-columns:1fr 1fr;gap:16px}.field{display:flex;flex-direction:column;gap:7px;min-width:180px;flex:1}label{font-size:13px;color:#59627a}input,select,textarea{border:1px solid #d5dbea;border-radius:8px;padding:10px;font:inherit;background:white;color:#20283b}textarea{width:100%;min-height:280px;direction:ltr;text-align:left;font-family:Consolas,monospace;font-size:13px}.editor{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:12px}.editor .wide{grid-column:1/-1}.editor textarea{min-height:110px;direction:auto;text-align:right;font-family:inherit}.editor input,.editor textarea{width:100%}.editor small{color:#6e7890;font-size:12px}button{border:0;border-radius:8px;padding:10px 15px;background:#3b46ea;color:white;font:inherit;cursor:pointer}button.secondary{background:#e9ecf7;color:#27335e}button.danger{background:#a73648}button:disabled{opacity:.55;cursor:default}.hidden{display:none!important}.muted{color:#6e7890;font-size:13px}.status{white-space:pre-wrap;background:#f7f8fb;padding:12px;border-radius:8px;min-height:42px;font-size:13px;overflow:auto}.list{max-height:420px;overflow:auto;border:1px solid #e5e8ef;border-radius:8px}.item{padding:10px 12px;border-bottom:1px solid #eef0f5;cursor:pointer;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}.item:hover,.item.active{background:#eef1ff}.thumbs{display:flex;gap:10px;overflow:auto;align-items:flex-start}.thumbs img{width:90px;height:90px;object-fit:cover;border-radius:8px;border:1px solid #ddd}.media-item{display:flex;flex-direction:column;align-items:center;gap:4px;min-width:112px}.media-item small{max-width:110px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap}.toast{margin:10px 0;color:#9d2738}.badge{display:inline-block;background:#fff0d6;color:#815b00;padding:4px 8px;border-radius:20px;margin:3px;font-size:12px}@font-face{font-family:IRANSans;src:url('/admin/assets/IRANSansWeb.woff2') format('woff2');font-style:normal;font-weight:100 900;font-display:swap}@media(max-width:760px){.grid{grid-template-columns:1fr}.editor{grid-template-columns:1fr}header{padding:16px}main{padding:0 12px}}
</style><style>.method-grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(150px,1fr));gap:14px;max-height:none;overflow:visible;border:0}.method-card{min-height:180px;padding:12px;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:8px;border:1px solid #e5e8ef;border-radius:8px;background:#fff;box-shadow:0 1px 6px #0000001f;text-align:center}.method-card .method-icon{width:64px;height:64px;object-fit:contain}.method-card small{color:#6e7890}.method-card .row{justify-content:center;gap:6px}.method-card button{padding:7px 9px;font-size:12px}.treatment-picker select{flex:1}.treatment-items{display:grid;grid-template-columns:repeat(auto-fill,minmax(170px,1fr));gap:8px;margin-top:8px}.treatment-item{padding:10px;border:1px solid #e5e8ef;border-radius:8px;background:#fafbff}.treatment-images{display:flex;gap:6px;margin:8px 0}.treatment-images img{width:58px;height:58px;object-fit:cover;border-radius:5px;border:1px solid #ddd}</style></head><body><header><h1>مدیریت محتوای مانا</h1><button id="logout" class="secondary hidden">خروج</button></header><main>
<section id="login" class="card hidden"><h2>ورود مدیر</h2><form id="loginForm" class="row"><label class="field">نام کاربری<input name="username" autocomplete="username" required></label><label class="field">گذرواژه<input name="password" type="password" autocomplete="current-password" required></label><button>ورود</button></form><p id="loginError" class="toast"></p></section>
<section id="app" class="hidden"><div class="card"><div class="row"><div><h2>وضعیت انتشار</h2><div id="publishSummary" class="status">در حال دریافت…</div></div><button id="publish">انتشار محتوا</button><button id="refreshStatus" class="secondary">به‌روزرسانی وضعیت</button></div><div id="events" class="status" style="margin-top:12px"></div></div>
<div class="grid"><section class="card"><h2>محتوا</h2><nav id="workflowNav" class="row" aria-label="گروه‌های محتوایی"></nav><div class="row"><label class="field">بخش<select id="tableSelect"></select></label><label id="parentFilterWrap" class="field hidden">نمایش موارد مرتبط<select id="parentFilter"></select></label><button id="newRecord" class="secondary">مورد جدید</button><button id="refreshRows" class="secondary">بارگذاری دوباره</button></div><p class="muted">با ویرایش یا افزودن، مورد به حالت پیش‌نویس می‌رود. برای ارسال تغییرها به اپ، «انتشار محتوا» را بزنید.</p><div id="recordList" class="list"></div></section>
<section class="card"><h2 id="editorTitle">ویرایش مورد</h2><div class="row"><button id="saveRecord">ذخیره</button><button id="deleteRecord" class="danger">حذف</button><button id="resetEditor" class="secondary">پاک کردن فرم</button></div><p id="recordError" class="toast"></p><div id="recordFields" class="editor"></div><section id="relatedEditor" class="card hidden"><h2 id="relatedTitle">اطلاعات مرتبط</h2><div class="row"><button id="saveRelated">ذخیره اطلاعات مرتبط</button></div><p id="relatedMessage" class="muted">اطلاعات والد در همان جریان ویرایش در دسترس است.</p><div id="relatedFields" class="editor"></div></section></section></div>
<section id="planSettings" class="card"><h2>تنظیمات اشتراک</h2><form id="planForm" class="row"><label class="field">قیمت<input name="price" type="number" min="0" required></label><label class="field">مدت (روز)<input name="duration_days" type="number" min="1" max="3650" required></label><label><input name="enabled" type="checkbox"> فروش فعال</label><button>ذخیره پلن</button></form><div id="planMessage" class="muted"></div></section>
<section id="mediaManagement" class="card"><h2>رسانه‌ها</h2><form id="mediaForm" class="row"><input type="file" name="file" accept="image/jpeg,image/png" required><button>بارگذاری تصویر</button></form><div id="mediaMessage" class="status" style="margin-top:10px"></div><div id="mediaList" class="thumbs"></div></section></section></main>
<script>
window.MANA_INITIAL_STATE=null;
const $=s=>document.querySelector(s), api=async(path,options={})=>{const response=await fetch(path,{credentials:'same-origin',...options});if(!response.ok){let detail='HTTP '+response.status;try{detail=(await response.json()).message||detail}catch{}throw new Error(detail)}const type=response.headers.get('content-type')||'';return type.includes('application/json')?response.json():response.text()};
let tables=[],selectedTable='',primaryKey='',editingId=null,columns=[],selectedWorkflow=window.MANA_INITIAL_STATE?.workflow||'methods';
const tableLabels={Method:'روش‌ها',Category:'دسته‌بندی‌های تانگ',Pain:'بیماری‌های تانگ',Psychotype:'سایکوتایپ‌ها',PsychoPains:'دردهای سایکوتایپ',Diverjent:'جزئیات دایورجنت',DiverjentPains:'دردهای دایورجنت',ShortcutExtra:'جزئیات شورت‌کات',ShortcutPains:'دردهای شورت‌کات',Disharmony:'دردهای دیس‌هارمونی',Treatment:'مدیریت تصاویر راهنما'};
const workflows={methods:['Method'],tang:['Category','Pain'],psychotypes:['Psychotype','PsychoPains'],diverjents:['DiverjentPains','Diverjent'],shortcuts:['ShortcutPains','ShortcutExtra'],disharmonies:['Disharmony'],imageLibrary:['Treatment']};
const workflowLabels={methods:'روش‌ها',tang:'تانگ',psychotypes:'سایکوتایپ',diverjents:'دایورجنت',shortcuts:'شورت‌کات',disharmonies:'ناهماهنگی',imageLibrary:'مدیریت عکس‌ها'};
const parentRelations={Pain:{table:'Category',field:'catId',value:'id'},PsychoPains:{table:'Psychotype',field:'pId',value:'id'},DiverjentPains:{table:'Diverjent',field:'diverjentId',value:'name'},ShortcutPains:{table:'ShortcutExtra',field:'sId',value:'id'}};
const columnLabels={id:'شناسه',catId:'شناسه دسته‌بندی',pId:'شناسه سایکوتایپ',sId:'شناسه شورت‌کات',diverjentId:'شناسه دایورجنت',isPublish:'وضعیت انتشار',isPremium:'محتوای اشتراکی',nameFa:'نام فارسی',nameEn:'نام انگلیسی',titleFa:'عنوان فارسی',titleEn:'عنوان انگلیسی',title:'عنوان',name:'نام',icon:'تصویر آیکون',imagesUrl:'آدرس تصاویر',imageUrls:'آدرس تصاویر',treatment:'درمان‌ها',guideFa:'راهنمای فارسی',guideEn:'راهنمای انگلیسی',moreDetailsFa:'توضیحات تکمیلی فارسی',moreDetailsEn:'توضیحات تکمیلی انگلیسی',signsFa:'نشانه‌های فارسی',signsEn:'نشانه‌های انگلیسی',subjectiveFa:'نشانه‌های ذهنی فارسی',subjectiveEn:'نشانه‌های ذهنی انگلیسی',objectiveFa:'نشانه‌های عینی فارسی',objectiveEn:'نشانه‌های عینی انگلیسی',publicSignsFa:'نشانه‌های عمومی فارسی',publicSignsEn:'نشانه‌های عمومی انگلیسی',specificSignsFa:'نشانه‌های اختصاصی فارسی',specificSignsEn:'نشانه‌های اختصاصی انگلیسی',accessPoint:'نقطه دسترسی',focusPoint:'نقطه تمرکز',returnPoint:'نقطه بازگشت',masterPoint:'نقطه اصلی',copplePoint:'نقطه همراه',activing:'نقطه فعال‌سازی',attachmentPoint:'نقطه پیوست',price:'قیمت',sku:'کد محصول',descriptionFa:'توضیحات فارسی',descriptionEn:'توضیحات انگلیسی'};
const structuredFields=new Set(['treatment','imagesUrl','imageUrls','subjectiveFa','subjectiveEn','objectiveFa','objectiveEn','signsFa','signsEn','publicSignsFa','publicSignsEn','specificSignsFa','specificSignsEn','accessPoint','focusPoint','returnPoint','masterPoint','copplePoint','activing','attachmentPoint']);
const lineFields=new Set(['imagesUrl','imageUrls','subjectiveFa','subjectiveEn','objectiveFa','objectiveEn','signsFa','signsEn','publicSignsFa','publicSignsEn','specificSignsFa','specificSignsEn']);
const treatmentCollectionFields=new Set(['treatment','accessPoint','focusPoint','returnPoint','attachmentPoint']);
const treatmentSingleFields=new Set(['masterPoint','copplePoint','activing']);
const longFields=new Set(['guideFa','guideEn','moreDetailsFa','moreDetailsEn','descriptionFa','descriptionEn','treatment','subjectiveFa','subjectiveEn','objectiveFa','objectiveEn','signsFa','signsEn','publicSignsFa','publicSignsEn','specificSignsFa','specificSignsEn','accessPoint','focusPoint','returnPoint','masterPoint','copplePoint','activing','attachmentPoint']);
function showLogin(message=''){$('#login').classList.remove('hidden');$('#app').classList.add('hidden');$('#logout').classList.add('hidden');$('#loginError').textContent=message}
function showApp(){$('#login').classList.add('hidden');$('#app').classList.remove('hidden');$('#logout').classList.remove('hidden')}
async function loadTables(){tables=await api('/v1/admin/records');renderWorkflowNav();const state=window.MANA_INITIAL_STATE||{};await setWorkflow(selectedWorkflow);if(state.table&&tables.some(x=>x.table===state.table)&&$('#tableSelect').value!==state.table){$('#tableSelect').value=state.table;await loadRows()}if(state.parent_field&&state.parent_id&&parentRelations[selectedTable]?.field===state.parent_field){$('#parentFilter').value=state.parent_id;drawRows()}if(state.record_id){const row=loadedRows.find(item=>String(item[primaryKey])===String(state.record_id));if(row)editRow(row)}else if(state.create){$('#newRecord').click();if(state.parent_field&&state.parent_id){const field=$('#recordFields').querySelector('[data-column="'+state.parent_field+'"]');if(field)field.value=state.parent_id}}if(state.anchor)document.getElementById(state.anchor)?.scrollIntoView({block:'start'})}
function renderWorkflowNav(){const root=$('#workflowNav');root.replaceChildren();for(const [key,label] of Object.entries(workflowLabels)){const button=document.createElement('button');button.type='button';button.textContent=label;button.dataset.workflow=key;button.className=key===selectedWorkflow?'':'secondary';button.onclick=()=>setWorkflow(key);root.append(button)}}
async function setWorkflow(key){selectedWorkflow=key;renderWorkflowNav();const allowed=new Set(workflows[key]||[]);const select=$('#tableSelect');select.replaceChildren();for(const table of tables){if(!allowed.has(table.table))continue;const option=document.createElement('option');option.value=table.table;option.textContent=tableLabels[table.table]||table.table;select.append(option)}selectedTable=select.value||'';if(selectedTable)await loadRows()}
let loadedRows=[],treatmentLibrary=[],parentRecords=[],parentColumns=[],relatedTable='',relatedRecord=null;
async function loadRows(){selectedTable=$('#tableSelect').value;if(!selectedTable)return;const data=await api('/v1/admin/records/'+encodeURIComponent(selectedTable)+'?limit=500');columns=data.columns;primaryKey=(columns.find(c=>c.primary_key_order)?.name)||'';loadedRows=data.rows;parentRecords=[];parentColumns=[];if(columns.some(c=>treatmentCollectionFields.has(c.name)||treatmentSingleFields.has(c.name))){const library=await api('/v1/admin/records/Treatment?limit=500');treatmentLibrary=library.rows}const relation=parentRelations[selectedTable],wrap=$('#parentFilterWrap'),filter=$('#parentFilter');if(!relation){wrap.classList.add('hidden')}else{const parents=await api('/v1/admin/records/'+encodeURIComponent(relation.table)+'?limit=500');parentRecords=parents.rows;parentColumns=parents.columns;if(parentColumns.some(c=>treatmentCollectionFields.has(c.name)||treatmentSingleFields.has(c.name))){const library=await api('/v1/admin/records/Treatment?limit=500');treatmentLibrary=library.rows}filter.replaceChildren();const all=document.createElement('option');all.value='';all.textContent='همه موارد';filter.append(all);for(const row of parents.rows){const option=document.createElement('option');option.value=row[relation.value]??'';option.textContent=String(row.nameFa||row.titleFa||row.name||row[relation.value]||'');filter.append(option)}wrap.classList.remove('hidden')}drawRows()}
function drawRows(){const list=$('#recordList');list.replaceChildren();const relation=parentRelations[selectedTable],filterValue=$('#parentFilter').value;const rows=loadedRows.filter(row=>!relation||filterValue===''||String(row[relation.field])===String(filterValue));if(selectedTable==='Method'){list.classList.add('method-grid');const workflowForMethod={'1':'tang','2':'psychotypes','3':'diverjents','4':'shortcuts','5':'disharmonies'};for(const row of rows){const card=document.createElement('article');card.className='method-card';const image=document.createElement('img');image.className='method-icon';image.src=row.icon||'';image.alt='';const title=document.createElement('strong');title.textContent=row.nameFa||row.nameEn||('روش '+row.id);const status=document.createElement('small');status.textContent=(Number(row.isPublish)===1?'منتشرشده':'پیش‌نویس')+' · '+(Number(row.isPremium)===1?'اشتراکی':'رایگان');const actions=document.createElement('div');actions.className='row';const open=document.createElement('button');open.type='button';open.textContent='مدیریت محتوا';open.onclick=()=>{const group=workflowForMethod[String(row.id)];if(group)setWorkflow(group)};const edit=document.createElement('button');edit.type='button';edit.className='secondary';edit.textContent='ویرایش روش';edit.onclick=()=>editRow(row);card.append(image,title,status,actions);actions.append(open,edit);list.append(card)}return}list.classList.remove('method-grid');for(const row of rows){const item=document.createElement('div');item.className='item';const key=primaryKey?row[primaryKey]:'';const title=['nameFa','titleFa','title','name','nameEn','titleEn'].map(k=>row[k]).find(v=>v!==undefined&&v!==null&&String(v).trim()!=='')||'';item.textContent=String(key)+' · '+String(title)+(Object.hasOwn(row,'isPublish')?' · '+(Number(row.isPublish)===1?'منتشرشده':'پیش‌نویس'):'');item.onclick=()=>editRow(row);list.append(item)}}
function parseEditorJSON(value,fallback){let parsed=value;try{for(let i=0;i<2&&typeof parsed==='string';i++)parsed=JSON.parse(parsed);return parsed??fallback}catch{return fallback}}
function treatmentImages(item){let images=parseEditorJSON(item?.imageUrls,[]);return Array.isArray(images)?images.filter(x=>typeof x==='string'):[]}
function renderTreatmentPreview(root,item){const title=document.createElement('strong');title.textContent=item?.title||'درمان';root.append(title);const images=document.createElement('div');images.className='treatment-images';for(const src of treatmentImages(item).slice(0,3)){const image=document.createElement('img');image.src=src;image.alt=item?.title||'تصویر درمان';images.append(image)}root.append(images)}
function renderTreatmentCollection(label,name,value){const state={items:parseEditorJSON(value,[])};if(!Array.isArray(state.items))state.items=[];const select=document.createElement('select');const placeholder=document.createElement('option');placeholder.value='';placeholder.textContent=treatmentLibrary.length?'انتخاب درمان':'ابتدا در مدیریت عکس‌ها یک درمان بسازید';select.append(placeholder);for(const item of treatmentLibrary){const option=document.createElement('option');option.value=String(item.id);option.textContent=item.title||('درمان '+item.id);select.append(option)}const add=document.createElement('button');add.type='button';add.className='secondary';add.textContent='افزودن';const list=document.createElement('div');list.className='treatment-items';const hidden=document.createElement('input');hidden.type='hidden';hidden.dataset.column=name;function draw(){list.replaceChildren();hidden.value=JSON.stringify(state.items);for(let i=0;i<state.items.length;i++){const item=state.items[i],card=document.createElement('div');card.className='treatment-item';renderTreatmentPreview(card,item);const remove=document.createElement('button');remove.type='button';remove.className='danger';remove.textContent='حذف';remove.onclick=()=>{state.items.splice(i,1);draw()};card.append(remove);list.append(card)}}add.onclick=()=>{const item=treatmentLibrary.find(x=>String(x.id)===select.value);if(!item)return;state.items.push({id:item.id,title:item.title,imageUrls:item.imageUrls});select.value='';draw()};const controls=document.createElement('div');controls.className='row treatment-picker';controls.append(select,add);label.append(controls,list,hidden);draw()}
function renderTreatmentSingle(label,name,value){let current=parseEditorJSON(value,null);if(!current||typeof current!=='object'||Array.isArray(current))current=null;const select=document.createElement('select');const placeholder=document.createElement('option');placeholder.value='';placeholder.textContent='انتخاب درمان';select.append(placeholder);for(const item of treatmentLibrary){const option=document.createElement('option');option.value=String(item.id);option.textContent=item.title||('درمان '+item.id);select.append(option)}const preview=document.createElement('div');preview.className='treatment-item';const hidden=document.createElement('input');hidden.type='hidden';hidden.dataset.column=name;function draw(){preview.replaceChildren();hidden.value=current?JSON.stringify(current):'';if(current)renderTreatmentPreview(preview,current)}const match=current&&treatmentLibrary.find(x=>String(x.title)===String(current.title));if(match)select.value=String(match.id);select.onchange=()=>{const selected=treatmentLibrary.find(x=>String(x.id)===select.value);current=selected?{id:selected.id,title:selected.title,imageUrls:selected.imageUrls}:null;draw()};label.append(select,preview,hidden);draw()}
function renderFields(row={},root=$('#recordFields'),table=selectedTable,fieldColumns=columns,parents=parentRecords){root.replaceChildren();const relation=parentRelations[table];for(const column of fieldColumns){const name=column.name,value=row[name];if(name==='isPublish'||(column.auto_increment&&(value===undefined||value===null||value==='')))continue;const label=document.createElement('label');label.className='field'+(longFields.has(name)?' wide':'');label.append(document.createTextNode(columnLabels[name]||name));if(treatmentCollectionFields.has(name)){renderTreatmentCollection(label,name,value);root.append(label);continue}if(treatmentSingleFields.has(name)){renderTreatmentSingle(label,name,value);root.append(label);continue}let control;if(relation&&name===relation.field){control=document.createElement('select');const placeholder=document.createElement('option');placeholder.value='';placeholder.textContent='انتخاب مورد والد';control.append(placeholder);for(const parent of parents){const option=document.createElement('option');option.value=parent[relation.value]??'';option.textContent=String(parent.nameFa||parent.titleFa||parent.name||parent[relation.value]||'');control.append(option)}control.value=value==null?'':String(value);if(table===selectedTable)control.onchange=()=>renderRelatedEditor({[relation.field]:control.value})}else if(name==='isPremium'||name==='enabled'){control=document.createElement('input');control.type='checkbox';control.checked=Number(value)===1||value===true}else if(structuredFields.has(name)||longFields.has(name)){control=document.createElement('textarea');let text=value==null?'':String(value);if(lineFields.has(name)&&text){try{text=JSON.parse(text).join('\n')}catch{}}else if(structuredFields.has(name)&&text){try{text=JSON.stringify(JSON.parse(text),null,2)}catch{}}control.value=text}else{control=document.createElement('input');control.type=column.type.toUpperCase().includes('INT')||/Id$/.test(name)||name==='price'?'number':'text';control.value=value==null?'':String(value);control.dir='auto'}control.dataset.column=name;label.append(control);if(lineFields.has(name)||structuredFields.has(name)){const hint=document.createElement('small');hint.textContent=lineFields.has(name)?'هر مقدار را در یک خط وارد کنید.':'این بخش با قالب JSON ذخیره می‌شود.';label.append(hint)}root.append(label)}}
function renderRelatedEditor(row={}){const box=$('#relatedEditor'),relation=parentRelations[selectedTable];box.classList.add('hidden');$('#relatedFields').replaceChildren();relatedTable='';relatedRecord=null;if(!relation||!['DiverjentPains','ShortcutPains'].includes(selectedTable))return;const value=row[relation.field];if(value===undefined||value===null||String(value)==='')return;const parent=parentRecords.find(item=>String(item[relation.value])===String(value));if(!parent)return;relatedTable=relation.table;relatedRecord=parent;$('#relatedTitle').textContent=relatedTable==='Diverjent'?'اطلاعات دایورجنت مرتبط':'اطلاعات شورت‌کات مرتبط';$('#relatedMessage').textContent='این بخش اطلاعات والد را جداگانه ذخیره می‌کند؛ تغییرات محتوایی برای انتشار به پیش‌نویس می‌روند.';renderFields(parent,$('#relatedFields'),relatedTable,parentColumns,[]);box.classList.remove('hidden')}
function editRow(row){editingId=primaryKey?row[primaryKey]:null;$('#editorTitle').textContent=editingId===null?'مورد جدید':'ویرایش '+editingId;renderFields(row);renderRelatedEditor(row);$('#deleteRecord').disabled=editingId===null;$('#recordError').textContent=''}
function collectRecord(root=$('#recordFields')){const record={};for(const input of root.querySelectorAll('[data-column]')){const name=input.dataset.column;if(input.type==='checkbox'){record[name]=input.checked?1:0;continue}let value=input.value;if(input.type==='number'&&value!=='')value=Number(value);else if(lineFields.has(name)){value=JSON.stringify(value.split(/\r?\n/).map(x=>x.trim()).filter(Boolean))}else if(structuredFields.has(name)&&value.trim()){try{value=JSON.stringify(JSON.parse(value))}catch{throw new Error('قالب JSON در فیلد «'+(columnLabels[name]||name)+'» معتبر نیست')}}record[name]=value}return record}
async function refreshStatus(){const s=await api('/v1/admin/content/publish-status');$('#publishSummary').textContent='نسخهٔ منتشرشده: '+(s.published_version||'ندارد')+'\nزمان انتشار: '+(s.published_at||'—');const pending=Object.entries(s.pending||{});const badges=pending.map(([name,count])=>name+': '+count+' تغییر منتشرنشده');$('#publishSummary').textContent+='\n'+(badges.join('، ')||'همهٔ تغییرها منتشر شده‌اند');$('#events').textContent=(s.events||[]).map(e=>e.created_at+' · '+e.status+' · '+e.message+(e.version?' · '+e.version:'')).join('\n')||'هنوز سابقهٔ انتشاری ثبت نشده است'}
$('#loginForm').onsubmit=async e=>{e.preventDefault();const f=new FormData(e.target);try{await api('/v1/admin/session',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({username:f.get('username'),password:f.get('password')})});e.target.reset();showApp();await Promise.all([loadTables(),refreshStatus(),loadPlan(),loadMedia()])}catch(err){showLogin(err.message)}};
$('#logout').onclick=async()=>{await fetch('/v1/admin/session',{method:'DELETE',credentials:'same-origin'});showLogin()};
$('#tableSelect').onchange=loadRows;$('#parentFilter').onchange=drawRows;$('#refreshRows').onclick=loadRows;$('#newRecord').onclick=()=>{editingId=null;$('#editorTitle').textContent='مورد جدید';$('#deleteRecord').disabled=true;renderFields();renderRelatedEditor({});$('#recordError').textContent=''};$('#resetEditor').onclick=()=>{const row=loadedRows.find(item=>String(item[primaryKey])===String(editingId));if(row&&editingId!==null)editRow(row);else{renderFields();renderRelatedEditor({})}};
$('#saveRelated').onclick=async()=>{if(!relatedTable||!relatedRecord)return;try{const id=relatedRecord.id;if(id===undefined||id===null)throw new Error('شناسهٔ اطلاعات مرتبط موجود نیست');await api('/v1/admin/records/'+encodeURIComponent(relatedTable)+'/'+encodeURIComponent(id),{method:'PUT',headers:{'Content-Type':'application/json'},body:JSON.stringify(collectRecord($('#relatedFields')))});$('#relatedMessage').textContent='اطلاعات مرتبط ذخیره شد؛ برای اعمال در اپ انتشار را انجام بده.';await loadRows();const row=loadedRows.find(item=>String(item[primaryKey])===String(editingId));if(row)editRow(row)}catch(err){$('#relatedMessage').textContent=err.message}};
$('#saveRecord').onclick=async()=>{try{const record=collectRecord();const path='/v1/admin/records/'+encodeURIComponent(selectedTable)+(editingId===null?'':'/'+encodeURIComponent(editingId));const result=await api(path,{method:editingId===null?'POST':'PUT',headers:{'Content-Type':'application/json'},body:JSON.stringify(record)});if(editingId===null)editingId=result.id;await Promise.all([loadRows(),refreshStatus()]);if(editingId!==null){const row=loadedRows.find(item=>String(item[primaryKey])===String(editingId));if(row)editRow(row)}$('#recordError').textContent='ذخیره شد؛ تغییرهای محتوایی پس از انتشار در اپ اعمال می‌شوند.';}catch(err){$('#recordError').textContent=err.message}};
$('#deleteRecord').onclick=async()=>{if(editingId===null||!confirm('این مورد حذف شود؟'))return;try{await api('/v1/admin/records/'+encodeURIComponent(selectedTable)+'/'+encodeURIComponent(editingId),{method:'DELETE'});editingId=null;renderFields();renderRelatedEditor({});await Promise.all([loadRows(),refreshStatus()])}catch(err){$('#recordError').textContent=err.message}};
$('#publish').onclick=async()=>{if(!confirm('همهٔ پیش‌نویس‌ها منتشر و نسخهٔ جدید محتوا ساخته شود؟'))return;$('#publish').disabled=true;try{const result=await api('/v1/admin/content/publish',{method:'POST',headers:{'Content-Type':'application/json'},body:'{}'});$('#publishSummary').textContent='انتشار موفق · '+result.version;await Promise.all([loadRows(),refreshStatus()])}catch(err){$('#events').textContent='خطای انتشار: '+err.message;await refreshStatus()}finally{$('#publish').disabled=false}};$('#refreshStatus').onclick=refreshStatus;
async function loadPlan(){const data=await api('/products/teb-soozani/data/getConf');const p=data[0]||{};$('#planForm').elements.price.value=p.price??0;$('#planForm').elements.duration_days.value=p.durationDays??365;$('#planForm').elements.enabled.checked=Number(p.enabled)===1}$('#planForm').onsubmit=async e=>{e.preventDefault();const f=new FormData(e.target);try{await api('/v1/admin/plan',{method:'PUT',headers:{'Content-Type':'application/json'},body:JSON.stringify({price:Number(f.get('price')),duration_days:Number(f.get('duration_days')),enabled:f.has('enabled')})});$('#planMessage').textContent='تنظیمات ذخیره شد.'}catch(err){$('#planMessage').textContent=err.message}};
async function loadMedia(){const data=await api('/v1/admin/media');const list=$('#mediaList');list.replaceChildren();for(const m of data){const button=document.createElement('button');button.type='button';button.className='secondary media-item';button.title='انتخاب تصویر برای رکورد در حال ویرایش';const img=document.createElement('img');img.src=m.url;img.alt=m.file_name;const name=document.createElement('small');name.textContent=m.file_name;button.append(img,name);button.onclick=()=>{const root=$('#recordFields'),icon=root.querySelector('[data-column="icon"],[data-column="image"]'),field=root.querySelector('[data-column="imageUrls"],[data-column="imagesUrl"]');if(icon){icon.value=m.url;$('#mediaMessage').textContent='تصویر برای آیکون انتخاب شد.';return}if(!field||field.type==='hidden'){ $('#mediaMessage').textContent='ابتدا فیلد آیکون یا فهرست تصاویر یک رکورد را باز کنید.';return}const values=field.value.split(/\r?\n/).map(x=>x.trim()).filter(Boolean);if(!values.includes(m.url))values.push(m.url);field.value=values.join('\n');$('#mediaMessage').textContent='نشانی تصویر به فهرست افزوده شد.'};list.append(button)}}$('#mediaForm').onsubmit=async e=>{e.preventDefault();try{const result=await api('/v1/admin/media',{method:'POST',body:new FormData(e.target)});$('#mediaMessage').textContent=result.url+' · '+result.sha256;await loadMedia()}catch(err){$('#mediaMessage').textContent=err.message}};
(async()=>{try{await api('/v1/admin/session');showApp();await Promise.all([loadTables(),refreshStatus(),loadPlan(),loadMedia()])}catch{showLogin()}})();
</script></body></html>`

func checkAdminPassword(password, encoded string) bool {
	// PHP password_hash() emits $2y$ hashes; the y prefix uses the same bcrypt
	// algorithm as Go's supported 2a format.
	if strings.HasPrefix(encoded, "$2y$") {
		encoded = "$2a$" + strings.TrimPrefix(encoded, "$2y$")
	}
	cost, err := bcrypt.Cost([]byte(encoded))
	return err == nil && cost <= 14 && bcrypt.CompareHashAndPassword([]byte(encoded), []byte(password)) == nil
}

func (s *Server) publishContent(w http.ResponseWriter, r *http.Request) {
	r.Body = http.MaxBytesReader(w, r.Body, 20<<20)
	requestBody, err := io.ReadAll(r.Body)
	if err != nil {
		writeError(w, 400, "invalid content document")
		return
	}
	var request struct {
		Content json.RawMessage `json:"content"`
	}
	if len(strings.TrimSpace(string(requestBody))) > 0 {
		if json.Unmarshal(requestBody, &request) != nil {
			writeError(w, 400, "invalid content document")
			return
		}
	}

	tx, err := s.db.BeginTx(r.Context(), nil)
	if err != nil {
		writeError(w, 503, "service unavailable")
		return
	}
	defer tx.Rollback()
	var content map[string]any
	if len(request.Content) == 0 {
		for _, table := range publishableTableNames {
			query := "UPDATE `" + table + "` SET `isPublish`=1"
			if table == "Method" {
				tehran, loadErr := time.LoadLocation("Asia/Tehran")
				if loadErr != nil {
					tehran = time.FixedZone("Asia/Tehran", 3*60*60+30*60)
				}
				query = "UPDATE `Method` SET `isPublish`=1,`date`=?"
				if _, err = tx.ExecContext(r.Context(), query, time.Now().In(tehran).Format("2006-01-02-03:04:05")); err != nil {
					_ = tx.Rollback()
					s.recordPublishEvent(r, "failed", "publishing content failed", "")
					writeError(w, 503, "content could not be published")
					return
				}
				continue
			}
			if _, err = tx.ExecContext(r.Context(), query); err != nil {
				_ = tx.Rollback()
				s.recordPublishEvent(r, "failed", "publishing content failed", "")
				writeError(w, 503, "content could not be published")
				return
			}
		}
		content, err = BuildPublishedContent(r.Context(), tx, s.cfg.PublicAPIURL)
		if err != nil {
			_ = tx.Rollback()
			s.recordPublishEvent(r, "failed", "content snapshot build failed", "")
			writeError(w, 503, "content snapshot could not be built")
			return
		}
	} else if json.Unmarshal(request.Content, &content) != nil {
		writeError(w, 400, "invalid content document")
		return
	}
	methods, ok := content["methods"].([]any)
	if !ok || len(methods) == 0 {
		writeError(w, 400, "content must include methods")
		return
	}
	// Apply the same cleanup to explicitly supplied documents and snapshots
	// built from the database.
	stripLegacyPurchaseFields(content)
	cleaned, err := json.Marshal(content)
	if err != nil {
		writeError(w, 400, "invalid content document")
		return
	}
	cleaned = mediaIDInURL.ReplaceAll(cleaned, []byte(strings.TrimRight(s.cfg.PublicAPIURL, "/")+"/v1/media/$1"))
	cleaned, err = medialib.RewriteLegacyUploadURLs(cleaned, s.cfg.PublicAPIURL)
	if err != nil {
		_ = tx.Rollback()
		s.recordPublishEvent(r, "failed", "legacy media URL validation failed", "")
		writeError(w, 422, "content contains an invalid legacy media URL")
		return
	}
	if err = s.validateContentMedia(r, cleaned); err != nil {
		_ = tx.Rollback()
		s.recordPublishEvent(r, "failed", "media validation failed", "")
		writeError(w, 422, "content references an unavailable media asset")
		return
	}
	var versionValue any
	if json.Unmarshal(cleaned, &versionValue) != nil {
		writeError(w, 400, "invalid content document")
		return
	}
	stripMethodDates(versionValue)
	versionJSON, err := json.Marshal(versionValue)
	if err != nil {
		writeError(w, 400, "invalid content document")
		return
	}
	versionHash := sha256.Sum256(versionJSON)
	version := hex.EncodeToString(versionHash[:])
	if err = syncPublicIcons(r.Context(), tx, content); err != nil {
		_ = tx.Rollback()
		s.recordPublishEvent(r, "failed", "public icon registration failed", version)
		writeError(w, 503, "content could not be published")
		return
	}
	var compressed bytes.Buffer
	gz := gzip.NewWriter(&compressed)
	if _, err = gz.Write(cleaned); err == nil {
		err = gz.Close()
	} else {
		_ = gz.Close()
	}
	if err != nil {
		writeError(w, 500, "content could not be compressed")
		return
	}
	now := time.Now().UTC().Format("2006-01-02 15:04:05")
	if _, err = tx.ExecContext(r.Context(), `INSERT INTO ManaContent(singleton,version,contentJson,contentGzip,publishedAt) VALUES(1,?,?,?,?) ON CONFLICT(singleton) DO UPDATE SET version=excluded.version,contentJson=excluded.contentJson,contentGzip=excluded.contentGzip,publishedAt=excluded.publishedAt`, version, cleaned, compressed.Bytes(), now); err == nil {
		_, err = tx.ExecContext(r.Context(), `INSERT INTO ManaContentPublishEvents(version,status,message,createdAt) VALUES(?,'published','content published',?)`, version, now)
	}
	if err != nil {
		_ = tx.Rollback()
		s.recordPublishEvent(r, "failed", "database publish failed", version)
		writeError(w, 503, "content could not be published")
		return
	}
	if err = writeContentArtifacts(r.Context(), tx, s.cfg.DataDir, version, cleaned, compressed.Bytes()); err != nil {
		_ = tx.Rollback()
		_ = EnsureContentArtifacts(context.Background(), s.db, s.cfg.DataDir)
		s.recordPublishEvent(r, "failed", "content artifact generation failed", version)
		writeError(w, 503, "content could not be published")
		return
	}
	if err = tx.Commit(); err != nil {
		_ = EnsureContentArtifacts(context.Background(), s.db, s.cfg.DataDir)
		s.recordPublishEvent(r, "failed", "database publish failed", version)
		writeError(w, 503, "content could not be published")
		return
	}
	writeJSON(w, http.StatusOK, map[string]any{"status": "success", "version": version, "published_at": now, "method_count": len(methods)})
}

func syncPublicIcons(ctx context.Context, tx *sql.Tx, content map[string]any) error {
	methods, _ := content["methods"].([]any)
	if _, err := tx.ExecContext(ctx, `DELETE FROM ManaPublicIcons`); err != nil {
		return err
	}
	seen := map[string]bool{}
	for _, raw := range methods {
		method, ok := raw.(map[string]any)
		if !ok {
			continue
		}
		icon, ok := method["icon"].(string)
		if !ok {
			continue
		}
		match := anyMediaURL.FindStringSubmatch(icon)
		if len(match) != 2 {
			continue
		}
		id := strings.ToLower(match[1])
		if seen[id] {
			continue
		}
		if _, err := tx.ExecContext(ctx, `INSERT INTO ManaPublicIcons(mediaId) VALUES(?)`, id); err != nil {
			return err
		}
		seen[id] = true
	}
	return nil
}

func (s *Server) validateContentMedia(r *http.Request, body []byte) error {
	for _, match := range anyMediaURL.FindAllSubmatch(body, -1) {
		id := strings.ToLower(string(match[1]))
		var name string
		if err := s.db.QueryRowContext(r.Context(), `SELECT fileName FROM MediaAssets WHERE id=?`, id).Scan(&name); err != nil {
			return err
		}
		if filepath.Base(name) != name {
			return errors.New("unsafe media filename")
		}
		if _, err := os.Stat(filepath.Join(s.cfg.DataDir, "media", name)); err != nil {
			return err
		}
	}
	return nil
}

func (s *Server) recordPublishEvent(r *http.Request, status, message, version string) {
	_, _ = s.db.ExecContext(r.Context(), `INSERT INTO ManaContentPublishEvents(version,status,message,createdAt) VALUES(?,?,?,?)`, nullIfEmpty(version), status, message, time.Now().UTC().Format("2006-01-02 15:04:05"))
}

func stripMethodDates(value any) {
	root, ok := value.(map[string]any)
	if !ok {
		return
	}
	methods, ok := root["methods"].([]any)
	if !ok {
		return
	}
	for _, raw := range methods {
		if method, ok := raw.(map[string]any); ok {
			delete(method, "date")
		}
	}
}

func (s *Server) publishStatus(w http.ResponseWriter, r *http.Request) {
	rows, err := s.db.QueryContext(r.Context(), `SELECT id,COALESCE(version,''),status,message,createdAt FROM ManaContentPublishEvents ORDER BY id DESC LIMIT 50`)
	if err != nil {
		writeError(w, 503, "service unavailable")
		return
	}
	defer rows.Close()
	type event struct {
		ID        int64  `json:"id"`
		Version   string `json:"version"`
		Status    string `json:"status"`
		Message   string `json:"message"`
		CreatedAt string `json:"created_at"`
	}
	items := make([]event, 0)
	for rows.Next() {
		var item event
		if err = rows.Scan(&item.ID, &item.Version, &item.Status, &item.Message, &item.CreatedAt); err != nil {
			writeError(w, 503, "service unavailable")
			return
		}
		items = append(items, item)
	}
	if err = rows.Err(); err != nil {
		writeError(w, 503, "service unavailable")
		return
	}
	pending := make(map[string]int64)
	for _, table := range publishableTableNames {
		var count int64
		if err = s.db.QueryRowContext(r.Context(), "SELECT COUNT(*) FROM `"+table+"` WHERE `isPublish`<>1 OR `isPublish` IS NULL").Scan(&count); err != nil {
			writeError(w, 503, "service unavailable")
			return
		}
		if count > 0 {
			pending[table] = count
		}
	}
	var publishedVersion, publishedAt string
	_ = s.db.QueryRowContext(r.Context(), `SELECT version,publishedAt FROM ManaContent WHERE singleton=1`).Scan(&publishedVersion, &publishedAt)
	writeJSON(w, 200, map[string]any{"events": items, "pending": pending, "published_version": publishedVersion, "published_at": publishedAt})
}

func (s *Server) updatePlan(w http.ResponseWriter, r *http.Request) {
	var plan struct {
		Price        int64 `json:"price"`
		DurationDays int64 `json:"duration_days"`
		Enabled      bool  `json:"enabled"`
	}
	if json.NewDecoder(http.MaxBytesReader(w, r.Body, 4096)).Decode(&plan) != nil || plan.Price < 0 || plan.Price > 1_000_000_000_000 || plan.DurationDays < 1 || plan.DurationDays > 3650 {
		writeError(w, 400, "invalid plan")
		return
	}
	enabled := 0
	if plan.Enabled {
		enabled = 1
	}
	if _, err := s.db.ExecContext(r.Context(), `UPDATE AppPlan SET price=?,durationDays=?,enabled=? WHERE id=1`, plan.Price, plan.DurationDays, enabled); err != nil {
		writeError(w, 503, "service unavailable")
		return
	}
	writeJSON(w, 200, map[string]string{"status": "success"})
}

func (s *Server) uploadMedia(w http.ResponseWriter, r *http.Request) {
	r.Body = http.MaxBytesReader(w, r.Body, 15<<20)
	file, _, err := r.FormFile("file")
	if err != nil {
		writeError(w, 400, "image file required")
		return
	}
	defer file.Close()
	data, err := io.ReadAll(io.LimitReader(file, (15<<20)+1))
	if err != nil || len(data) == 0 || len(data) > 15<<20 {
		writeError(w, 413, "image is too large")
		return
	}
	mimeType := http.DetectContentType(data)
	extension := map[string]string{"image/jpeg": ".jpg", "image/png": ".png"}[mimeType]
	if extension == "" {
		writeError(w, 415, "only JPEG and PNG images are supported")
		return
	}
	configuration, _, decodeErr := image.DecodeConfig(bytes.NewReader(data))
	if decodeErr != nil || configuration.Width < 1 || configuration.Height < 1 || int64(configuration.Width)*int64(configuration.Height) > 30_000_000 {
		writeError(w, 415, "invalid or oversized image")
		return
	}
	id := randomHex(16)
	name := id + extension
	dir := filepath.Join(s.cfg.DataDir, "media")
	if err = os.MkdirAll(dir, 0700); err != nil {
		writeError(w, 503, "media storage unavailable")
		return
	}
	temporary, err := os.CreateTemp(dir, ".upload-*")
	if err != nil {
		writeError(w, 503, "media storage unavailable")
		return
	}
	if _, err = temporary.Write(data); err == nil {
		err = temporary.Sync()
	}
	if closeErr := temporary.Close(); err == nil {
		err = closeErr
	}
	if err == nil {
		err = os.Rename(temporary.Name(), filepath.Join(dir, name))
	}
	if err != nil {
		_ = os.Remove(temporary.Name())
		writeError(w, 503, "media storage unavailable")
		return
	}
	hash := sha256.Sum256(data)
	_, err = s.db.ExecContext(r.Context(), `INSERT INTO MediaAssets(id,fileName,mimeType,sha256,size,createdAt) VALUES(?,?,?,?,?,?)`, id, name, mimeType, hex.EncodeToString(hash[:]), len(data), time.Now().UTC().Format("2006-01-02 15:04:05"))
	if err != nil {
		_ = os.Remove(filepath.Join(dir, name))
		writeError(w, 503, "media could not be registered")
		return
	}
	writeJSON(w, 201, map[string]any{"id": id, "url": strings.TrimRight(s.cfg.PublicAPIURL, "/") + "/v1/media/" + id, "sha256": hex.EncodeToString(hash[:]), "size": len(data), "type": mimeType})
}

func (s *Server) adminMediaList(w http.ResponseWriter, r *http.Request) {
	rows, err := s.db.QueryContext(r.Context(), `SELECT id,fileName,mimeType,sha256,size,createdAt FROM MediaAssets ORDER BY createdAt DESC LIMIT 2000`)
	if err != nil {
		writeError(w, 503, "media list unavailable")
		return
	}
	defer rows.Close()
	type asset struct {
		ID        string `json:"id"`
		FileName  string `json:"file_name"`
		Type      string `json:"type"`
		SHA256    string `json:"sha256"`
		Size      int64  `json:"size"`
		CreatedAt string `json:"created_at"`
		URL       string `json:"url"`
	}
	items := make([]asset, 0)
	for rows.Next() {
		var item asset
		if err = rows.Scan(&item.ID, &item.FileName, &item.Type, &item.SHA256, &item.Size, &item.CreatedAt); err != nil {
			writeError(w, 503, "media list unavailable")
			return
		}
		item.URL = strings.TrimRight(s.cfg.PublicAPIURL, "/") + "/v1/media/" + item.ID
		items = append(items, item)
	}
	if err = rows.Err(); err != nil {
		writeError(w, 503, "media list unavailable")
		return
	}
	writeJSON(w, 200, items)
}

func androidAPKName() string {
	name := os.Getenv("MANA_ANDROID_APK_FILE")
	if name == "" {
		return "mana-app-1.8.apk"
	}
	if !regexp.MustCompile(`^[A-Za-z0-9][A-Za-z0-9._-]*\.apk$`).MatchString(name) {
		return ""
	}
	return name
}

func (s *Server) androidUpdate(w http.ResponseWriter, r *http.Request) {
	name := androidAPKName()
	path := filepath.Join(s.cfg.DataDir, "releases", name)
	info, err := os.Stat(path)
	available := name != "" && err == nil && info.Mode().IsRegular() && info.Size() > 1024
	mode, versionCode, versionName := "optional", 9, "1.8"
	if raw := os.Getenv("MANA_ANDROID_UPDATE_MODE"); raw == "required" || raw == "retired" {
		mode = raw
	}
	if raw := os.Getenv("MANA_ANDROID_VERSION_CODE"); raw != "" {
		if n, parseErr := strconv.Atoi(raw); parseErr == nil && n >= 8 {
			versionCode = n
		}
	}
	if raw := os.Getenv("MANA_ANDROID_VERSION_NAME"); raw != "" {
		versionName = raw
	}
	if !available {
		if mode != "retired" {
			mode = "optional"
		}
		versionCode = 8
		versionName = "1.7-independent"
	}
	force := mode == "required" || mode == "retired"
	link := strings.TrimRight(s.cfg.PublicAPIURL, "/") + "/products/teb-soozani/download.php"
	writeJSON(w, 200, map[string]any{"mode": mode, "forceEnable": force, "skipEnable": !force, "msgFa": os.Getenv("MANA_ANDROID_UPDATE_MSG_FA"), "msgEn": os.Getenv("MANA_ANDROID_UPDATE_MSG_EN"), "link": link, "lastVC": versionCode, "versionName": versionName})
}

func (s *Server) iosUpdate(w http.ResponseWriter, _ *http.Request) {
	writeJSON(w, 200, map[string]any{"forceEnable": true, "skipEnable": false, "msgFa": "لطفا برنامه خود را بروزرسانی کنید", "msgEn": "Please update your app.", "link": "http://google.com", "lastVC": 1})
}

func (s *Server) androidDownload(w http.ResponseWriter, r *http.Request) {
	name := androidAPKName()
	path := filepath.Join(s.cfg.DataDir, "releases", name)
	info, err := os.Stat(path)
	available := name != "" && err == nil && info.Mode().IsRegular() && info.Size() > 1024
	if r.URL.Query().Get("download") == "1" {
		if !available {
			http.Error(w, "نسخهٔ جدید هنوز برای دریافت آماده نشده است.", http.StatusNotFound)
			return
		}
		w.Header().Set("Content-Type", "application/vnd.android.package-archive")
		w.Header().Set("Content-Disposition", fmt.Sprintf(`attachment; filename="%s"`, name))
		w.Header().Set("X-Content-Type-Options", "nosniff")
		w.Header().Set("Cache-Control", "no-store")
		http.ServeFile(w, r, path)
		return
	}
	w.Header().Set("Content-Type", "text/html; charset=utf-8")
	w.Header().Set("X-Content-Type-Options", "nosniff")
	w.Header().Set("Cache-Control", "no-store")
	if !available {
		fmt.Fprint(w, `<!doctype html><html lang="fa" dir="rtl"><meta charset="utf-8"><meta name="viewport" content="width=device-width"><title>به‌روزرسانی اپلیکیشن مانا</title><body style="font-family:Tahoma,sans-serif;background:#f5f6fa;color:#30313a;display:grid;place-items:center;min-height:90vh"><main style="background:white;padding:2rem;border-radius:1rem;text-align:center"><h1>اپلیکیشن مانای دکتر شیرمردی</h1><p>نسخهٔ جدید هنوز برای دریافت روی سایت قرار نگرفته است.</p><p>لطفاً کمی بعد دوباره بررسی کنید.</p></main></body></html>`)
		return
	}
	fmt.Fprint(w, `<!doctype html><html lang="fa" dir="rtl"><meta charset="utf-8"><meta name="viewport" content="width=device-width"><title>به‌روزرسانی اپلیکیشن مانا</title><body style="font-family:Tahoma,sans-serif;background:#f5f6fa;color:#30313a;display:grid;place-items:center;min-height:90vh"><main style="background:white;padding:2rem;border-radius:1rem;text-align:center"><h1>اپلیکیشن مانای دکتر شیرمردی</h1><p>نسخهٔ جدید برنامه آمادهٔ نصب است.</p><a href="?download=1">دریافت نسخهٔ جدید</a><p>پس از دریافت، فایل را باز کنید و نصب را تأیید کنید.</p></main></body></html>`)
}
