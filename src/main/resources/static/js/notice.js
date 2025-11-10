// 기본 공지 데이터 (샘플)
let notices = [
    {
        id: 1,
        title: "10월 시설 점검 안내",
        author: "관리자",
        date: "2025-10-10",
        type: "notice",
        views: 43,
        content: "10월 15일(수) 전체 시설 점검으로 이용이 제한됩니다.\n양해 부탁드립니다."
    },
    {
        id: 2,
        title: "신규 클래스 개설 안내",
        author: "운영팀",
        date: "2025-10-20",
        type: "update",
        views: 75,
        content: "11월부터 요가와 필라테스 신규 강좌가 개설됩니다.\n지점별 일정은 추후 공지 예정입니다."
    },
    {
        id: 3,
        title: "가을맞이 이벤트 🎉",
        author: "마케팅팀",
        date: "2025-10-25",
        type: "event",
        views: 132,
        content: "가을 시즌을 맞아 신규 회원분께 특별 할인 혜택을 제공합니다.\n자세한 내용은 안내데스크로 문의 바랍니다."
    }
];

const pageSize = 8;
let currentPage = 1;

const listEl = document.getElementById('noticeList');
const totalCount = document.getElementById('totalCount');
const pagination = document.getElementById('pagination');
const detailPanel = document.getElementById('detailPanel');

function renderList(){
    const q = document.getElementById('q').value.trim().toLowerCase();
    const filter = document.getElementById('filter').value;
    let filtered = notices.filter(n=>{
        const matchQ = q ? (n.title.toLowerCase().includes(q) || n.content.toLowerCase().includes(q)) : true;
        const matchFilter = filter === 'all' ? true : n.type === filter;
        return matchQ && matchFilter;
    });
    totalCount.textContent = filtered.length;

    const totalPages = Math.max(1, Math.ceil(filtered.length / pageSize));
    if(currentPage > totalPages) currentPage = totalPages;

    const start = (currentPage-1)*pageSize;
    const pageItems = filtered.slice(start, start+pageSize);

    listEl.innerHTML = '';
    pageItems.forEach(item => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
      <td>${item.id}</td>
      <td><div class="title"><a href="#" data-id="${item.id}" class="open">${escapeHtml(item.title)}</a></div></td>
      <td class="meta">${escapeHtml(item.author)}<br/><span class="meta">${item.date}</span></td>
      <td><span class="badge">${item.type}</span></td>
      <td>${item.views}</td>
    `;
        listEl.appendChild(tr);
    });

    renderPagination(totalPages);
    attachRowListeners();
}

function renderPagination(totalPages){
    pagination.innerHTML = '';
    for(let i=1;i<=totalPages;i++){
        const btn = document.createElement('button');
        btn.className = 'page' + (i===currentPage? ' active':'' );
        btn.textContent = i;
        btn.onclick = ()=>{ currentPage = i; renderList(); };
        pagination.appendChild(btn);
    }
}

function attachRowListeners(){
    document.querySelectorAll('.open').forEach(a=>{
        a.onclick = (e)=>{
            e.preventDefault();
            const id = Number(e.target.dataset.id);
            openDetail(id);
        };
    });
}

function openDetail(id){
    const n = notices.find(x=>x.id===id);
    if(!n) return;
    n.views += 1;
    document.getElementById('detailTitle').textContent = n.title;
    document.getElementById('detailMeta').textContent = `${n.author} • ${n.date} • 조회 ${n.views}`;
    document.getElementById('detailBody').textContent = n.content;
    detailPanel.style.display = 'block';
    renderList();

    document.getElementById('editBtn').onclick = ()=> openForm('edit', n);
    document.getElementById('deleteBtn').onclick = ()=>{
        if(confirm('정말 삭제하시겠습니까?')){
            notices = notices.filter(x=>x.id!==n.id);
            detailPanel.style.display='none';
            renderList();
        }
    };
}

// form dialog
const formDialog = document.getElementById('formDialog');
const noticeForm = document.getElementById('noticeForm');
let editingId = null;

document.getElementById('createBtn').onclick = ()=> openForm('create');
document.getElementById('searchBtn').onclick = ()=>{ currentPage = 1; renderList(); };

function openForm(mode, n){
    editingId = null;
    document.getElementById('formTitle').textContent = mode === 'create' ? '새 공지 작성' : '공지 수정';
    if(mode === 'create'){
        document.getElementById('type').value = 'notice';
        document.getElementById('title').value = '';
        document.getElementById('content').value = '';
    } else {
        editingId = n.id;
        document.getElementById('type').value = n.type;
        document.getElementById('title').value = n.title;
        document.getElementById('content').value = n.content;
    }
    try{ formDialog.showModal(); }catch(e){ formDialog.style.display='block'; }
}

document.getElementById('cancelForm').onclick = ()=>{
    try{ formDialog.close(); }catch(e){ formDialog.style.display='none'; }
};

noticeForm.addEventListener('submit', (e)=>{
    e.preventDefault();
    const type = document.getElementById('type').value;
    const title = document.getElementById('title').value.trim();
    const content = document.getElementById('content').value.trim();
    if(!title || !content) return alert('제목과 내용을 입력하세요.');

    if(editingId){
        const idx = notices.findIndex(x=>x.id===editingId);
        notices[idx].title = title;
        notices[idx].content = content;
        notices[idx].type = type;
    } else {
        const newId = notices.length ? Math.max(...notices.map(x=>x.id))+1 : 1;
        notices.unshift({
            id:newId,
            title,
            author:'관리자',
            date:new Date().toISOString().slice(0,10),
            type,
            views:0,
            content
        });
    }
    try{ formDialog.close(); }catch(e){ formDialog.style.display='none'; }
    renderList();
});

function escapeHtml(s){
    return String(s)
        .replace(/&/g,'&amp;')
        .replace(/</g,'&lt;')
        .replace(/>/g,'&gt;');
}

// 초기 렌더링
renderList();
