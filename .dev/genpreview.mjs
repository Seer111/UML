import fs from 'node:fs';
const root='E:/JavaProject/UMLProgram/.dev/';
let html=fs.readFileSync('E:/JavaProject/UMLProgram/src/main/resources/static/index.html','utf8');
html=html.replaceAll('/assets/','assets/');
const fx={ '/api/auth/me': JSON.parse(fs.readFileSync(root+'me.json','utf8')), '/api/dashboard': JSON.parse(fs.readFileSync(root+'dash.json','utf8')), '/api/todos': JSON.parse(fs.readFileSync(root+'todos.json','utf8')), '/api/notifications/unread-count': JSON.parse(fs.readFileSync(root+'unread.json','utf8')) };
const stub='<script>window.__FIX='+JSON.stringify(fx)+';window.fetch=async function(u,o){var k=String(u).split("?")[0];var v=window.__FIX[k]||{code:0,message:"ok",data:{items:[],total:0}};return {ok:true,status:200,headers:{get:function(){return "application/json";}},json:async function(){return v;},text:async function(){return JSON.stringify(v);}};};</script>';
html=html.replace('<script src="assets/app.js"></script>', stub+'\n  <script src="assets/app.js"></script>');
fs.writeFileSync(root+'preview.html',html);
console.log('ok');
