const state = { rider: null, driver: null, ride: null, riders: 0, drivers: 0, rides: 0 };
const $ = id => document.getElementById(id);
const log = message => { const row = document.createElement('li'); row.textContent = message; $('log').prepend(row); };
const render = () => {
  $('rider-count').textContent = state.riders;
  $('driver-count').textContent = state.drivers;
  $('ride-count').textContent = state.rides;
  $('current-status').textContent = state.ride?.status ?? '—';
  $('rider-result').textContent = state.rider ? `${state.rider.name} · ${state.rider.id}` : 'No rider selected';
  $('driver-result').textContent = state.driver ? `${state.driver.name} · ${state.driver.status} · ${state.driver.id}` : 'No driver selected';
  $('ride-result').innerHTML = state.ride ? `<strong>${state.ride.status}</strong><span>Ride ${state.ride.id} · Fare: ₹${state.ride.actualFare ?? state.ride.estimatedFare}${state.ride.driverId && state.driver ? `<br>Driver: ${state.driver.name} · ${state.driver.vehicleNumber || 'vehicle not set'} · ${state.driver.licenseNumber}` : ''}</span>` : '<strong>No active ride</strong><span>Create a rider and driver first.</span>';
};
async function request(path, options = {}) {
  const response = await fetch(`/api/v1${path}`, { ...options, headers: { 'Content-Type': 'application/json', ...(options.headers || {}) } });
  const payload = await response.json();
  if (!response.ok) throw new Error(payload.message || 'Request failed');
  return payload;
}
$('rider-form').addEventListener('submit', async e => { e.preventDefault(); try { state.rider = await request('/riders', { method: 'POST', body: JSON.stringify(Object.fromEntries(new FormData(e.target))) }); state.riders++; render(); log(`Rider created: ${state.rider.name}`); } catch (error) { log(`Error: ${error.message}`); } });
$('driver-form').addEventListener('submit', async e => { e.preventDefault(); try { const body = Object.fromEntries(new FormData(e.target)); body.rating = Number(body.rating); state.driver = await request('/drivers', { method: 'POST', body: JSON.stringify(body) }); state.drivers++; render(); log(`Driver created: ${state.driver.name}`); } catch (error) { log(`Error: ${error.message}`); } });
$('location-btn').addEventListener('click', async () => { if (!state.driver) return log('Create a driver first.'); try { state.driver = await request(`/drivers/${state.driver.id}/location`, { method: 'PUT', body: JSON.stringify({ latitude: 17.385, longitude: 78.4867 }) }); render(); log('Driver location updated to Hyderabad.'); } catch (error) { log(`Error: ${error.message}`); } });
$('available-btn').addEventListener('click', async () => { if (!state.driver) return log('Create a driver first.'); try { state.driver = await request(`/drivers/${state.driver.id}/status`, { method: 'PUT', body: JSON.stringify({ status: 'AVAILABLE' }) }); render(); log('Driver is now AVAILABLE.'); } catch (error) { log(`Error: ${error.message}`); } });
$('ride-form').addEventListener('submit', async e => { e.preventDefault(); if (!state.rider) return log('Create a rider first.'); try { const f = Object.fromEntries(new FormData(e.target)); state.ride = await request('/rides', { method: 'POST', headers: { 'Idempotency-Key': crypto.randomUUID() }, body: JSON.stringify({ riderId: state.rider.id, pickup: { latitude: Number(f.pickupLat), longitude: Number(f.pickupLng) }, drop: { latitude: Number(f.dropLat), longitude: Number(f.dropLng) } }) }); state.rides++; render(); log(`Ride requested: ${state.ride.id}`); } catch (error) { log(`Error: ${error.message}`); } });
async function rideAction(action, body) { if (!state.ride) return log('Create a ride first.'); try { state.ride = await request(`/rides/${state.ride.id}/${action}`, { method: 'POST', ...(body && { body: JSON.stringify(body) }) }); render(); log(`Ride updated: ${state.ride.status}`); } catch (error) { log(`Error: ${error.message}`); } }
$('accept-btn').addEventListener('click', () => { if (!state.driver) return log('Create a driver first.'); rideAction('accept', { driverId: state.driver.id }); });
$('start-btn').addEventListener('click', () => rideAction('start'));
$('complete-btn').addEventListener('click', () => rideAction('complete', { durationMinutes: 20 }));
$('cancel-btn').addEventListener('click', () => rideAction('cancel'));
fetch('/actuator/health').then(r => r.json()).then(data => { $('api-status').textContent = data.status; }).catch(() => { $('api-status').textContent = 'offline'; });
request('/riders/count').then(count => { state.riders = count; render(); }).catch(error => log(`Could not load rider count: ${error.message}`));
render();
