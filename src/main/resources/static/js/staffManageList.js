

function openResetPasswordModal(staffId, staffName) {
    document.getElementById("modalStaffId").value = staffId;
    document.getElementById("modalStaffName").textContent = staffName;

    const modal = new bootstrap.Modal(document.getElementById("resetPasswordModal"));
    modal.show();
}

function submitResetPassword() {
    const staffId = document.getElementById("modalStaffId").value;
    const password1 = document.getElementById("newPassword1").value;
    const password2 = document.getElementById("newPassword2").value;

    if (!password1 || password1.length < 6) {
        alert("비밀번호는 6자 이상이어야 합니다.");
        return;
    }

    if (password1 !== password2) {
        alert("비밀번호가 일치하지 않습니다.");
        return;
    }

    fetch(`/api/manageInstructor/${staffId}/reset-password`, {
        method: "POST",
        headers: {
            "Content-Type": "application/x-www-form-urlencoded",
            "X-CSRF-TOKEN": document.querySelector("meta[name='_csrf']").getAttribute("content")
        },
        body: new URLSearchParams({ newPassword: password1 })
    })
        .then(res => {
            if (!res.ok) throw new Error("요청 실패");
            return res.text();
        })
        .then(msg => {
            alert(msg);
            location.reload();
        })
        .catch(err => {
            alert("🚨 오류 발생: " + err.message);
        });

}