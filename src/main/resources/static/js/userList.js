
document.addEventListener("DOMContentLoaded", function () {

    // ✅ CSRF 토큰을 가져오기
    const csrfToken = document.querySelector("meta[name='_csrf']").getAttribute("content");
    const csrfHeader = document.querySelector("meta[name='_csrf_header']").getAttribute("content");

    const editButton = document.getElementById("editMemberButton");
    const addClassButton = document.getElementById("addClassButton");


    addClassButton.addEventListener("click", function (){

        const selectedUsers = document.querySelectorAll(".userCheckbox:checked");

        if(selectedUsers.length !==1){
            console.log(selectedUsers.length);
            alert("하나의 회원만 선택해 주세요.");
            return
        }

        const userId = selectedUsers[0].value;
        window.location.href = `/manager/classes/addClassForm?userId=${userId}`;
    });

    // ✅ 회원 정보 수정 버튼 클릭 이벤트
    editButton.addEventListener("click", function (event) {
        event.preventDefault(); // ✅ 기본 동작 방지

        const selectedUsers = document.querySelectorAll(".userCheckbox:checked");

        // ✅ 1명만 선택했는지 검증
        if (selectedUsers.length !== 1) {
            alert("하나의 회원만 선택해 주세요.");
            return; // ✅ 여기서 실행 종료 → 모달이 열리지 않음
        }

        const userId = selectedUsers[0].value;
        console.log("선택된 userId:", userId);

        loadUserData(userId);

        // ✅ Bootstrap 모달 강제 열기
        bootstrapModal.show();
    });

    //회원 삭제
    document.addEventListener("click", function (e) {
        if (e.target.closest(".delete-class-btn")) {
            const userId = e.target.closest("button").value;

            if (!confirm("삭제된 회원은 되돌릴 수 없습니다. 정말 삭제하시겠습니까?")) return;

            fetch(`/api/users/${userId}`, {
                method: "DELETE",
                headers: {
                    [csrfHeader]: csrfToken
                }
            })
                // .then(response => {
                //     if (!response.ok) throw new Error("삭제 실패");
                //     return response.json();
                // })
                // .then(data => {
                //     alert(data.message || "회원이 삭제되었습니다.");
                //     location.reload();
                // })
                // .catch(error => {
                //     console.error("삭제 중 오류:", error);
                //     alert("삭제 중 오류가 발생했습니다.");
                // });
                .then(response => response.json().then(data => {
                    if (!response.ok) {
                        alert(data.message || "삭제 중 오류가 발생했습니다.");
                        throw new Error(data.message || "삭제 실패");
                    }

                    alert(data.message || "회원이 삭제되었습니다.");
                    location.reload(); // 테이블 갱신
                }))
                .catch(error => {
                    console.error("삭제 중 오류:", error);
                });
        }
    });

    // 회원 정보 수정을 위한 정보 불러오기
    function loadUserData(userId){
        fetch(`/api/users/${userId}`)
            .then(response => response.json())
            .then(user => {
                document.getElementById("modalUsername").value=user.username || "";
                document.getElementById("modalPhone").value=user.phone || "";
                document.getElementById("modalSecondPhone").value=user.secondPhone || "";
                document.getElementById("modalTrialMemo").value = user.trialMemo || "";
                document.getElementById("assignedTeacher").value = user.trialStaffId || "0";
                document.getElementById("modalTrialDate").value = user.trialAt;

            })
            .catch(error=> console.error("모달 데이터 로드 실패", error));
    }

    // ✅ "저장" 버튼 클릭 시 수정된 데이터 서버로 전송
    document.getElementById("saveUserChanges").addEventListener("click", function () {
        const userId = document.querySelector(".userCheckbox:checked").value;
        const updatedData = {
            username: document.getElementById("modalUsername").value,
            phone: document.getElementById("modalPhone").value,
            secondPhone: document.getElementById("modalSecondPhone").value,
            trialStaffId: document.getElementById("assignedTeacher").value === "0" ? null : document.getElementById("assignedTeacher").value,
            trialMemo: document.getElementById("modalTrialMemo").value,
            trialAt: document.getElementById("modalTrialDate").value
        };

        fetch(`/api/users/${userId}/update`, {
            method: "PATCH",
            headers: {
                "Content-Type": "application/json",
                [csrfHeader]: csrfToken
            },
            body: JSON.stringify(updatedData)
        }).then(response => {
            if (response.ok) {
                alert("정보가 수정되었습니다.");
                location.reload();
            } else {
                alert("수정 실패!");
            }
        }).catch(error => console.error("수정 요청 실패:", error));
    });


    //알리고, 텍스트 상태 변경
    function updateUserStatus(userId, endpoint, status) {

        fetch(`/api/users/${userId}/${endpoint}`, {
            method: "PATCH",
            headers: {
                "Content-Type": "application/json",
                [csrfHeader]: csrfToken
            },
            body: JSON.stringify({ [endpoint === "update-aligo" ? "aligo": "isTexted"]: status})
        }).then(response => {
            if (!response.ok) {
                alert("업데이트 실패!");
                throw new Error("네트워크 오류");
            }
        }).catch(error => console.error(error));
    }


    // 알리고 상태 변경 이벤트
    document.querySelectorAll(".update-aligo").forEach(checkbox => {
        checkbox.addEventListener("change", function () {
            const userId = this.getAttribute("data-user-id");
            const aligo = this.checked;
            if (confirm("알리고 확인 처리 하시겠습니까?")) {
                updateUserStatus(userId, "update-aligo", aligo);
            } else {
                this.checked = !this.checked;
            }
        });
    });

    // 문자 전송 상태 변경 이벤트
    document.querySelectorAll(".update-texted").forEach(checkbox => {
        checkbox.addEventListener("change", function () {
            const userId = this.getAttribute("data-user-id");
            const isTexted = this.checked;
            if (confirm("배정문자 확인 처리 하시겠습니까?")) {
                updateUserStatus(userId, "update-texted", isTexted);
            } else {
                this.checked = !this.checked;
            }
        });
    });

});
