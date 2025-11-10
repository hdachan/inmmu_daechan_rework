

const HOURS = [
    "10:00", "10:30", "11:00", "11:30", "12:00", "12:30",
    "13:00", "13:30", "14:00", "14:30",
    "15:00", "15:30", "16:00", "16:30",
    "17:00", "17:30", "18:00", "18:30",
    "19:00", "19:30", "20:00", "20:30",
    "21:00", "21:30", "22:00", "22:30",
    "23:00", "23:30" ];

    // 현재 층에 해당하는 방 번호 배열
    const roomMap = {
    "7": Array.from({ length: 14 }, (_, i) => i + 1),
    "5": Array.from({ length: 9 }, (_, i) => i + 15)
};

const roomPurposeMap = {
    R1: "피아노",
    R2: "피아노",
    R3: "피아노",
    R4: "피아노",
    R5: "컴퓨터",
    R6: "미디",
    R7: "드럼",
    R8: "베이스",
    R9: "피아노",
    R10: "미디",
    R11: "컴퓨터",
    R12: "컴퓨터",
    R13: "기타베이스",
    R14: "보컬",
    R15: "레코딩1",
    R16: "레코딩2",
    R17: "리얼드럼 센터 1번방",
    R18: "리얼드럼 센터 2번방",
    R19: "리얼드럼 센터 3번방",
    R20: "전자 피아노방",
    R21: "전자드럼 4번방",
    R22: "리얼드럼 8번방",
    R23: "리얼드럼 9번방"
};

    document.addEventListener("DOMContentLoaded", () => {
    const floorSelect = document.getElementById("floorSelect");
    floorSelect.addEventListener("change", () => {

        loadReservations(floorSelect.value);

});
    // 초기 로딩은 7층
    loadReservations("7");
});

    function loadReservations(floor) {
    fetch(`/api/reservations/today?floor=${floor}`)
        .then(res => res.json())
        .then(data => renderTable(floor, data));
}

// function renderTable(floor, reservations) {
//
//     const rooms = roomMap[floor];
//     const table = document.getElementById("reservationTable");
//     const thead = table.querySelector("thead");
//     const tbody = table.querySelector("tbody");
//
//     thead.innerHTML = '<tr><th>시간</th>' + rooms.map(roomNum => {
//         const roomName = `R${roomNum}`;
//         const purpose = roomPurposeMap[roomName] || "";
//         return `
//         <th class="text-center">
//             ${roomName}<br>
//             <small class="text-muted">${purpose}</small>
//         </th>
//     `;
//     }).join('') + '</tr>';
//
//     tbody.innerHTML = '';
//
//     for (let hour of HOURS) {
//         const row = document.createElement("tr");
//         row.innerHTML = `<td>${hour}</td>`;
//
//         for (let roomNum of rooms) {
//             const cell = document.createElement("td");
//
//             const match = reservations.find(r =>
//                 r.roomName === `ROOM${roomNum}` && r.startTime.startsWith(hour)
//             );
//
//             if (match) {
//
//                 console.log("스텝아이디확인")
//                 console.log(match.staffId)
//                 console.log(loggedRole)
//
//                 if (match.staffId === 85
//                     // &&
//                     // loggedRole === "RESERVATION" ||
//                     // loggedRole === "HEADOFFICE" ||
//                     // loggedRole === "MANAGER"
//                 ) {
//
//                     // 현장 예약일 경우: 이름 + 삭제 버튼
//                     cell.innerHTML = `
//                         ${match.staffName}
//
//                         <i class="bi bi-x-circle-fill today-res-cancel clickable" style="color: red" onclick="deleteGuestReservation(${match.reservationId})"></i>
//
//                     `;
//                 } else {
//                     // 일반 예약: 파란 굵은 글씨로 표시
//                     cell.innerHTML = `<span class="text-primary fw-bold">${match.staffName}</span>`;
//                 }
//             } else if(loggedRole === "RESERVATION" || loggedRole === "HEADOFFICE" || loggedRole === "MANAGER"){
//                 // 비어 있는 셀: 예약 가능
//                 cell.classList.add("clickable");
//                 cell.textContent = '';
//                 cell.dataset.roomId = roomNum;
//                 cell.dataset.startTime = hour;
//                 cell.addEventListener("click", () => {
//                     document.getElementById("modalRoomId").value = roomNum;
//                     document.getElementById("modalStartTime").value = hour;
//                     new bootstrap.Modal(document.getElementById("reservationModal")).show();
//                 });
//             }else{
//                 cell.textContent = '';
//             }
//             row.appendChild(cell);
//         }
//         tbody.appendChild(row);
//     }
// }


function renderTable(floor, reservations) {

    const rooms = roomMap[floor];
    const table = document.getElementById("reservationTable");
    const thead = table.querySelector("thead");
    const tbody = table.querySelector("tbody");


    // 전체 시간대 정의
    const ALL_HOURS = [
        "10:00", "10:30", "11:00", "11:30", "12:00", "12:30",
        "13:00", "13:30", "14:00", "14:30",
        "15:00", "15:30", "16:00", "16:30",
        "17:00", "17:30", "18:00", "18:30",
        "19:00", "19:30", "20:00", "20:30",
        "21:00", "21:30", "22:00", "22:30",
        "23:00", "23:30"
    ];

    // 층에 따라 시간 제한 적용
    const HOURS = floor === "7"
        ? ALL_HOURS.slice(0, ALL_HOURS.indexOf("22:00")) // 21:30까지 포함
        : ALL_HOURS;


    thead.innerHTML = '<tr><th>시간</th>' + rooms.map(roomNum => {
        const roomName = `R${roomNum}`;
        const purpose = roomPurposeMap[roomName] || "";
        return `
        <th class="text-center">
            ${roomName}<br>
            <small class="text-muted">${purpose}</small>
        </th>
    `;
    }).join('') + '</tr>';

    tbody.innerHTML = '';

    for (let hour of HOURS) {
        const row = document.createElement("tr");
        row.innerHTML = `<td>${hour}</td>`;

        for (let roomNum of rooms) {
            const cell = document.createElement("td");

            const match = reservations.find(r =>
                r.roomName === `ROOM${roomNum}` && r.startTime.startsWith(hour)
            );

            if (match) {

                console.log("스텝아이디확인")
                console.log(match.staffId)
                console.log(loggedRole)

                if (match.staffId === 85
                    // &&
                    // loggedRole === "RESERVATION" ||
                    // loggedRole === "HEADOFFICE" ||
                    // loggedRole === "MANAGER"
                ) {

                    // 현장 예약일 경우: 이름 + 삭제 버튼
                    cell.innerHTML = `
                        ${match.staffName}
                 
                        <i class="bi bi-x-circle-fill today-res-cancel clickable" style="color: red" onclick="deleteGuestReservation(${match.reservationId})"></i>
         
                    `;
                } else {
                    // 일반 예약: 파란 굵은 글씨로 표시
                    cell.innerHTML = `<span class="text-primary fw-bold">${match.staffName}</span>`;
                }
            } else if(loggedRole === "RESERVATION" || loggedRole === "HEADOFFICE" || loggedRole === "MANAGER"){
                // 비어 있는 셀: 예약 가능
                cell.classList.add("clickable");
                cell.textContent = '';
                cell.dataset.roomId = roomNum;
                cell.dataset.startTime = hour;
                cell.addEventListener("click", () => {
                    document.getElementById("modalRoomId").value = roomNum;
                    document.getElementById("modalStartTime").value = hour;
                    new bootstrap.Modal(document.getElementById("reservationModal")).show();
                });
            }else{
                cell.textContent = '';
            }
            row.appendChild(cell);
        }
        tbody.appendChild(row);
    }
}


function deleteGuestReservation(reservationId) {

    if (loggedRole !== "RESERVATION" && loggedRole !== "HEADOFFICE" && loggedRole !== "MANAGER"){
        alert("삭제 권한이 없습니다.");
        return;
    }

    if (!confirm("정말 삭제하시겠습니까?")) return;

    fetch(`/api/reservations/${reservationId}/guest`, {
        method: "DELETE",
        headers: {
            "X-CSRF-TOKEN": document.querySelector("meta[name='_csrf']").getAttribute("content")
        }
    })
        .then(res => {
            if (!res.ok) throw new Error("삭제 실패");
            alert("삭제 완료!");
            loadReservations(document.getElementById("floorSelect").value); // 테이블 갱신
        })
        .catch(err => alert(err.message));
}


document.getElementById("reservationForm").addEventListener("submit", (e) => {
        e.preventDefault();


    if (loggedRole !== "RESERVATION" && loggedRole !== "HEADOFFICE" && loggedRole !== "MANAGER") {
        alert("예약 권한이 없습니다.");
        return;
    }


    const roomId = document.getElementById("modalRoomId").value;
        const startTime = document.getElementById("modalStartTime").value;
        const guestName = document.getElementById("guestName").value;

        fetch("/api/reservations/reserve-today", {
            method: "POST",
            headers: { "Content-Type": "application/json",
                "X-CSRF-TOKEN": document.querySelector("meta[name='_csrf']").getAttribute("content")},
            body: JSON.stringify({
                roomId: roomId,
                startTime: startTime,
                reservedDate: new Date().toISOString().split("T")[0],
                guestName: guestName
            })
        })
            .then(res => {
                if (!res.ok) throw new Error("예약 실패");
                return res.text(); // 혹은 그냥 다음 .then() 생략도 가능
            })
            .then(() => {
                alert("예약 완료!");
                loadReservations(document.getElementById("floorSelect").value);
                bootstrap.Modal.getInstance(document.getElementById("reservationModal")).hide(); // ✅ 모달 닫기 추가
            })

            .catch(() => alert("예약 실패"));
    });