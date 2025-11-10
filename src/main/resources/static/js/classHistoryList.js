

    document.addEventListener("DOMContentLoaded", function () {
    let classId = [[${classId}]];
    let currentPage = 1;
    let totalPages = [[${totalPages}]];

    function formatDate(dateStr) {
    const date = new Date(dateStr);
    const yyyy = date.getFullYear();
    const mm = String(date.getMonth() + 1).padStart(2, '0');
    const dd = String(date.getDate()).padStart(2, '0');
    const hh = String(date.getHours()).padStart(2, '0');
    const min = String(date.getMinutes()).padStart(2, '0');
    return `${yyyy}-${mm}-${dd} ${hh}:${min}`;
}

    document.getElementById("loadMoreBtn").addEventListener("click", function () {

    if (currentPage >= totalPages) {
    alert("더 이상 데이터가 없습니다.");
    return;
}

    fetch(`/instructor/classHistoryList/data?classId=${classId}&page=${currentPage}&size=10`)
    .then(response => response.json())
    .then(data => {
    const tbody = document.getElementById("historyTableBody");

    data.content.forEach(history => {
    const row = document.createElement("tr");
    row.innerHTML = `
                            <td>${history.round}</td>
                            <td>${history.attendanceStatus}</td>
                            <td>${formatDate(history.attendedAt)}</td>
                        `;
    tbody.appendChild(row);
});

    currentPage++;
    if (currentPage >= totalPages) {
    document.getElementById("loadMoreBtn").style.display = "none";
}
})
    .catch(error => console.error("출석 기록 로딩 실패:", error));
});
});
