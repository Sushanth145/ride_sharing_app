let account, driver, offeredRide, offerTimer;
const rejectedRideIds = new Set();
async function api(path,options={}){const r=await fetch('/api/v1'+path,{...options,headers:{'Content-Type':'application/json',...(options.headers||{})}});const d=await r.json();if(!r.ok)throw new Error(d.message||'Request failed');return d;};const out=(id,t)=>document.getElementById(id).textContent=t;
document.getElementById('auth').onsubmit=async e=>{e.preventDefault();try{account=await api('/auth/register',{method:'POST',body:JSON.stringify({...Object.fromEntries(new FormData(e.target)),role:'DRIVER'})});out('auth-result',`Signed in as ${account.name} (DRIVER)`)}catch(x){out('auth-result',x.message)}};
document.getElementById('login').onclick=async()=>{const e=document.getElementById('auth');try{account=await api('/auth/login',{method:'POST',body:JSON.stringify({email:e.email.value,password:e.password.value})});if(account.role!=='DRIVER')throw new Error('This account is not a driver account');out('auth-result',`Signed in as ${account.name}`);restoreDriver()}catch(x){out('auth-result',x.message)}};
async function restoreDriver(){try{driver=await api(`/drivers/profile?name=${encodeURIComponent(account.name)}`);out('driver-result',`Profile ready: ${driver.id}`);loadDriverLog();}catch(x){out('driver-result','Create your driver profile to receive rides');}}
document.getElementById('driver').onsubmit=async e=>{e.preventDefault();if(!account)return out('driver-result','Register or sign in first');try{const f=Object.fromEntries(new FormData(e.target));driver=await api('/drivers',{method:'POST',body:JSON.stringify({name:account.name,...f,rating:+f.rating})});out('driver-result',`Profile ready: ${driver.id}`);loadDriverLog()}catch(x){out('driver-result',x.message)}};
document.getElementById('location').onclick=async()=>{if(!driver)return out('driver-result','Create your driver profile first');try{driver=await api(`/drivers/${driver.id}/location`,{method:'PUT',body:JSON.stringify({latitude:17.385,longitude:78.4867})});out('driver-result','Location set to Hyderabad')}catch(x){out('driver-result',x.message)}};
document.getElementById('available').onclick=async()=>{if(!driver)return out('driver-result','Create your driver profile first');try{driver=await api(`/drivers/${driver.id}/status`,{method:'PUT',body:JSON.stringify({status:'AVAILABLE'})});out('driver-result','You are available for rides')}catch(x){out('driver-result',x.message)}};
const modal=document.getElementById('ride-modal');
const offer=document.getElementById('ride-offer');
const offerResult=document.getElementById('ride-offer-result');
const startRide=document.getElementById('start-ride');
const modalActions=document.querySelector('.ride-modal-actions');
const rejectRide=document.createElement('button');
rejectRide.id='reject-ride';
rejectRide.type='button';
rejectRide.className='outline';
rejectRide.textContent='Reject ride';
modalActions.insertBefore(rejectRide,startRide);
const completeRide=document.createElement('button');
completeRide.id='complete-ride';
completeRide.type='button';
completeRide.className='outline';
completeRide.textContent='Complete ride';
completeRide.hidden=true;
modalActions.append(completeRide);
function showOffer(ride){offeredRide=ride;offer.innerHTML=`<strong>Estimated fare ₹${ride.estimatedFare}</strong><span>Pickup: ${ride.pickup.latitude}, ${ride.pickup.longitude}</span><span>Drop: ${ride.drop.latitude}, ${ride.drop.longitude}</span>`;offerResult.textContent='';document.getElementById('accept-ride').hidden=false;rejectRide.hidden=false;startRide.hidden=true;completeRide.hidden=true;modal.hidden=false;}
async function checkForRides(){if(!driver||driver.status!=='AVAILABLE'||offeredRide)return;try{const rides=await api(`/rides/available?driverId=${encodeURIComponent(driver.id)}`);const next=rides.find(ride=>!rejectedRideIds.has(ride.id));if(next)showOffer(next);}catch(x){out('driver-result',x.message)}}
document.getElementById('available').addEventListener('click',()=>{clearInterval(offerTimer);offerTimer=setInterval(checkForRides,3000);checkForRides();});
document.getElementById('accept-ride').onclick=async()=>{if(!offeredRide)return;const button=document.getElementById('accept-ride');button.disabled=true;try{offeredRide=await api(`/rides/${offeredRide.id}/accept`,{method:'POST',body:JSON.stringify({driverId:driver.id})});driver={...driver,status:'BUSY'};button.hidden=true;document.getElementById('reject-ride').hidden=true;startRide.hidden=false;offerResult.textContent='Ride accepted. Start the ride when you are ready.';loadDriverLog();}catch(x){offerResult.textContent=x.message;button.disabled=false;offeredRide=null;checkForRides();}};
rejectRide.onclick=()=>{if(!offeredRide)return;rejectedRideIds.add(offeredRide.id);offeredRide=null;modal.hidden=true;offerResult.textContent='';checkForRides();};
startRide.onclick=async()=>{try{offeredRide=await api(`/rides/${offeredRide.id}/start`,{method:'POST'});offerResult.textContent='Ride started.';startRide.disabled=true;document.getElementById('complete-ride').hidden=false;loadDriverLog();}catch(x){offerResult.textContent=x.message;}};
completeRide.onclick=async()=>{try{offeredRide=await api(`/rides/${offeredRide.id}/complete`,{method:'POST',body:JSON.stringify({durationMinutes:20})});offerResult.textContent='Ride completed.';driver={...driver,status:'AVAILABLE'};loadDriverLog();setTimeout(()=>{modal.hidden=true;offeredRide=null;startRide.disabled=false;completeRide.hidden=true;checkForRides();},1200);}catch(x){offerResult.textContent=x.message;}};
function loadDriverLog(){let log=document.getElementById('driver-log');if(!log){log=document.createElement('ol');log.id='driver-log';const section=document.createElement('section');section.className='activity';section.innerHTML='<div><p class="eyebrow">DRIVER LOG</p><h2>My rides</h2></div>';section.append(log);document.querySelector('main').after(section);}api(`/rides/driver?driverId=${encodeURIComponent(driver.id)}`).then(rides=>{log.innerHTML=rides.length?rides.map(ride=>`<li>Ride ${ride.id.slice(0,8)} · ${ride.status} · ₹${ride.actualFare??ride.estimatedFare}</li>`).join(''):'<li>No accepted rides yet.</li>';}).catch(x=>{log.innerHTML=`<li>${x.message}</li>`;});}
