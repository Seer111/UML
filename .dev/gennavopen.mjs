import fs from 'node:fs';
const root='E:/JavaProject/UMLProgram/';
const html=fs.readFileSync(root+'.dev/navpreview.html','utf8');
const js='<script>setTimeout(function(){var hs=document.querySelectorAll(".nav-group-title");for(var i=0;i<hs.length;i++){if(hs[i].textContent.indexOf("会员与组织")>=0){hs[i].click();break;}}},800);</script>';
fs.writeFileSync(root+'.dev/navpreview-open.html', html.replace('</body>', js+'</body>'));
console.log('ok');