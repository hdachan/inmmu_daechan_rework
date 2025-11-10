document.addEventListener("DOMContentLoaded", function () {
    const courseSelect     = document.getElementById("courseSelect");
    const oneDayCourseName = courseSelect.dataset.oneDayCourseName;
    const oneDaySection    = document.getElementById("oneDaySection");
    const submitButton     = document.getElementById("submitButton");

    function toggleOneDaySection(selectedCourseName) {
        const isOneDay = selectedCourseName === oneDayCourseName;
        oneDaySection.style.display = isOneDay ? "flex" : "none";
    }

    // 초기 토글
    toggleOneDaySection(courseSelect.value);

    // 과목 변경 시 토글
    courseSelect.addEventListener("change", e => {
        toggleOneDaySection(e.target.value);
    });

    // ▶ 수정된 submit 핸들러
    submitButton.addEventListener("click", function (event) {
        event.preventDefault();

        const form     = document.getElementById("userForm");
        const formData = new FormData(form);
        const payload  = Object.fromEntries(formData);

        fetch("/api/users/addUser", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "X-CSRF-TOKEN": document.querySelector("meta[name='_csrf']").getAttribute("content")
            },
            body: JSON.stringify(payload)
        })
            .then(response => {
                if (response.ok) {
                    return response.text(); // userId
                }
                return response.json().then(err => { throw new Error(err.message || "알 수 없는 오류"); });
            })
            .then(userId => {
                const isOneDay = courseSelect.value === oneDayCourseName;

                if (isOneDay) {
                    // ▶ 원데이면 confirm 없이 바로 목록으로
                    window.location.href = "/manager/users/userList";
                } else {
                    // ▶ 일반 수업이면 기존 흐름 유지
                    if (confirm("클래스를 등록하시겠습니까?")) {
                        window.location.href = `/manager/classes/addClassForm?userId=${userId}`;
                    } else {
                        window.location.href = "/manager/users/userList";
                    }
                }
            })
            .catch(error => {
                console.error("회원 등록 실패:", error.message);
                const errEl = document.getElementById("errorMessage");
                errEl.innerText    = error.message;
                errEl.style.display = "block";
            });
    });
});
