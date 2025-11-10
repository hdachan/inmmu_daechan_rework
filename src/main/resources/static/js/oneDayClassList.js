document.addEventListener("DOMContentLoaded", function () {
    const yearSelect = document.getElementById("yearSelect");
    const monthSelect = document.getElementById("monthSelect");
    const tableBody = document.getElementById("OneDayClassTableBody");

    function fetchTrialUsers(year, month) {
        fetch(`/api/instructor/oneDayClass?year=${year}&month=${month}`)
            .then(res => res.json())
            .then(data => {
                tableBody.innerHTML = "";
                if (data.length === 0) {
                    tableBody.innerHTML = "<tr><td colspan='2'>해당 월에 진행된 원데이클래스가 없습니다.</td></tr>";
                    return;
                }
                data.forEach(user => {
                    const row = document.createElement("tr");
                    row.innerHTML = `
                            <td>${user.username}</td>
                            <td>${user.joinAt}</td>
                        `;
                    tableBody.appendChild(row);
                });
            }).catch(err => {
            tableBody.innerHTML = "<tr><td colspan='2'>데이터 로드 실패</td></tr>";
            console.error("AJAX 에러:", err);
        });
    }

    // 초기 로딩
    fetchTrialUsers(yearSelect.value, monthSelect.value);

    // 값 변경 이벤트
    yearSelect.addEventListener("change", () => fetchTrialUsers(yearSelect.value, monthSelect.value));
    monthSelect.addEventListener("change", () => fetchTrialUsers(yearSelect.value, monthSelect.value));
});