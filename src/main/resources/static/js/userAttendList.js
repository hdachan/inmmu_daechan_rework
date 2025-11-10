
let pendingClassId, pendingStatus, pendingRound;

//출석 이력 확인용
function goToClassHistory(classId) {
    if (!classId) {
        alert("클래스 ID가 없습니다.");
        return;
    }
    location.href = "/instructor/classHistoryList/" + classId;
}

function openAttendanceModal(classId, status, round) {
    pendingClassId = classId;
    pendingStatus  = status;
    pendingRound   = round || "0";

    // 모달 기본값 세팅
    document.getElementById("attendanceDateInput").value =
        new Date().toISOString().slice(0,10);

    // 모달 열기
    const modalEl = document.getElementById("attendanceDateModal");
    new bootstrap.Modal(modalEl).show();
}

// 모달 에러 메시지 관리 함수
function showAttendanceError(msg) {
    const errEl = document.getElementById("attendanceErrorMessage");
    errEl.innerText = msg;
    errEl.style.display = "block";
}


// 확인 버튼 클릭 시
document.getElementById("confirmAttendanceDateBtn")
    .addEventListener("click", () => {
        const date = document.getElementById("attendanceDateInput").value;

        if (!date) {
            alert("출석 날짜를 선택해주세요.");
            return;
        }

        const selected = new Date(date);
        const now      = new Date();
        // JS에서 getMonth() 는 0~11
        if (selected.getFullYear() !== now.getFullYear() ||
            selected.getMonth()    !== now.getMonth()) {
            alert("이번 달 날짜만 선택 가능합니다.");
            return;
        }

        // 모달 닫기
        bootstrap.Modal.getInstance(
            document.getElementById("attendanceDateModal")
        ).hide();

        // 에러 메시지 초기화
        document.getElementById("attendanceErrorMessage").style.display = "none";

        // 실제 출석 처리 호출 (시간은 00:00:00 으로 붙여서 서버에 전달)
        markAttendance(pendingClassId, pendingStatus, pendingRound, date)
            .then(() => {
                // 성공 시 모달 닫고 리스트 리로드
                bootstrap.Modal.getInstance(
                    document.getElementById("attendanceDateModal")
                ).hide();
                loadAttendanceList(currentPage);
            })
            .catch(errMsg => {
                // 실패 시 모달은 열어둔 채로 에러만 뿌리기
                showAttendanceError(errMsg);
            });
    });


function markAttendance(classId, status, round, attendedAt) {
    let roundFirst, roundSecond;

    if (!round || round === "0") {
        roundFirst = 1;
        roundSecond = 0;
    } else {
        const [firstStr, secondStr] = round.split("-");
        roundFirst = Number(firstStr);
        roundSecond = Number(secondStr);

        if (isNaN(roundFirst)) roundFirst = 1;
        if (isNaN(roundSecond)) roundSecond = 0;
    }

    let nextRoundFirst = roundFirst;
    let nextRoundSecond = roundSecond + 1;

    if (nextRoundSecond > 4) {
        nextRoundFirst += 1;
        nextRoundSecond = 1;
    }

    const nextRoundText = `${nextRoundFirst}-${nextRoundSecond} 회차`;
    const confirmMessage = status === "ATTENDANCE"
        ? `${nextRoundText} 출석 완료 처리하시겠습니까?`
        : `${nextRoundText} 당일 결석 처리하시겠습니까?`;


    if (!confirm(confirmMessage)) return;

    fetch(`/api/instructor/markAttendance`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-TOKEN": document.querySelector("meta[name='_csrf']").getAttribute("content")
        },
        body: JSON.stringify({ classId, status, round, attendanceAt: attendedAt })
    })
        .then(response => response.json())
        .then(data => {
            alert(data.message);
            // 🔁 검색 조건 유지하며 재조회
            loadAttendanceList(currentPage);
            document.getElementById("searchInput").value = searchTerm;
        })
        .catch(error => console.error("출석 처리 실패:", error));
}

// ✅ DOM 로딩 이후에 실행되어야 하는 코드
let currentPage = 0;
let searchTerm = "";
let courseId = "";
let debounceTimer;
let selectedClassId = null;
let selectedMonth = null;

document.addEventListener("DOMContentLoaded", function () {

    const searchInput = document.getElementById("searchInput");
    const monthInput = document.getElementById("monthFilter");

    // ✅ URL 파라미터 → 변수 초기화
    const urlParams = new URLSearchParams(window.location.search);
    currentPage = parseInt(urlParams.get("page")) || 0;
    searchTerm = urlParams.get("searchTerm") || "";
    courseId = urlParams.get("courseId") || "";
    selectedMonth = urlParams.get("month") || null;

    // ✅ UI 필터와 동기화
    searchInput.value = searchTerm;
    if (selectedMonth) {
        document.getElementById("monthFilter").value = selectedMonth.slice(0, 7);  // yyyy-MM
    }

    searchInput.addEventListener("input", debounce(function (e) {
        searchTerm = e.target.value;
        currentPage = 0;
        loadAttendanceList(currentPage);
    }, 500));


    monthInput.addEventListener("input", debounce(function (e) {
        // input[type="month"]에서 yyyy-MM 형태가 넘어오므로
        if (e.target.value) {
            // "2025-06" → "2025-06-01" 로 맞춰줘야 LocalDate로 파싱됨
            selectedMonth = e.target.value + "-01";
        } else {
            selectedMonth = null;
        }
        currentPage = 0;
        loadAttendanceList(currentPage);
    }, 500));


    loadAttendanceList(currentPage, true);
    loadPayCount();
});

function debounce(callback, delay) {
    return function () {
        clearTimeout(debounceTimer);
        debounceTimer = setTimeout(() => callback.apply(this, arguments), delay);
    };
}

function loadAttendanceList(page = 0, skipUrlUpdate = false) {
    currentPage = page;

    const params = new URLSearchParams();
    params.set("page", page);
    if (searchTerm) params.set("searchTerm", searchTerm);
    if (courseId) params.set("courseId", courseId);
    if (selectedMonth) params.set("month", selectedMonth);


    if (!skipUrlUpdate) {
        history.replaceState(null, "", `/instructor/userAttendList?${params.toString()}`);
    }

    // 기본 URL (page, searchTerm, courseId)
    // let url = `/api/instructor/userAttendList?page=${page}`
    //     + `&searchTerm=${encodeURIComponent(searchTerm)}`
    //     + `&courseId=${encodeURIComponent(courseId)}`;

    const url = `/api/instructor/userAttendList?${params.toString()}`;

    // selectedMonth가 null이 아니면 month 파라미터를 추가
    // if (selectedMonth) {
    //     // selectedMonth는 "yyyy-MM-01" 형태로 만들어 두어야 함
    //     url += `&month=${encodeURIComponent(selectedMonth)}`;
    // }

    fetch(url)
        .then(res => res.json())
        .then(data => {
            renderTable(data.content);
            renderPagination(data.totalPages, data.currentPage);
        })
        .catch(error => console.error("출석부 데이터 로드 실패:", error));
}

function renderTable(classes) {
    const tbody = document.getElementById("attendanceTableBody");
    tbody.innerHTML = "";

    const noDataMessage = document.getElementById("noDataMessage");
    if (noDataMessage) {
        noDataMessage.style.display = classes.length ? "none" : "block";
    }


    classes.forEach(c => {
        let round = c.round ?? "0";
        const row = document.createElement("tr");

        row.innerHTML = `
            <td>
                <input type="checkbox" value="${c.classId}" class="classCheckbox">
            </td>
            <td data-label="이름" >
                <button class="btn orangeBdg btn-sm" onclick="goToClassHistory(${c.classId})">
                    <div>${c.username}</div>
                </button>
            </td>
            <td data-label="출석처리" class="attendance-td">
                <div class="attendance-btns">
                    <button class="btn btn-success btn-sm attendanceBtn" onclick="openAttendanceModal(${c.classId}, 'ATTENDANCE', '${round}')"><i class="bi bi-calendar-check"></i></button>
                    <button class="btn btn-danger btn-sm attendanceBtn" onclick="openAttendanceModal(${c.classId}, 'CANCEL', '${round}')"><i class="bi bi-x-circle-fill"></i></button>
                </div>
            </td>
            <td data-label="유형">
                 <div>
                        ${c.classDuration === "ONE_HOUR" ? "1시간" :
                            c.classDuration === "THIRTY_MIN" ? "30분" :
                                c.classDuration === "RECORDING" ? "레코딩" :
                                    c.classDuration === "UNI" ? "입시" : "기타"}
                </div>
            </td>
            <td data-label="전화번호">
                <div>${c.phone}</div><div>${c.secondPhone ?? ""}</div>
            </td>
            <td data-label="상태">
              <span class="badge ${c.classStatus == 'NEED_PAY'        ? 'bg-danger'   :
                            (c.classStatus == 'PAID'            ? 'bg-success'  :
                            (c.classStatus == 'HOLDING'         ? 'bg-secondary':
                            (c.classStatus == 'DROP'            ? 'bg-dark'     :
                            (c.classStatus == 'REASSIGNMENT'    ? 'bg-warning'  :
                            'bg-light'))))}">
                                ${c.classStatus}
                </span>
            </td>
            <td data-label="잔여회차">
                <span class="badge orangeBdg">${c.balance} 회</span>
            </td>
            <td data-label="진행회차">
                <span class="badge orangeBdg">${round}</span>
            </td>
            
                
            <td data-label="과목명">${c.courseName}</td>
            <td data-label="당월수업">${c.totalClassCount} 회</td>
            <td data-label="등록일">${c.startAt}</td>
            <td data-label="메모">${c.classMemo ?? "-"}</td>`;

        tbody.appendChild(row);
    });
}

function loadPayCount() {
    fetch("/api/instructor/pay-count")
        .then(response => {
            if (!response.ok) {
                throw new Error("HTTP error! status: " + response.status);
            }
            return response.json();
        })
        .then(data => {
            // DTO 필드명과 일치시켜서 텍스트 삽입
            document.getElementById("needPayAndPaidCount").textContent = `${data.needPayOrPaidCount}`;
            document.getElementById("dropCount").textContent    = `${data.dropCount}`;
            document.getElementById("holdingCount").textContent = `${data.holdingCount}`;
            document.getElementById("oneHourCount").textContent = `${data.oneHourCount}`;
            document.getElementById("thirtyMinCount").textContent = `${data.thirtyMinCount}`;
            document.getElementById("recording").textContent = `${data.recording}`;
            document.getElementById("uni").textContent = `${data.uni}`;
            document.getElementById("theory").textContent = `${data.theory}`;
            document.getElementById("incentive1").textContent = `${data.incentive1 + data.incentive3}`;
            document.getElementById("incentive2").textContent = `${data.incentive2 + data.incentive4}`;
        })
        .catch(err => {
            console.error("클래스 상태 로드 실패:", err);
        });
}

function renderPagination(totalPages, currentPageParam) {
    const pagination = document.getElementById("pagination");
    pagination.innerHTML = "";

    for (let i = 0; i < totalPages; i++) {
        const li = document.createElement("li");
        li.classList.add("page-item");
        if (i === currentPageParam) li.classList.add("active");

        li.innerHTML = `<a class="page-link" href="#">${i + 1}</a>`;
        li.addEventListener("click", (e) => {
            e.preventDefault();
            loadAttendanceList(i); // URL도 자동 갱신됨
        });
        pagination.appendChild(li);
    }
}


