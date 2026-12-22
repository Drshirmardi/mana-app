let usersOffset=0, usersTotal=0, selectedUser='', selectedExpiry='', usersRequest=0, detailRequest=0;
const usersPageSize=25;
const userStatusLabels={active:'فعال',scheduled:'زمان‌بندی‌شده',expired:'پایان‌یافته',none:'بدون اشتراک'};
const userSourceLabels={current:'سوابق فعلی',legacy_account:'حساب قدیمی',legacy_payment:'خرید قدیمی',legacy_login:'درخواست کد قدیمی'};
function userText(value){return value===null||value===undefined||value===''?'—':String(value)}
function normalizeUserDigits(value){return value.replace(/[۰-۹٠-٩]/g,c=>String(c.charCodeAt(0)-(c>='۰'&&c<='۹'?0x6f0:0x660)))}
function userError(error){const messages={'user not found':'کاربر پیدا نشد.','invalid subscription change':'اطلاعات تغییر اشتراک معتبر نیست.','no current subscription to expire':'اشتراک فعالی برای پایان دادن وجود ندارد.','invalid existing subscription dates':'تاریخ اشتراک موجود نیاز به بررسی دارد.','subscription changed; reload user':'اشتراک هم‌زمان تغییر کرده است. جزئیات را دوباره بررسی کنید.'};return messages[error.message]||'دریافت یا ذخیره اطلاعات انجام نشد. دوباره تلاش کنید.'}
function setAdminPreview(image,value){
  const match=typeof value==='string'&&value.match(/\/(?:v1\/media|products\/teb-soozani\/media\/serve)\/([a-f0-9]{32})(?:[?#]|$)/i);
  const unavailable=()=>{const label=document.createElement('span');label.className='media-unavailable';label.textContent='تصویر در دسترس نیست';image.replaceWith(label)};
  if(!match){Promise.resolve().then(unavailable);return}
  image.loading='lazy';image.decoding='async';
  image.onerror=unavailable;
  image.src='/v1/media/'+match[1].toLowerCase();
}
function clearUsersWorkspace(){
  usersRequest++;detailRequest++;selectedUser='';selectedExpiry='';usersOffset=0;usersTotal=0;
  $('#userRows').replaceChildren();$('#userDetail').classList.add('hidden');
  for(const id of ['userSummary','userOrders','userTransactions','userLegacyPayments','userChanges'])$('#'+id).replaceChildren();
  $('#userDetailMessage').textContent='یک کاربر را از فهرست انتخاب کنید.';
  $('#userListMessage').textContent='';$('#userSearchForm').reset();$('#userSubscriptionForm').reset();
  showAdminWorkspace(false);
}
function showAdminWorkspace(users){
  $('#contentWorkspace').classList.toggle('hidden',users);$('#usersWorkspace').classList.toggle('hidden',!users);
  $('#contentTab').className=users?'secondary':'';$('#usersTab').className=users?'':'secondary';
  $('#contentTab').setAttribute('aria-pressed',String(!users));$('#usersTab').setAttribute('aria-pressed',String(users));
}
$('#contentTab').onclick=()=>showAdminWorkspace(false);
$('#usersTab').onclick=()=>{showAdminWorkspace(true);loadUsers()};
async function loadUsers(){
  const request=++usersRequest, message=$('#userListMessage');message.textContent='در حال دریافت…';
  const search=normalizeUserDigits($('#userSearch').value.trim()), status=$('#userStatusFilter').value;
  try{
    const data=await api('/v1/admin/users?'+new URLSearchParams({search,status,limit:usersPageSize,offset:usersOffset}));
    if(request!==usersRequest)return;
    usersTotal=data.total;const body=$('#userRows');body.replaceChildren();
    for(const user of data.users){
      const row=document.createElement('tr');
      for(const value of [user.phone,userStatusLabels[user.subscription_status]||user.subscription_status,user.expires_at]){
        const cell=document.createElement('td');cell.textContent=userText(value);row.append(cell);
      }
      const cell=document.createElement('td'), button=document.createElement('button');button.type='button';button.className='secondary';button.textContent='جزئیات';button.onclick=()=>loadUserDetail(user.phone);cell.append(button);row.append(cell);body.append(row);
    }
    message.textContent=usersTotal.toLocaleString('fa-IR')+' کاربر';
    $('#userPage').textContent=usersTotal?((usersOffset+1)+' تا '+Math.min(usersOffset+usersPageSize,usersTotal)): '—';
    $('#usersPrev').disabled=usersOffset===0;$('#usersNext').disabled=usersOffset+usersPageSize>=usersTotal;
  }catch(error){if(request===usersRequest){$('#userRows').replaceChildren();message.textContent=userError(error)}}
}
$('#userSearchForm').onsubmit=e=>{e.preventDefault();usersOffset=0;loadUsers()};
$('#usersPrev').onclick=()=>{usersOffset=Math.max(0,usersOffset-usersPageSize);loadUsers()};
$('#usersNext').onclick=()=>{if(usersOffset+usersPageSize<usersTotal){usersOffset+=usersPageSize;loadUsers()}};
function drawUserHistory(selector,items,fields){
  const root=$(selector);root.replaceChildren();
  if(!items.length){root.textContent='سابقه‌ای وجود ندارد.';return}
  const table=document.createElement('table');table.className='user-table';
  const head=table.createTHead().insertRow();
  for(const [,label] of fields){const th=document.createElement('th');th.textContent=label;head.append(th)}
  const body=table.createTBody();
  for(const item of items){const row=body.insertRow();for(const [key] of fields){const cell=row.insertCell();cell.textContent=userText(item[key])}}
  root.append(table);
}
async function loadUserDetail(phone){
  selectedUser=phone;const request=++detailRequest;
  $('#userDetail').classList.add('hidden');$('#userDetailMessage').textContent='در حال دریافت جزئیات…';
  try{
    const data=await api('/v1/admin/users/'+encodeURIComponent(phone));if(request!==detailRequest)return;
    const u=data.user;selectedExpiry=u.expires_at||'';
    $('#userSummary').textContent='موبایل: '+u.phone+'\nمنبع: '+(userSourceLabels[u.source]||u.source)+'\nاولین سابقه: '+userText(u.first_seen)+'\nوضعیت: '+(userStatusLabels[u.subscription_status]||u.subscription_status)+'\nشروع: '+userText(u.starts_at)+'\nپایان: '+userText(u.expires_at);
    drawUserHistory('#userOrders',data.orders,[['orderId','شناسه'],['status','وضعیت'],['amount','مبلغ'],['currency','واحد'],['createdAt','زمان']]);
    drawUserHistory('#userTransactions',data.transactions,[['provider','درگاه'],['status','وضعیت'],['amount','مبلغ'],['createdAt','زمان']]);
    drawUserHistory('#userLegacyPayments',data.legacy_payments,[['sku','محصول'],['price','مبلغ'],['purchaseState','وضعیت'],['purchaseTime','زمان']]);
    drawUserHistory('#userChanges',data.changes,[['action','عملیات'],['previousExpiresAt','پایان قبلی'],['newExpiresAt','پایان جدید'],['reason','دلیل'],['createdAt','زمان']]);
    $('#userSubscriptionForm').reset();$('#userDetailMessage').textContent='';$('#userDetail').classList.remove('hidden');return true;
  }catch(error){if(request===detailRequest)$('#userDetailMessage').textContent=userError(error)}
  return false;
}
$('#userSubscriptionForm').onsubmit=async e=>{
  e.preventDefault();const phone=selectedUser, action=e.submitter?.value, form=e.target, fields=new FormData(form);
  if(!phone||!['extend','expire'].includes(action))return;
  if(action==='expire'&&!confirm('اشتراک این کاربر همین حالا پایان یابد؟'))return;
  const buttons=[...form.querySelectorAll('button')];buttons.forEach(b=>b.disabled=true);
  try{
    await api('/v1/admin/users/'+encodeURIComponent(phone)+'/subscription',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({action,days:Number(fields.get('days')),reason:fields.get('reason'),expected_expires_at:selectedExpiry})});
    await loadUsers();if(selectedUser===phone){const loaded=await loadUserDetail(phone);if(loaded)$('#userDetailMessage').textContent='اشتراک به‌روزرسانی شد.'}
  }catch(error){if(selectedUser===phone){if(error.message==='subscription changed; reload user')await loadUserDetail(phone);$('#userDetailMessage').textContent=userError(error)}}
  finally{buttons.forEach(b=>b.disabled=false)}
};
