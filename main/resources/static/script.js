


function checkLogin() {
    const user = document.getElementById('username').value;
    const pass = document.getElementById('password').value;
    const role = document.querySelector('input[name="role"]:checked').value;

    if (user === "admin" && pass === "1234") {
      localStorage.setItem("userRole", role);
        localStorage.setItem("userName", user);
        window.location.href = "/"; 
        alert("Login Successful as " + role);
    } else {
        document.getElementById('errorMsg').style.display = "block";
    }
}



function generateBatch() {
    const deptSelect = document.getElementById("dept");
    const batchSelect = document.getElementById("batch");

    // safety check
    if (!deptSelect || !batchSelect) return;

    const dept = deptSelect.value;

    batchSelect.innerHTML = '<option value="">Select Batch</option>';

    if (!dept) return;

    // last 10–15 batch generate (recommended)
    const currentYear = new Date().getFullYear();

    for (let i = currentYear - 15; i <= currentYear; i++) {
        let shortYear = i.toString().slice(-2);
        let option = document.createElement("option");

        option.value = dept + shortYear;
        option.textContent = dept + shortYear;

        batchSelect.appendChild(option);
    }
}



window.onload = function () {
     if (window.location.pathname === "/login") {
    const savedDept = localStorage.getItem("dept");
    const savedBatch = localStorage.getItem("batch");

    const deptEl = document.getElementById("dept");
    const batchEl = document.getElementById("batch");

    
    if (savedDept && deptEl && batchEl) {
        deptEl.value = savedDept;
        generateBatch();

        setTimeout(() => {
            batchEl.value = savedBatch;
        }, 100);
    }

    
    if (savedBatch && deptEl && batchEl) {
        deptEl.style.pointerEvents = "none";
        batchEl.style.pointerEvents = "none";
    }

    const hidden = document.getElementById("hiddenBatch");
    if (hidden) {
        hidden.value = savedBatch;
    }

     const noticeBatch = document.getElementById("noticeBatch");
    if (noticeBatch) noticeBatch.value = savedBatch;

    // assignment
    const assignmentBatch = document.getElementById("assignmentBatch");
    if (assignmentBatch) assignmentBatch.value = savedBatch;

    // pdf
    const pdfBatch = document.getElementById("pdfBatch");
    if (pdfBatch) pdfBatch.value = savedBatch;
}
};


function saveBatch() {
    const dept = document.getElementById("dept").value;
    const batch = document.getElementById("batch").value;
if(!dept || !batch){
    alert("please select department and Batch");
    return false;
}
    localStorage.setItem("dept", dept);
    localStorage.setItem("batch", batch);
    document.getElementById("hiddenBatch").value = batch;
}
function resetBatch() {
    localStorage.removeItem("dept");
    localStorage.removeItem("batch");

    location.reload();
}

function logout() {
localStorage.removeItem("userSession");
    alert("Logging out...");
    window.location.href = "/login";
}




function addTask() {
    let input = document.getElementById('taskInput');
    let taskList = document.getElementById('taskList');
    
    if (input.value !== "") {
        let li = document.createElement('li');
        li.textContent = input.value;
        taskList.appendChild(li);
        input.value = ""; // Clear input
    } else {
        alert("Please enter a task!");
    }
}



document.addEventListener("DOMContentLoaded", () => {

    // Welcome & CR panel
    const welcomeText = document.getElementById('welcomeText');
    const crPanel = document.getElementById('crOnly');
    const role = localStorage.getItem("userRole") || "student";
    const name = localStorage.getItem("userName") || "Student";

    if (welcomeText) {
        welcomeText.innerText =
            role === "cr"
            ? "Welcome, Class Representative (" + name + ")!"
            : "Welcome, Student (" + name + ")!";
    }

    if (crPanel) crPanel.style.display = role === "cr" ? "block" : "none";

    showSection("routine");
});




let pieChartInst = null;
let barChartInst = null;

function showSection(sectionId) {

    console.log("Clicked:", sectionId); // 🔥 debug confirm

    document.querySelectorAll(".content-section").forEach(sec => {
        sec.style.display = "none";
    });

    const welcome = document.getElementById("welcomeText");
    if (welcome) welcome.style.display = "none";

    const target = document.getElementById(sectionId);
    if (target) {
        target.style.display = "block";
    }
  document.body.style.overflow = "auto";
    if (sectionId === "progress") {
        document.body.style.overflow = "hidden";
        initCharts(window.comp, window.pend, window.perc, window.subjectData);
    }
  
    if (sectionId === 'notesContainer') {
            displayNotes(); 
        }
}




function initCharts(completed, pending, percent, subjectData) {
    const ctxPie = document.getElementById('myPieChart').getContext('2d');
    
    if (pieChartInst) pieChartInst.destroy();
    
let totalSubjectPercent = 0;
let subjectCount = 0;

for (let subject in subjectData) {
    if (subjectData.hasOwnProperty(subject)) {
        let val = parseFloat(subjectData[subject]);
        if (!isNaN(val)) {
            totalSubjectPercent += val;
            subjectCount++;
        }
    }
}

const averagePercent = subjectCount > 0 ? (totalSubjectPercent / subjectCount).toFixed(2) : "0.00";


console.log("Final Average:", averagePercent); 

const centerTextPlugin = {
    id: 'centerText',
    afterDraw: function(chart) {
        const { width, height, ctx } = chart;
        ctx.save();
        ctx.textAlign = "center";
        ctx.textBaseline = "middle";

       
        ctx.font = "bold " + (height / 250).toFixed(2) + "em sans-serif";
        ctx.fillStyle = "#95a5a6";
        ctx.fillText("Total", width / 2, height / 2 - 20);

        
        ctx.font = "bold " + (height / 140).toFixed(2) + "em sans-serif";
        ctx.fillStyle = "#2c3e50";
        ctx.fillText(averagePercent + "%", width / 2, height / 2 + 15);

        ctx.restore();
    }
};


pieChartInst = new Chart(ctxPie, {
    type: 'doughnut',
    data: {
        datasets: [{
            data: [parseFloat(averagePercent), 100 - parseFloat(averagePercent)],
            backgroundColor: ['#2ecc71', '#f3e5f5'],
            borderWidth: 0
        }]
    },
    options: { responsive: true,
    maintainAspectRatio: false, cutout: '70%', plugins: { legend: { display: false } } },
    plugins: [centerTextPlugin]
});

    const labels = Object.keys(subjectData); 
    const dataValues = Object.values(subjectData);

    const ctxBar = document.getElementById('myBarChart').getContext('2d');
const subjectColors = [
    'rgba(255, 110, 132, 1.0)',  
    'rgba(54, 162, 235, 1.0)',  
    'rgba(255, 206, 30, 1.0)',  
    'rgba(100, 200, 70, 1.0)',  
    'rgba(153, 102, 255, 1.0)', 
    'rgba(255, 159, 64, 1.0)'   
    
];


new Chart(ctxBar, {
    type: 'bar',
    data: {
        labels: Object.keys(subjectData),
        datasets: [{
            label: 'Subject Progress (%)',
            data: Object.values(subjectData), 
            backgroundColor: subjectColors,
            borderColor: subjectColors.map(c => c.replace('0.7', '1')),
            borderWidth: 1
        }]
    },
    options: {
        responsive: true,
    maintainAspectRatio: false,
        scales: {
            x: {
            ticks: {
                maxRotation: 0, 
                minRotation: 0, 
                autoSkip: false, 
                callback: function(value) {
                    const label = this.getLabelForValue(value);
                    if (label.length > 10) {
                        return label.split(' '); 
                    }
                    return label;
                }
            }
        },
            y: {
                beginAtZero: true,
                max: 100, 
                ticks: { callback: value => value + "%" }
            }
        },
        plugins: {
            legend: { display: false },
            title: {
        display: true,
        text: "Subject Proficiency Analytics",
        font: {size: 16}
      }
        }
    }
});
}
let notes = [];

document.addEventListener("DOMContentLoaded", function(){

displayNotes();
setupToolbarLogic();

});


function addNote(){

const inputCard = document.querySelector('.input-card');
const titleInput = document.getElementById('noteTitle');
const textInput = document.getElementById('noteText');

if (!titleInput || !textInput) return;
if(titleInput.value.trim()==="" && textInput.innerHTML.trim()==="")  return;

const chosenColor = inputCard ? inputCard.style.backgroundColor : getRandomColor();

const now = new Date();
const options = {month:'short',day:'numeric',year:'2-digit'};
const formattedDate = now.toLocaleDateString('en-US',options);

const note = {

title:titleInput.value,
text:textInput.innerHTML,
color:chosenColor,
date:formattedDate,
images: JSON.stringify(Array.from(document.querySelectorAll(".note-img")).map(img => {
           console.log("IMAGE SRC:", img.src); 
           return img.src;
       }))
};

fetch("/api/notes",{

method:"POST",

headers:{
"Content-Type":"application/json"
},

body:JSON.stringify(note)

})
.then(res=>res.json())
.then(data=>{

titleInput.value="";
textInput.innerHTML="";
inputCard.style.backgroundColor="#fff";

displayNotes();

});

}


function displayNotes(){

const notesContainer = document.querySelector(".notes-grid");

if(!notesContainer) return;

fetch("/api/notes")
.then(res=>res.json())
.then(data=>{

notes = data;  // ⭐ important

const notesContainer = document.querySelector(".notes-grid");

notesContainer.innerHTML="";

data.forEach(note=>{

const noteHTML=`
<div class="note-card" style="background-color:${note.color}" ondblclick="openNote('${note.id}')">

<div class="note-header">
<h3 class="note-title">${note.title || "Untitled"}</h3>
</div>

<div class="note-body-text">${note.text}</div>
<div class="note-images">
                        ${note.images ? JSON.parse(note.images).map(img => `<img src="${img}" class="note-img">`).join('') : ''}
                    </div>
<div class="note-footer">

<div class="note-info">
<span class="note-date">${note.createdDate}</span>
</div>

<div class="note-actions">

<i class="fas fa-trash" onclick="event.stopPropagation(); deleteNote(${note.id})"></i>
</div>

<i class="fas fa-ellipsis-v more-toggle"></i>

<div class="more-menu">
<div class="save-pdf-option">Save as PDF</div>
</div>

</div>
</div>
`;

notesContainer.insertAdjacentHTML("beforeend",noteHTML);

});

setupToolbarLogic();
});
}

function deleteNote(id) {
  fetch("/api/notes/"+id,{

method:"DELETE"

})
.then(()=>{

displayNotes();

});
}

function getRandomColor() {
    const colors = ['#d1d8ff', '#98e2d1', '#ffc2a1', '#f3e5f5', '#fff9c4'];
    return colors[Math.floor(Math.random() * colors.length)];
}

function openNote(id) {

    const note = notes.find(n => n.id == id);

    if(note){
        document.getElementById('modalTitle').innerText = note.title || 'Untitled';
        document.getElementById('modalBody').innerHTML = note.text;
        document.getElementById('modalDate').innerText = "Created on: " + note.createdDate;

        document.getElementById('noteModal').style.display = 'block';

        document.body.style.overflow = 'hidden';
    }
}

function closeNote() {
    document.getElementById('noteModal').style.display = 'none';
    document.body.style.overflow = 'auto';
}

function dataURLtoBlob(dataurl) {

const arr = dataurl.split(',');

const mime = arr[0].match(/:(.*?);/)[1];

const bstr = atob(arr[1]);

let n = bstr.length;

const u8arr = new Uint8Array(n);

while(n--){

u8arr[n] = bstr.charCodeAt(n);

}

return new Blob([u8arr], {type:mime});

}
function setupToolbarLogic() {

const formatToggle = document.getElementById('formatToggle');
const toolbar = document.getElementById('formatToolbar');
const noteText = document.getElementById('noteText');
const colorToggle = document.getElementById('colorToggle');
const colorMenu = document.getElementById('colorMenu');
const inputCard = document.querySelector('.input-card');
const imageToggle = document.getElementById('imageToggle');
const imageInput = document.getElementById('imageInput');


/* TEXT FORMAT TOOLBAR */

if (formatToggle && toolbar) {

formatToggle.onclick = (e) => {

e.stopPropagation();

if (colorMenu) colorMenu.style.display = 'none';

toolbar.style.display =
(toolbar.style.display === 'flex') ? 'none' : 'flex';

};

}


document.querySelectorAll('.format-toolbar button').forEach(btn => {

btn.onclick = (e) => {

e.preventDefault();

e.stopPropagation();

const type = btn.dataset.format;

if (type === 'h1')
document.execCommand('formatBlock', false, '<h1>');

else if (type === 'bold')
document.execCommand('bold', false, null);

noteText.focus();

};

});


/* COLOR MENU */

if (colorToggle && colorMenu) {

colorToggle.onclick = (e) => {

e.stopPropagation();

if (toolbar) toolbar.style.display = 'none';

colorMenu.style.display =
(colorMenu.style.display === 'flex') ? 'none' : 'flex';

};

}

document.querySelectorAll('.color-option').forEach(option => {

option.onclick = () => {

const selectedColor = option.dataset.color;

inputCard.style.backgroundColor = selectedColor;

colorMenu.style.display = 'none';

};

});


/* IMAGE BUTTON */

if (imageToggle) {

imageToggle.onclick = (e) => {

e.stopPropagation();

imageInput.click();

};

}


if (imageInput) {

imageInput.addEventListener("change", function(){

const file = this.files[0];

if(!file) return;


/* IMAGE SIZE CHECK */

if(file.size > 2000000){

alert("Image must be less than 2MB");

return;

}


/* IMAGE COMPRESSION */

const reader = new FileReader();

reader.onload = function(e){

const img = new Image();

img.onload = function(){

const canvas = document.createElement("canvas");

const MAX_WIDTH = 800;

const scale = MAX_WIDTH / img.width;

canvas.width = MAX_WIDTH;
canvas.height = img.height * scale;

const ctx = canvas.getContext("2d");

ctx.drawImage(img,0,0,canvas.width,canvas.height);

const compressedImage =
canvas.toDataURL("image/jpeg",0.9);


const formData = new FormData();

formData.append("file", dataURLtoBlob(compressedImage), "note.jpg");

fetch("/api/upload-image",{

method:"POST",
body:formData

})
.then(res=>res.text())

.then(imagePath=>{

const imgElement = document.createElement("img");

imgElement.src = imagePath;

imgElement.className="note-img";

noteText.appendChild(imgElement);


/* CURSOR FIX */

const range = document.createRange();

range.setStartAfter(imgElement);

range.setEndAfter(imgElement);

const selection = window.getSelection();

selection.removeAllRanges();

selection.addRange(range);

noteText.focus();

});

};

img.src = e.target.result;

};

reader.readAsDataURL(file);

this.value="";

});

}

}




document.addEventListener("click", function(e){

    // ellipsis click
    if(e.target.classList.contains("more-toggle")){
        const menu = e.target.nextElementSibling;

        if(menu.style.display === "block"){
            menu.style.display = "none";
        }else{
            menu.style.display = "block";
        }
    }

});

const filterIcon = document.getElementById("filterIcon");
const titleFilter = document.getElementById("titleFilter");

filterIcon.addEventListener("click",function(){

titleFilter.style.display =
titleFilter.style.display === "block" ? "none" : "block";

});

function loadFilterTitles(){

fetch("/api/notes/titles")
.then(res => res.json())
.then(titles => {

titleFilter.innerHTML = `<option value="all">All</option>`;

titles.forEach(title=>{

let option = document.createElement("option");

option.value = title;
option.textContent = title;

titleFilter.appendChild(option);

});

});

}


titleFilter.addEventListener("change",function(){

let selected = this.value;

let allPdfItems = document.querySelectorAll(".pdf-item");
let allNotes = document.querySelectorAll(".note-card");

allPdfItems.forEach(item=>{

let title = item.querySelector("span").textContent;

if(selected === "all" || title === selected){
item.style.display = "flex";
}else{
item.style.display = "none";
}

});

allNotes.forEach(note=>{

let title = note.querySelector(".note-title").textContent;

if(selected === "all" || title === selected){
note.style.display = "block";
}else{
note.style.display = "none";
}

});

});

const { jsPDF } = window.jspdf;

document.addEventListener("click", function(e){

    if(e.target.classList.contains("save-pdf-option")){

        const noteCard = e.target.closest(".note-card");
let title = "note";
        const titleInput = noteCard.querySelector(".note-title-input");
        
       if (titleInput) {
    title = titleInput.value.trim() || "note";
} 
else {
    const titleHeading = noteCard.querySelector("h1, h2, h3");
    if (titleHeading) {
        title = titleHeading.innerText;
    }
}
if (title === "") {
    title = "Untitled Note";
}
generatePDF(noteCard,title);


 

        
    }

});


function generatePDF(element,title){


 const clone = element.cloneNode(true);

    clone.style.position = "absolute";
    clone.style.top = "-9999px";
   
    clone.style.height = "auto";
    clone.style.minHeight = "auto";
    clone.style.maxHeight = "none";
    clone.style.overflow = "visible";
    clone.style.display = "block";
clone.style.width = element.scrollWidth + "px";

const cloneFooter = clone.querySelector(".note-footer");

if(cloneFooter){
    cloneFooter.style.display = "none";
}
clone.style.fontSize = "12px"; // 🔽 default কমাও

// specific control
const texts = clone.querySelectorAll("p, div, span");
texts.forEach(el => {
    el.style.fontSize = "12px";
});

// heading adjust
const h1 = clone.querySelectorAll("h1");
h1.forEach(el => el.style.fontSize = "18px");

const h2 = clone.querySelectorAll("h2");
h2.forEach(el => el.style.fontSize = "16px");
const textarea = clone.querySelector(".note-textarea");

if(textarea){
    textarea.style.height = "auto";
    textarea.style.maxHeight = "none";
    textarea.style.overflow = "visible";
}
   const bodyText = clone.querySelector(".note-body-text");

if(bodyText){
    bodyText.style.display = "block";
    bodyText.style.webkitLineClamp = "unset";
    bodyText.style.webkitBoxOrient = "unset";
    bodyText.style.height = "auto";
    bodyText.style.overflow = "visible";
}
clone.classList.add("full-expand");
clone.style.backgroundColor = "#ffffff";
 document.body.appendChild(clone);
 document.body.style.backgroundColor = "#ffffff";
    html2canvas(clone, {
        scale: 2,
        useCORS: true,
         scrollY: -window.scrollY,
    windowHeight: clone.scrollHeight
    }).then(canvas => {

        document.body.removeChild(clone); 

const imgData = canvas.toDataURL("image/png");

const pdf = new jsPDF("p","mm","a4");

const pdfWidth = pdf.internal.pageSize.getWidth();
const pdfHeight = pdf.internal.pageSize.getHeight();

const imgWidth = pdfWidth;
const imgHeight = canvas.height * imgWidth / canvas.width;

const pageHeight = pdfHeight;
let y = 0;

while (y < canvas.height) {

    const pageCanvas = document.createElement("canvas");
    const pageCtx = pageCanvas.getContext("2d");

    pageCanvas.width = canvas.width;
    pageCanvas.height = Math.min(canvas.height - y, canvas.width * (pageHeight / pdfWidth));

    pageCtx.drawImage(
        canvas,
        0, y,
        canvas.width, pageCanvas.height,
        0, 0,
        canvas.width, pageCanvas.height
    );

    const imgData = pageCanvas.toDataURL("image/png");

    if (y > 0) pdf.addPage();

    pdf.addImage(
        imgData,
        "PNG",
        0,
        0,
        pdfWidth,
        (pageCanvas.height * pdfWidth) / canvas.width
    );

    y += pageCanvas.height;
}

// download
//pdf.save(title + ".pdf");

// sidebar preview data
const blob = pdf.output("blob");

const formData = new FormData();
formData.append("file", blob, title + ".pdf");
formData.append("title", title);

fetch("/api/notes/upload-note-pdf", {
    method: "POST",
    body: formData
})
.then(res => {
    if (!res.ok) {
        throw new Error("Upload failed");
    }
    return res.json();
})
.then(pdf => {
    console.log("PDF RESPONSE:", pdf);
     if(pdf){
        addPdfToSidebar(pdf); // force add
    }
    
})
.catch(err => {
    console.error("ERROR:", err);
});
const footer = element.querySelector(".note-footer");
if(footer) footer.style.display="flex";

});


}

function addPdfToSidebar(pdf){

const pdfItem = document.createElement("div");

pdfItem.className = "pdf-item";
pdfItem.setAttribute("data-id", pdf.id);

pdfItem.innerHTML = `
<i class="fas fa-file-pdf"></i>
<span>${pdf.title}</span>
<i class="fas fa-trash pdf-delete"></i>
`;

pdfItem.addEventListener("click", function(e){
    if(e.target.classList.contains("pdf-delete")){
            deletePdf(pdf.id);
            return;
        }
           e.stopPropagation();
 if(pdf.filePath && pdf.filePath.trim() !== ""){
        const frame = document.getElementById("pdfFrame");
        frame.src = pdf.filePath;
        document.getElementById("pdfViewerModal").style.display = "block";
    }      
else{
        alert("PDF not available");
    }
});

document.getElementById("pdfList").appendChild(pdfItem);

}

function closePdfViewer(){
    document.getElementById("pdfViewerModal").style.display = "none";
    document.getElementById("pdfFrame").src = "";
}

function deletePdf(id){

fetch("/api/notes/"+id,{
method:"DELETE"
})
.then(()=>{
document.querySelector(`[data-id="${id}"]`)?.remove();
});
}

window.addEventListener("DOMContentLoaded", function(){
   loadFilterTitles();

   fetch("/api/notes")
   .then(res => res.json())
   .then(notes => {
      notes.forEach(note => {
         if(note.filePath){
            addPdfToSidebar(note);
         }
      });
   });
});