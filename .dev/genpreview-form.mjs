import fs from 'node:fs';
const root='E:/JavaProject/UMLProgram/.dev/';
let html=fs.readFileSync(root+'preview-list.html','utf8');
const inject='<script>new MutationObserver(function(m,o){var b=document.querySelector("#entity-actions button");if(b){o.disconnect();b.click();}}).observe(document.documentElement,{childList:true,subtree:true});</script>';
html=html.replace('</body>',inject+'\n</body>');
fs.writeFileSync(root+'preview-form.html',html);
console.log('ok');
