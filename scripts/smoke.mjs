// Local coursework database only. Creates one appointment and cancels it.
import assert from 'node:assert/strict';
const port = Number(process.env.SERVER_PORT || 8086);
const base = 'http://127.0.0.1:' + port;
const password = process.env.DEMO_PASSWORD;
assert(password, 'Set DEMO_PASSWORD for the synthetic accounts.');
let cookie = '';
async function request(path, body, json = false) {
  const headers = {Cookie: cookie};
  if (json) headers['Content-Type'] = 'application/json';
  const result = await fetch(base + path, {
    method: body ? 'POST' : 'GET', redirect: 'manual', headers,
    body: body ? (json ? JSON.stringify(body) : new URLSearchParams(body)) : undefined
  });
  const next = result.headers.getSetCookie().find(s => s.startsWith('JSESSIONID='));
  if (next) cookie = next.split(';')[0];
  const text = await result.text();
  console.log(result.status, path.split('?')[0]);
  assert(result.status < 500, path);
  return {text, status:result.status, json:()=>JSON.parse(text)};
}
async function login(username) {
  cookie = '';
  const response = await request('/login', {username, password});
  assert.equal(response.json().result, 'success', username);
  assert((await request('/main')).text.includes(username), 'dashboard');
}
const blocked = result => [302,303,401,403].includes(result.status);
assert((await request('/')).text.includes('课程大作业'));
assert((await request('/index')).text.includes('课程大作业'));
assert(blocked(await request('/admin/userPage')));
assert.notEqual((await request('/login',{username:'demo-user1', password:password+'-wrong'})).json().result,'success');
await login('demo-admin');
assert.equal((await request('/admin/userPage')).status, 200);
await login('demo-doctor1');
assert.equal((await request('/user/apply/applyListDoctor')).status, 200);
const queue = (await request('/user/apply/getAllByLimitDoctor', {limit:20})).json();
assert(queue.rows.length && queue.rows.every(a => a.doctorId === 2));
await login('demo-user1');
assert(blocked(await request('/admin/userPage')));
const url = '/user/apply/';
assert.equal((await request(url+'applyList')).status,200);
assert.equal((await request(url+'getAllDepartments')).json().data.length,10);
assert((await request(url+'getAllByLimit', {limit:20})).json().data.every(a=>a.userId===10));
const record = (await request(url+'getCurrentUserPets')).json().data;
assert(!('password' in record.user));
assert(record.pets.length > 0);
const doctors = (await request(url+'getDoctorsByDepartment?departmentId=1')).json().data;
assert(doctors.length && !('password' in doctors[0]));
const day = new Date(Date.now()+86400000+8*3600000).toISOString().slice(0,10);
const form = {doctorId: doctors[0].id, petId: record.pets[0].id, appTime:day+' 15:00:00', info:'Course demo', phone:record.user.phone};
assert.equal((await request(url+'getBookedTimeSlots?doctorId=2&date='+day)).json().code,0);
const post = async data => (await request(url+'doAdd',data,true)).json();
assert.equal((await post({...form, petId:2})).status,'error','ownership');
assert.equal((await post({...form,appTime:'2001-01-01 12:00:00'})).status,'error','past date');
const booked = await post(form);
assert.equal(booked.status,'success','booking');
assert.equal((await post(form)).status,'error','duplicate');
assert(booked.appointmentId);
assert((await request(url+'getAppointmentDetail?id='+booked.appointmentId)).json().success);
const cancellation = await request(url+'cancelAppointment',{id:booked.appointmentId});
assert.equal(cancellation.text,'SUCCESS');
console.log('Booking and cancellation checks passed');
