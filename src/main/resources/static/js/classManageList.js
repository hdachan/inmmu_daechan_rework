

// 전역 함수 선언
let pendingClassId, pendingStatus, pendingRound, debounceTimer;


/**
 * [해당하는 클래스의 파라미터를 모달로 전달]
 *
 * @param classId
 * @param status - [ATTENDANCE/CANCEL]
 * @param round - 현재 회차
 */

function openAttendanceModal(classId, status, round) {

    pendingClassId = classId;
    pendingStatus  = status;
    pendingRound   = round || "0";

    // 모달 기본값 세팅
    // 출석 날짜 오늘로 설정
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

// 출석 확인 버튼 제출
document.getElementById("confirmAttendanceDateBtn")


    .addEventListener("click", () => {

        const date = document.getElementById("attendanceDateInput").value;

        if (!date) {
            alert("출석 날짜를 선택해주세요.");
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

/**
 * [출석 처리 요청 함수]
 *
 * - 회차(1-1, 1-2 ...)를 계산하여 서버에 출석 상태 저송
 * - 서버에 POST 요청 후 알림 및 리스트 새로고침
 *
 * @param classId - 출석 처리 대상 클래스 ID
 * @param status - 'ATTENDANCE' 또는 'CANCEL'
 * @param round - 이전 출석 회차 (예: "1-3")
 * @param attendedAt - 출석 날짜
 */
function markAttendance(classId, status, round, attendedAt) {

    // 회차 정보 차싱: "1-3" => roundFirst=1, roundSecond=3
    let roundFirst, roundSecond;


    if (!round || round === "0") {
        // 신규 회원 -> 첫 출석 회차는 1-1부터

        roundFirst = 1;
        roundSecond = 0;

    } else {

        const [firstStr, secondStr] = round.split("-");

        roundFirst = Number(firstStr);
        roundSecond = Number(secondStr);

        if (isNaN(roundFirst)) roundFirst = 1;
        if (isNaN(roundSecond)) roundSecond = 0;

    }

    //다음 회차 계산: 1-4 -> 2-1로 넘김
    let nextRoundFirst = roundFirst;
    let nextRoundSecond = roundSecond + 1;

    if (nextRoundSecond > 4) {
        nextRoundFirst += 1;
        nextRoundSecond = 1;
    }

    // 사용자 확인 메시지 구성
    const nextRoundText = `${nextRoundFirst}-${nextRoundSecond} 회차`;
    const confirmMessage = status === "ATTENDANCE"
        ? `${nextRoundText} 출석 완료 처리하시겠습니까?`
        : `${nextRoundText} 당일 결석 처리하시겠습니까?`;


    if (!confirm(confirmMessage)) return;


    //서버에 출석 처리 요청 전송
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

/**
 * [출석 히스토리 페이지로 이동]
 * @param classId
 */

function goToClassHistory(classId) {
    if (!classId) {
        alert("클래스 ID가 없습니다.");
        return;
    }
    location.href = "/instructor/classHistoryList/" + classId;
}


document.addEventListener("DOMContentLoaded", function () {

    const urlParams = new URLSearchParams(window.location.search);

    // URL → 필터 상태 초기화
    searchTerm = urlParams.get("searchTerm") || "";
    courseId = urlParams.get("courseId") || "";
    staffId = urlParams.get("staffId") || "";
    classStatus = urlParams.get("classStatus") || "";
    classDuration = urlParams.get("classDuration") || "";
    selectedMonth = urlParams.get("month") || "";
    const page = parseInt(urlParams.get("page")) || 0;

    // 필터 UI 동기화
    document.getElementById("searchInput").value = searchTerm;
    document.getElementById("courseFilter").value = courseId;
    document.getElementById("staffFilter").value = staffId;
    document.getElementById("statusFilter").value = classStatus;
    document.getElementById("classDurationFilter").value = classDuration;
    document.getElementById("monthFilter").value = selectedMonth ? selectedMonth.slice(0, 7) : "";

    // 초기 데이터 로드
    loadFilters();
    loadClasses(page);
    loadClassStatus();


    //클래스 삭제
    document.addEventListener("click", function (e) {
        if (e.target.closest(".delete-class-btn")) {
            const classId = e.target.closest("button").value;

            if (!confirm("삭제된 클래스는 되돌릴 수 없습니다. 정말 삭제하시겠습니까?")) return;

            fetch(`/api/classes/${classId}`, {
                method: "DELETE",
                headers: {
                    "X-CSRF-TOKEN": document.querySelector("meta[name='_csrf']").getAttribute("content")
                }
            })
                .then(response => response.json().then(data => {
                    if (!response.ok) {
                        alert(data.message || "삭제 중 오류가 발생했습니다.");
                        throw new Error(data.message || "삭제 실패");
                    }

                    alert(data.message || "클래스가 삭제되었습니다.");
                    loadClasses(); // 테이블 갱신
                }))
                .catch(error => {
                    console.error("삭제 중 오류:", error);
                });

        }
    });


    //페이 히스토리 모달
    document.getElementById("paymentHistoryButton").addEventListener("click", function () {
        const selectedCheckboxes = document.querySelectorAll(".classCheckbox:checked");

        if (selectedCheckboxes.length !== 1) {
            alert("클래스를 하나만 선택하세요.");
            return;
        }

        const selectedClassId = selectedCheckboxes[0].value;
        console.log("📌 결제 히스토리 조회 - classId:", selectedClassId);

        // 서버에서 결제 히스토리 조회
        fetch(`/api/classes/payHistory/${selectedClassId}`)
            .then(response => {
                if (response.status === 204) {
                    throw new Error("결제/환불 내역이 없습니다.");
                }
                return response.json();
            })
            .then(data => {
                const tableBody = document.getElementById("payHistoryTableBody");
                tableBody.innerHTML = ""; // 기존 데이터 초기화

                // ✅ 환불 사유 매핑 (한글 변환)
                const refundReasonMap = {
                    "PERSONAL_REASON": "개인사정",
                    "INSTRUCTOR_REASSIGNMENT": "강사재배정",
                    "DISSATISFACTION": "불만족",
                    "OTHER": "기타"
                };

                data.forEach(entry => {
                    const row = document.createElement("tr");

                    // ✅ 결제 상태 버튼 색상 적용 (녹색: 결제, 빨강: 환불)
                    const payStatusBadge = entry.payStatus === "PAYMENT"
                        ? `<span class="badge bg-success">결제</span>`
                        : `<span class="badge bg-danger">환불</span>`;

                    // ✅ 환불 사유 변환 (없으면 "-")
                    const refundReasonText = entry.payRefundDetail ? refundReasonMap[entry.payRefundDetail] || "기타" : "-";

                    row.innerHTML = `
                        <td>${payStatusBadge}</td>
                        <td>${new Date(entry.payDate).toLocaleDateString()}</td>
                        <td>${entry.payMethod}</td>
                        <td>${entry.count} 회</td>
                        <td>${refundReasonText}</td>
                    `;
                    tableBody.appendChild(row);
                });

                // 모달 열기
                new bootstrap.Modal(document.getElementById("payHistoryModal")).show();
            })
            .catch(error => {

                alert(error.message);
                console.error("📌 결제 히스토리 조회 오류:", error);

            });
    });


    //환불창 이동
    document.getElementById("refundSessionButton").addEventListener("click", function () {
        const selectedCheckboxes = document.querySelectorAll(".classCheckbox:checked");

        if (selectedCheckboxes.length !== 1) {
            alert("수강권을 환불할 클래스를 하나만 선택하세요.");
            return;
        }

        selectedClassId = selectedCheckboxes[0].value;

        console.log("선택된 classId:", selectedClassId);

        window.location.href = `/manager/classes/refundSessionForm?classId=${selectedClassId}`;
    });


    //수강권 추가
    document.getElementById("addSessionButton").addEventListener("click", function () {
        const selectedCheckboxes = document.querySelectorAll(".classCheckbox:checked");

        if (selectedCheckboxes.length !== 1) {
            alert("수강권을 추가할 클래스를 하나만 선택하세요.");
            return;
        }

        selectedClassId = selectedCheckboxes[0].value;

        console.log("선택된 classId:", selectedClassId);
        console.log("이동할 URL: ", `/manager/classes/addSessionForm?classId=${selectedClassId}`);

        window.location.href = `/manager/classes/addSessionForm?classId=${selectedClassId}`;

    });



    // 클래스 수정 버튼 클릭 시 이벤트 (체크된 classId 가져와서 모달 열기)
    document.getElementById("editMemoAndStatusButton").addEventListener("click", function () {
        const selectedCheckboxes = document.querySelectorAll(".classCheckbox:checked");

        if (selectedCheckboxes.length !== 1) {
            alert("수정할 클래스를 하나만 선택하세요.");
            return;
        }

        selectedClassId = selectedCheckboxes[0].value;

        // 서버에서 현재 메모 & 수강 상태 불러오기
        fetch(`/api/classes/${selectedClassId}`)
            .then(response => response.json())
            .then(data => {

                const editableStatuses = ["HOLDING", "DROP", "RETURN", "REASSIGNMENT"];
                const statusToSet = editableStatuses.includes(data.classStatus)
                    ? data.classStatus
                    : "";


                document.getElementById("editClassId").value = selectedClassId;
                document.getElementById("editMemoInput").value = data.classMemo || "";
                document.getElementById("editStatusSelect").value = statusToSet;
                document.getElementById("editCourseSelect").value = data.courseId || "";
                document.getElementById("editClassDurationSelect").value = data.classDuration || "";


                new bootstrap.Modal(document.getElementById("editClassModal")).show();
            })
            .catch(error => console.error("클래스 정보 불러오기 실패:", error));
    });


    //정보 수정
    document.getElementById("saveEditClassButton").addEventListener("click", function () {
        const updatedMemo = document.getElementById("editMemoInput").value;
        let updatedStatus = document.getElementById("editStatusSelect").value;
        let updatedCourse = document.getElementById("editCourseSelect").value;
        let updatedClassDuration = document.getElementById("editClassDurationSelect").value;


        updatedStatus = updatedStatus.trim() === "" ? null : updatedStatus;

        fetch(`/api/classes/update/${selectedClassId}`, {
            method: "PATCH",
            headers: {
                "Content-Type": "application/json",
                "X-CSRF-TOKEN": document.querySelector("meta[name='_csrf']").getAttribute("content") // ✅ CSRF 토큰 추가
            },
            body: JSON.stringify({ classMemo: updatedMemo, classStatus: updatedStatus, courseId: updatedCourse, classDuration: updatedClassDuration})
        })
            .then(response => {
                if (!response.ok) throw new Error("클래스 수정 실패");
                return response.json();  // ✅ JSON 응답 파싱 추가
            })
            .then(data => {
                console.log("📌 서버 응답:", data);
                alert(data.message);  // ✅ 서버 응답 메시지 사용
                loadClasses(); // ✅ 테이블 데이터 새로고침
                bootstrap.Modal.getInstance(document.getElementById("editClassModal")).hide();
            })
            .catch(error => console.error("클래스 수정 오류:", error));
    });


    //과목 / 강사 정보 로드
    function loadFilters() {
        fetch("/api/classes/classFilters")
            .then(response => response.json())
            .then(data => {

                const courseFilter = document.getElementById("courseFilter");
                const editCourseFilter = document.getElementById("editCourseSelect");
                const staffFilter = document.getElementById("staffFilter");


                courseFilter.innerHTML = `<option value="">과목</option>`;

                data.courseList.forEach(course => {
                    courseFilter.innerHTML += `<option value="${course.courseId}">${course.courseName}</option>`;
                });

                editCourseFilter.innerHTML = `<option value="" disabled selected>과목 선택</option>`;

                data.courseList.forEach(course => {
                    editCourseFilter.innerHTML += `<option value="${course.courseId}">${course.courseName}</option>`;
                });

                staffFilter.innerHTML = `<option value="">강사</option>`;

                data.staffList.forEach(staff => {
                    staffFilter.innerHTML += `<option value="${staff.staffId}">${staff.staffName}</option>`;
                });

            })
            .catch(error => console.error("필터 데이터 로드 실패:", error));
    }


    function loadClassStatus() {
        fetch("/api/classes/status")
            .then(response => {
                if (!response.ok) {
                    throw new Error("HTTP error! status: " + response.status);
                }
                return response.json();
            })
            .then(data => {
                // DTO 필드명과 일치시켜서 텍스트 삽입
                document.getElementById("needPayCount").textContent = `${data.needpayment}`;
                document.getElementById("paidCount").textContent    = `${data.paid}`;
                document.getElementById("dropCount").textContent    = `${data.drop}`;
                document.getElementById("holdingCount").textContent = `${data.holding}`;
                document.getElementById("totalCount").textContent = `${data.needpayment + data.paid}`;
            })
            .catch(err => {
                console.error("클래스 상태 로드 실패:", err);
            });
    }

    //클래스 리스트 조회
    function loadClasses(page = 0, skipUrlUpdate = false) {
        const params = new URLSearchParams();
        if (searchTerm) params.set("searchTerm", searchTerm);
        if (courseId) params.set("courseId", courseId);
        if (staffId) params.set("staffId", staffId);
        if (classStatus) params.set("classStatus", classStatus);
        if (classDuration) params.set("classDuration", classDuration);
        if (selectedMonth) params.set("month", selectedMonth);
        params.set("page", page);

        //뒤로가기시에 페이징 유지
        if (!skipUrlUpdate) {
            history.replaceState(null, "", `/manager/classes/classManageList?${params.toString()}`);
        }

        fetch(`/api/classes/classList?${params.toString()}`)
            .then(res => res.json())
            .then(data => {
                renderTable(data.content);
                renderPagination(data.totalPages, data.currentPage);
            });
    }


    function renderTable(classes) {
        const tbody = document.getElementById("classTableBody");

        tbody.innerHTML = "";

        const noDataMessage = document.getElementById("noDataMessage");

        if (noDataMessage) {
            noDataMessage.style.display = classes.length ? "none" : "block";
        }

        classes.forEach(c => {

            const latestRoundValue = c.latestRound != null ? c.latestRound : "0";

            const row = document.createElement("tr");

            // 전화번호 포맷 처리
            let formattedPhone = c.phone;
            if (formattedPhone && formattedPhone.length === 11) {
                formattedPhone = formattedPhone.replace(/(\d{3})(\d{4})(\d{4})/, '$1-$2-$3');
            }

            row.innerHTML = `
                        <td><input type="checkbox" value="${c.classId}" class="classCheckbox"></td>
                        <td>
                               <button class="btn orangeBdg btn-sm" onclick="goToClassHistory(${c.classId})">
                                    <div>${c.username}</div>
                                </button>
                                <div><span>${formattedPhone}</span></div>
                               
                        </td>
                        <td>
                            <div>
                                <span class="badge bg-dark courseBdg">
                                    ${c.courseName === "VOCAL" ? "보컬" :
                                      c.courseName === "PIANO" ? "피아노" :
                                      c.courseName === "GUITAR" ? "기타" :
                                      c.courseName === "DRUM" ? "드럼" :
                                      c.courseName === "BASS" ? "베이스" :
                                      c.courseName === "MIDI" ? "미디" :
                                      c.courseName === "COMPOSITION" ? "작곡" :
                                      c.courseName === "RECORDING" ? "레코딩" : 
                                      c.courseName === "UKULELE" ? "우쿠렐레" :
                                      c.courseName === "RAP" ? "랩" :
                                      c.courseName === "ONEDAYCLASS" ? "원데이" :
                                      c.courseName === "THEORY" ? "음악이론" :
                                              c.courseName === "ADMIN" ? "ADMIN" : ""}
                                    </span>
                                </div>
                            <div>
                                <span class="badge rounded-pill bg-dark">
                                  ${c.classDuration === "ONE_HOUR" ? "1시간" :
                                    c.classDuration === "THIRTY_MIN" ? "30분" :
                                    c.classDuration === "RECORDING" ? "레코딩" :
                                    c.classDuration === "THEORY" ? "음악이론" :
                                    c.classDuration === "ONEDAY" ? "원데이" :
                                    c.classDuration === "UNI" ? "입시" : "기타"}
                                </span>
                            </div>
                        </td>
                        <td>
                              <div class="attendance-btns">
                                        <button class="btn btn-success btn-sm attendanceBtn" onclick="openAttendanceModal(${c.classId}, 'ATTENDANCE', '${latestRoundValue}')"><i class="bi bi-calendar-check"></i></button>
                                        <button class="btn btn-danger btn-sm attendanceBtn" onclick="openAttendanceModal(${c.classId}, 'CANCEL', '${latestRoundValue}')"><i class="bi bi-x-circle-fill"></i></button>
                                </div>
                        </td>
                        <td><span class="badge orangeBdg">${latestRoundValue === "0" ? '신규' : latestRoundValue}</span></td>
                       <td>${c.sessionBalance ?? 0}회</td>
                       <td>
                              <span class="badge ${c.classStatus == 'NEED_PAY'        ? 'bg-danger'   :
                                                (c.classStatus == 'PAID'            ? 'bg-success'  :
                                                 (c.classStatus == 'HOLDING'         ? 'bg-secondary':
                                                    (c.classStatus == 'DROP'            ? 'bg-dark'     :
                            (c.classStatus == 'REASSIGNMENT'    ? 'bg-warning'  :
                                'bg-light'))))}">
                                ${c.classStatus}
                            </span>
                        </td>
                        <td>${c.totalClassCount}회</td>                              
                        <td>${c.staffName}</td>
                        <td>${c.startAt}</td>
                        <td>${c.classMemo ?? "-"}</td>
                        <td>
                            <button value="${c.classId}" class="btn btn-sm btn-outline-danger delete-class-btn">
                            <i class="bi bi-trash3"></i>
                            </button>
                        </td>
                    
                    `;

            tbody.appendChild(row);
        });
    }

    document.querySelectorAll('.phone-format').forEach(el => {
        const raw = el.textContent.trim();
        if (raw.length === 11) {
            el.textContent = raw.replace(/(\d{3})(\d{4})(\d{4})/, '$1-$2-$3');
        }
    });


    function renderPagination(totalPages, currentPage) {
        const pagination = document.getElementById("pagination");
        pagination.innerHTML = "";

        const pageGroupSize = 5;
        const currentGroup = Math.floor(currentPage / pageGroupSize);

        const startPage = currentGroup * pageGroupSize;
        const endPage = Math.min(startPage + pageGroupSize, totalPages);

        // << 처음으로
        if (currentPage > 0) {
            const firstLi = document.createElement("li");
            firstLi.classList.add("page-item");
            firstLi.innerHTML = `<a class="page-link" href="#"><<</a>`;
            firstLi.addEventListener("click", (event) => {
                event.preventDefault();
                loadClasses(0); // 첫 페이지로 이동
            });
            pagination.appendChild(firstLi);
        }

        // ◀ 이전 그룹
        if (startPage > 0) {
            const prevLi = document.createElement("li");
            prevLi.classList.add("page-item");
            prevLi.innerHTML = `<a class="page-link" href="#">◀</a>`;
            prevLi.addEventListener("click", (event) => {
                event.preventDefault();
                loadClasses(startPage - 1);
            });
            pagination.appendChild(prevLi);
        }

        // 페이지 번호
        for (let i = startPage; i < endPage; i++) {
            const li = document.createElement("li");
            li.classList.add("page-item");
            if (i === currentPage) {
                li.classList.add("active");
            }

            li.innerHTML = `<a class="page-link" href="#">${i + 1}</a>`;
            li.addEventListener("click", (event) => {
                event.preventDefault();
                loadClasses(i);
            });

            pagination.appendChild(li);
        }

        // ▶ 다음 그룹
        if (endPage < totalPages) {
            const nextLi = document.createElement("li");
            nextLi.classList.add("page-item");
            nextLi.innerHTML = `<a class="page-link" href="#">▶</a>`;
            nextLi.addEventListener("click", (event) => {
                event.preventDefault();
                loadClasses(endPage);
            });
            pagination.appendChild(nextLi);
        }

        // >> 마지막으로
        if (currentPage < totalPages - 1) {
            const lastLi = document.createElement("li");
            lastLi.classList.add("page-item");
            lastLi.innerHTML = `<a class="page-link" href="#">>></a>`;
            lastLi.addEventListener("click", (event) => {
                event.preventDefault();
                loadClasses(totalPages - 1); // 마지막 페이지로 이동
            });
            pagination.appendChild(lastLi);
        }
    }

    function debounce(callback, delay) {
        return function () {
            clearTimeout(debounceTimer); // ✅ 이전 타이머 제거
            debounceTimer = setTimeout(() => callback.apply(this, arguments), delay);
        };
    }

    // ✅ 검색 입력 디바운싱 적용 (500ms 지연)
    const debouncedSearch = debounce(function (e) {
        searchTerm = e.target.value;
        loadClasses();
    }, 500);

    document.getElementById("searchInput").addEventListener("input", debouncedSearch);

    // 필터링 이벤트
    document.getElementById("courseFilter").addEventListener("change", (e) => {
        courseId = e.target.value;
        loadClasses();
    });

    document.getElementById("staffFilter").addEventListener("change", (e) => {
        staffId = e.target.value;
        loadClasses();
    });

    document.getElementById("statusFilter").addEventListener("change", (e) => {
        classStatus = e.target.value;
        loadClasses();
    });

    //시수유형 필터링
    document.getElementById("classDurationFilter").addEventListener("change", (e) => {
        classDuration = e.target.value;
        loadClasses();
    });


    document.getElementById("monthFilter").addEventListener("change", (e) => {
        selectedMonth = e.target.value;
        if (selectedMonth) {
            selectedMonth = selectedMonth + "-01";  // `yyyy-MM` → `yyyy-MM-01`
        }
        loadClasses();
    });

    // 초기 데이터 로드
    loadFilters();
    loadClasses(page);
    loadClassStatus();

    const successMessage = document.body.getAttribute("data-success-message");
    const errorMessage = document.body.getAttribute("data-error-message");

    if (successMessage) alert(successMessage);
    if (errorMessage) alert(errorMessage);

});