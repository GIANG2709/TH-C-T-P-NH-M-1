const loginForm = document.getElementById("login-form");
const registerForm = document.getElementById("register-form");
const authMessage = document.getElementById("auth-message");
const tabs = document.querySelectorAll(".tab");
const urlParams = new URLSearchParams(window.location.search);
const oauth2Error = urlParams.get("oauth2Error");
const oauth2Message = urlParams.get("oauth2Message");

if (oauth2Error) {
    showMessage(oauth2Message || getOAuth2ErrorMessage(oauth2Error), true);
}

tabs.forEach((tab) => {
    tab.addEventListener("click", () => {
        tabs.forEach((item) => item.classList.remove("active"));

        loginForm.classList.remove("active");
        registerForm.classList.remove("active");

        tab.classList.add("active");

        const formId = `${tab.dataset.tab}-form`;
        document.getElementById(formId).classList.add("active");

        authMessage.textContent = "";
    });
});

loginForm?.addEventListener("submit", async (event) => {
    event.preventDefault();

    const formData = new FormData(loginForm);

    const payload = {
        email: formData.get("email"),
        password: formData.get("password")
    };

    try {
        const data = await requestJson("/api/auth/login", payload);

        localStorage.setItem("token", data.accessToken);

        window.location.href = "/welcome.html";

    } catch (error) {
        showMessage(error.message, true);
    }
});

registerForm?.addEventListener("submit", async (event) => {
    event.preventDefault();

    const formData = new FormData(registerForm);

    const payload = {
        fullName: formData.get("fullName"),
        email: formData.get("email"),
        password: formData.get("password")
    };

    try {
        await requestJson("/api/auth/register", payload);

        showMessage("Register successfully. Please log in.", false);

        registerForm.reset();

        document.querySelector('[data-tab="login"]').click();

    } catch (error) {
        showMessage(error.message, true);
    }
});

async function requestJson(url, payload) {
    const response = await fetch(url, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(payload)
    });

    const text = await response.text();

    let data = {};
    if (text) {
        try {
            data = JSON.parse(text);
        } catch {
            data = { message: text };
        }
    }

    if (!response.ok) {
        throw new Error(data.message || data.error || `Request failed: ${response.status}`);
    }

    return data;
}

function showMessage(message, isError) {
    if (!authMessage) {
        return;
    }

    authMessage.textContent = message;
    authMessage.style.color = isError ? "red" : "green";
}

function getOAuth2ErrorMessage(error) {
    if (error === "email") {
        return "Google did not return an email for this account.";
    }

    if (error === "disabled") {
        return "This account is disabled.";
    }

    if (error === "google") {
        return "Google login failed. Check your Client ID, Client Secret, and redirect URI.";
    }

    return "Google login failed.";
}
